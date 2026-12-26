package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.Reseller
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount
import com.example.util.Formatters
import com.example.util.WhatsAppHelper
import java.util.Calendar

internal data class CachedReminderRecord(
  val key: String,
  val alertType: String,
  val itemId: String,
  val triggerAtMillis: Long,
  val expirationOrTargetMillis: Long,
  val clientName: String,
  val clientPhone: String,
  val vpnUsername: String = "",
  val creditsCount: Long = 0L,
  val amountFormatted: String = "",
  val dateText: String = "",
  val promiseNote: String = "",
  val whatsAppMessage: String = "",
  val countryCode: String = "",
  val paymentSummary: String = "",
)

object VpnNotificationManager {
  const val CHANNEL_ID = "vpn_expiration_alerts"
  const val PROMISE_CHANNEL_ID = "vpn_payment_promises"
  const val RESELLER_CHANNEL_ID = "reseller_expiration_alerts"
  const val ADMIN_PIN_CHANNEL_ID = "admin_pin_verification"

  const val ACTION_VPN_EXPIRATION = "com.example.ACTION_VPN_EXPIRATION"
  const val ACTION_PAYMENT_PROMISE = "com.example.ACTION_PAYMENT_PROMISE"
  const val ACTION_RESELLER_EXPIRATION = "com.example.ACTION_RESELLER_EXPIRATION"

  const val EXTRA_VPN_ID = "extra_vpn_id"
  const val EXTRA_ALERT_TYPE = "extra_alert_type"
  const val ALERT_TYPE_EXPIRATION = "expiration"
  const val ALERT_TYPE_PROMISE = "promise"
  const val ALERT_TYPE_RESELLER = "reseller"

  const val EXTRA_CLIENT_NAME = "extra_client_name"
  const val EXTRA_CLIENT_PHONE = "extra_client_phone"
  const val EXTRA_VPN_USERNAME = "extra_vpn_username"
  const val EXTRA_AMOUNT_FORMATTED = "extra_amount_formatted"
  const val EXTRA_EXPIRATION_DATE = "extra_expiration_date"
  const val EXTRA_PROMISE_DATE = "extra_promise_date"
  const val EXTRA_PROMISE_MILLIS = "extra_promise_millis"
  const val EXTRA_PROMISE_NOTE = "extra_promise_note"
  const val EXTRA_CREDITS_COUNT = "extra_credits_count"
  const val EXTRA_WHATSAPP_MESSAGE = "extra_whatsapp_message"
  const val EXTRA_COUNTRY_CODE = "extra_country_code"
  const val EXTRA_PAYMENT_SUMMARY = "extra_payment_summary"

  private const val PREFS_NAME = "vpn_reminder_prefs"
  private const val KEY_CACHED_ALARMS_JSON = "cached_alarms_json_v1"

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel =
          NotificationChannel(
            CHANNEL_ID,
            "Vencimientos de clientes",
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = "Recordatorios 1 día antes del vencimiento de tus clientes"
            enableVibration(true)
          }
        manager.createNotificationChannel(channel)
      }
      if (manager.getNotificationChannel(PROMISE_CHANNEL_ID) == null) {
        val promiseChannel =
          NotificationChannel(
            PROMISE_CHANNEL_ID,
            "Promesas de pago de clientes",
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = "Avisos en la fecha prometida de pago de clientes"
            enableVibration(true)
          }
        manager.createNotificationChannel(promiseChannel)
      }
      if (manager.getNotificationChannel(RESELLER_CHANNEL_ID) == null) {
        val resellerChannel =
          NotificationChannel(
            RESELLER_CHANNEL_ID,
            "Vencimientos de revendedores",
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = "Recordatorios 1 día antes del ciclo de 30 días de tus revendedores"
            enableVibration(true)
          }
        manager.createNotificationChannel(resellerChannel)
      }
      if (manager.getNotificationChannel(ADMIN_PIN_CHANNEL_ID) == null) {
        val pinChannel =
          NotificationChannel(
            ADMIN_PIN_CHANNEL_ID,
            "PIN de verificación de acceso",
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = "PIN aleatorio de 6 dígitos cuando un usuario intenta ingresar a la app"
            enableVibration(true)
          }
        manager.createNotificationChannel(pinChannel)
      }
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun syncReminders(
    context: Context,
    accounts: List<VpnAccount>,
    settings: UserSettings = UserSettings(),
  ) {
    ensureChannel(context)
    val cachedMap = loadCachedReminders(context).toMutableMap()
    val validVpnIds = accounts.mapNotNull { it.id.takeIf { id -> id.isNotBlank() } }.toSet()

    // Cancel stale cached client/promise alarms that were deleted remotely
    val staleKeys =
      cachedMap.keys.filter { key ->
        (key.startsWith("exp:") && key.removePrefix("exp:") !in validVpnIds) ||
          (key.startsWith("promise:") && key.removePrefix("promise:") !in validVpnIds)
      }
    staleKeys.forEach { key ->
      val itemId = key.substringAfter(':')
      if (key.startsWith("exp:")) {
        cancelReminder(context, itemId, updateCache = false)
      } else {
        cancelPaymentPromiseReminder(context, itemId, updateCache = false)
      }
      cachedMap.remove(key)
    }

    accounts.forEach { account ->
      if (account.id.isBlank()) return@forEach

      if (!account.archived && account.notifyOneDayBefore && !account.isPaid) {
        val scheduled = scheduleOneDayBeforeInternal(context, account, settings)
        if (scheduled != null) {
          cachedMap[scheduled.key] = scheduled
        } else {
          cachedMap.remove("exp:${account.id}")
        }
      } else {
        cancelReminder(context, account.id, updateCache = false)
        cachedMap.remove("exp:${account.id}")
      }

      if (!account.archived && account.paymentPromiseMillis > 0L && !account.isPaid) {
        val scheduledPromise = schedulePaymentPromiseInternal(context, account, settings)
        if (scheduledPromise != null) {
          cachedMap[scheduledPromise.key] = scheduledPromise
        } else {
          cachedMap.remove("promise:${account.id}")
        }
      } else {
        cancelPaymentPromiseReminder(context, account.id, updateCache = false)
        cachedMap.remove("promise:${account.id}")
      }
    }

    saveCachedReminders(context, cachedMap.values.toList())
  }

  fun syncResellerReminders(
    context: Context,
    resellers: List<Reseller>,
    settings: UserSettings = UserSettings(),
  ) {
    ensureChannel(context)
    val cachedMap = loadCachedReminders(context).toMutableMap()
    val validResellerIds = resellers.mapNotNull { it.id.takeIf { id -> id.isNotBlank() } }.toSet()

    val staleKeys =
      cachedMap.keys.filter { key ->
        key.startsWith("reseller:") && key.removePrefix("reseller:") !in validResellerIds
      }
    staleKeys.forEach { key ->
      cancelResellerReminder(context, key.removePrefix("reseller:"), updateCache = false)
      cachedMap.remove(key)
    }

    resellers.forEach { reseller ->
      if (reseller.id.isBlank()) return@forEach
      if (reseller.expirationMillis > 0L && reseller.creditsCount > 0L) {
        val scheduled = scheduleResellerOneDayBeforeInternal(context, reseller, settings)
        if (scheduled != null) {
          cachedMap[scheduled.key] = scheduled
        } else {
          cachedMap.remove("reseller:${reseller.id}")
        }
      } else {
        cancelResellerReminder(context, reseller.id, updateCache = false)
        cachedMap.remove("reseller:${reseller.id}")
      }
    }

    saveCachedReminders(context, cachedMap.values.toList())
  }

  fun rescheduleCachedReminders(context: Context, nowMillis: Long = System.currentTimeMillis()): Int {
    ensureChannel(context)
    val records = loadCachedReminders(context).values.toList()
    if (records.isEmpty()) return 0
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val surviving = mutableListOf<CachedReminderRecord>()
    var armedCount = 0

    records.forEach { record ->
      val cutoffMillis = record.expirationOrTargetMillis + 86_400_000L
      if (record.itemId.isBlank() || cutoffMillis < nowMillis) {
        return@forEach
      }
      if (record.triggerAtMillis <= nowMillis) {
        val alreadyNotified =
          when (record.alertType) {
            ALERT_TYPE_PROMISE ->
              getLastNotifiedPromiseMillis(context, record.itemId) == record.expirationOrTargetMillis
            ALERT_TYPE_RESELLER ->
              getLastNotifiedResellerMillis(context, record.itemId) == record.expirationOrTargetMillis
            else -> false
          }
        if (alreadyNotified) {
          return@forEach
        }
      }

      val pendingIntent = buildPendingIntentFromRecord(context, record)
      val effectiveTrigger =
        if (record.triggerAtMillis <= nowMillis) nowMillis + 10_000L else record.triggerAtMillis
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, effectiveTrigger, pendingIntent)
      surviving.add(record)
      armedCount++
    }

    saveCachedReminders(context, surviving)
    return armedCount
  }

  fun clearAllReminders(context: Context) {
    val cached = loadCachedReminders(context).values.toList()
    cached.forEach { record ->
      when (record.alertType) {
        ALERT_TYPE_PROMISE -> cancelPaymentPromiseReminder(context, record.itemId, updateCache = false)
        ALERT_TYPE_RESELLER -> cancelResellerReminder(context, record.itemId, updateCache = false)
        else -> cancelReminder(context, record.itemId, updateCache = false)
      }
    }
    context
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .remove(KEY_CACHED_ALARMS_JSON)
      .apply()
  }

  fun scheduleResellerOneDayBefore(
    context: Context,
    reseller: Reseller,
    settings: UserSettings = UserSettings(),
  ) {
    val record = scheduleResellerOneDayBeforeInternal(context, reseller, settings)
    updateSingleCachedReminder(context, "reseller:${reseller.id}", record)
  }

  private fun scheduleResellerOneDayBeforeInternal(
    context: Context,
    reseller: Reseller,
    settings: UserSettings = UserSettings(),
  ): CachedReminderRecord? {
    if (reseller.id.isBlank() || reseller.expirationMillis <= 0L) {
      cancelResellerReminder(context, reseller.id, updateCache = false)
      return null
    }
    ensureChannel(context)
    val now = System.currentTimeMillis()
    val oneDayAfterExpiration = reseller.expirationMillis + 86_400_000L
    if (oneDayAfterExpiration < now) {
      cancelResellerReminder(context, reseller.id, updateCache = false)
      return null
    }

    val triggerAtMillis =
      computeOneDayBeforeTriggerMillis(
        expirationMillis = reseller.expirationMillis,
        reminderHour = settings.reminderHour.toInt(),
      )
    if (triggerAtMillis <= now) {
      val lastNotified = getLastNotifiedResellerMillis(context, reseller.id)
      if (lastNotified == reseller.expirationMillis) {
        return null
      }
    }

    val record =
      CachedReminderRecord(
        key = "reseller:${reseller.id}",
        alertType = ALERT_TYPE_RESELLER,
        itemId = reseller.id,
        triggerAtMillis = triggerAtMillis,
        expirationOrTargetMillis = reseller.expirationMillis,
        clientName = reseller.name,
        clientPhone = reseller.phone,
        creditsCount = reseller.creditsCount,
        amountFormatted = Formatters.formatCurrency(reseller.computedTotal),
        dateText = Formatters.formatDate(reseller.expirationMillis),
        whatsAppMessage =
          WhatsAppHelper.buildResellerSummaryMessage(
            reseller = reseller,
            settings = settings,
            forceTomorrowLabel = true,
          ),
        countryCode = settings.defaultCountryCode,
        paymentSummary = WhatsAppHelper.buildCompactPaymentSummary(settings),
      )
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntentFromRecord(context, record)
    val effectiveTrigger = if (triggerAtMillis <= now) now + 5_000L else triggerAtMillis
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, effectiveTrigger, pendingIntent)
    return record
  }

  fun cancelResellerReminder(context: Context, resellerId: String, updateCache: Boolean = true) {
    if (resellerId.isBlank()) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, VpnReminderReceiver::class.java).apply {
        action = ACTION_RESELLER_EXPIRATION
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        resellerRequestCode(resellerId),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.cancel(pendingIntent)
    if (updateCache) {
      updateSingleCachedReminder(context, "reseller:$resellerId", null)
    }
  }

  fun markResellerNotified(context: Context, resellerId: String, expirationMillis: Long) {
    if (resellerId.isBlank() || expirationMillis <= 0L) return
    context
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putLong("reseller_$resellerId", expirationMillis)
      .apply()
  }

  private fun getLastNotifiedResellerMillis(context: Context, resellerId: String): Long =
    context
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getLong("reseller_$resellerId", 0L)

  fun scheduleOneDayBefore(
    context: Context,
    account: VpnAccount,
    settings: UserSettings = UserSettings(),
  ) {
    val record = scheduleOneDayBeforeInternal(context, account, settings)
    updateSingleCachedReminder(context, "exp:${account.id}", record)
  }

  private fun scheduleOneDayBeforeInternal(
    context: Context,
    account: VpnAccount,
    settings: UserSettings = UserSettings(),
  ): CachedReminderRecord? {
    if (account.id.isBlank()) return null
    ensureChannel(context)

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val triggerAtMillis =
      computeOneDayBeforeTriggerMillis(
        expirationMillis = account.expirationMillis,
        reminderHour = settings.reminderHour.toInt(),
      )
    val now = System.currentTimeMillis()

    val oneDayAfterExpiration = account.expirationMillis + 86_400_000L
    if (oneDayAfterExpiration < now) {
      cancelReminder(context, account.id, updateCache = false)
      return null
    }

    val record =
      CachedReminderRecord(
        key = "exp:${account.id}",
        alertType = ALERT_TYPE_EXPIRATION,
        itemId = account.id,
        triggerAtMillis = triggerAtMillis,
        expirationOrTargetMillis = account.expirationMillis,
        clientName = account.clientName,
        clientPhone = account.clientPhone,
        vpnUsername = account.vpnUsername,
        amountFormatted = Formatters.formatCurrency(account.amountToCharge),
        dateText = Formatters.formatDate(account.expirationMillis),
        whatsAppMessage =
          WhatsAppHelper.buildVpnReminderMessage(
            vpn = account,
            settings = settings,
            forceTomorrowLabel = true,
          ),
        countryCode = settings.defaultCountryCode,
        paymentSummary = WhatsAppHelper.buildCompactPaymentSummary(settings),
      )
    val pendingIntent = buildPendingIntentFromRecord(context, record)
    val effectiveTrigger = if (triggerAtMillis <= now) now + 5_000L else triggerAtMillis
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, effectiveTrigger, pendingIntent)
    return record
  }

  fun schedulePaymentPromise(
    context: Context,
    account: VpnAccount,
    settings: UserSettings = UserSettings(),
  ) {
    val record = schedulePaymentPromiseInternal(context, account, settings)
    updateSingleCachedReminder(context, "promise:${account.id}", record)
  }

  private fun schedulePaymentPromiseInternal(
    context: Context,
    account: VpnAccount,
    settings: UserSettings = UserSettings(),
  ): CachedReminderRecord? {
    if (account.id.isBlank() || account.paymentPromiseMillis <= 0L || account.isPaid) {
      cancelPaymentPromiseReminder(context, account.id, updateCache = false)
      return null
    }
    ensureChannel(context)

    val now = System.currentTimeMillis()
    val daysUntilPromise = Formatters.daysUntilLocalDay(account.paymentPromiseMillis, now)
    if (daysUntilPromise < -1) {
      cancelPaymentPromiseReminder(context, account.id, updateCache = false)
      return null
    }

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val triggerAtMillis =
      computeOnDayTriggerMillis(
        targetMillis = account.paymentPromiseMillis,
        reminderHour = settings.reminderHour.toInt(),
      )

    if (triggerAtMillis <= now) {
      val lastNotifiedPromise = getLastNotifiedPromiseMillis(context, account.id)
      if (lastNotifiedPromise == account.paymentPromiseMillis) {
        return null
      }
    }

    val record =
      CachedReminderRecord(
        key = "promise:${account.id}",
        alertType = ALERT_TYPE_PROMISE,
        itemId = account.id,
        triggerAtMillis = triggerAtMillis,
        expirationOrTargetMillis = account.paymentPromiseMillis,
        clientName = account.clientName,
        clientPhone = account.clientPhone,
        vpnUsername = account.vpnUsername,
        amountFormatted = Formatters.formatCurrency(account.amountToCharge),
        dateText = Formatters.formatDate(account.paymentPromiseMillis),
        promiseNote = account.paymentPromiseNote,
        whatsAppMessage = WhatsAppHelper.buildVpnReminderMessage(account, settings),
        countryCode = settings.defaultCountryCode,
        paymentSummary = WhatsAppHelper.buildCompactPaymentSummary(settings),
      )
    val pendingIntent = buildPendingIntentFromRecord(context, record)
    val effectiveTrigger = if (triggerAtMillis <= now) now + 5_000L else triggerAtMillis
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, effectiveTrigger, pendingIntent)
    return record
  }

  fun cancelReminder(context: Context, vpnId: String, updateCache: Boolean = true) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, VpnReminderReceiver::class.java).apply {
        action = ACTION_VPN_EXPIRATION
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        vpnId.hashCode(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.cancel(pendingIntent)
    if (updateCache && vpnId.isNotBlank()) {
      updateSingleCachedReminder(context, "exp:$vpnId", null)
    }
  }

  fun cancelPaymentPromiseReminder(context: Context, vpnId: String, updateCache: Boolean = true) {
    if (vpnId.isBlank()) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, VpnReminderReceiver::class.java).apply {
        action = ACTION_PAYMENT_PROMISE
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        promiseRequestCode(vpnId),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.cancel(pendingIntent)
    if (updateCache) {
      updateSingleCachedReminder(context, "promise:$vpnId", null)
    }
  }

  fun markPromiseNotified(context: Context, vpnId: String, promiseMillis: Long) {
    if (vpnId.isBlank() || promiseMillis <= 0L) return
    context
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putLong("promise_$vpnId", promiseMillis)
      .apply()
  }

  private fun getLastNotifiedPromiseMillis(context: Context, vpnId: String): Long =
    context
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getLong("promise_$vpnId", 0L)

  fun showNotification(
    context: Context,
    notificationId: Int,
    clientName: String,
    clientPhone: String,
    vpnUsername: String,
    amountFormatted: String,
    expirationDate: String,
    whatsAppMessage: String,
    defaultCountryCode: String = "",
    paymentSummary: String = "",
  ) {
    ensureChannel(context)
    if (!hasNotificationPermission(context)) return

    val tapIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId,
        tapIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val whatsAppIntent =
      WhatsAppHelper.buildWhatsAppIntent(clientPhone, whatsAppMessage, defaultCountryCode)
    val whatsAppPendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId + 100_000,
        whatsAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val paymentHint = buildOneLinePaymentHint(paymentSummary)
    val compactText =
      if (paymentHint.isNotBlank()) {
        "Vence $expirationDate · $amountFormatted · $paymentHint"
      } else {
        "Cuenta @$vpnUsername vence el $expirationDate · Cobrar $amountFormatted"
      }
    val paymentSection = if (paymentSummary.isNotBlank()) "\n\n$paymentSummary" else ""
    val builder =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("Cliente vence mañana: $clientName")
        .setContentText(compactText)
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText(
              "El servicio de $clientName (@$vpnUsername) vence el $expirationDate (en 1 día). " +
                "Monto a cobrar: $amountFormatted.$paymentSection\n\n" +
                "Tocá 'Avisar por WhatsApp' para enviarle el recordatorio con tus datos de pago."
            )
        )
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(contentPendingIntent)
        .addAction(
          android.R.drawable.ic_menu_send,
          "Avisar por WhatsApp",
          whatsAppPendingIntent,
        )

    NotificationManagerCompat.from(context).notify(notificationId, builder.build())
  }

  fun showPaymentPromiseNotification(
    context: Context,
    notificationId: Int,
    clientName: String,
    clientPhone: String,
    vpnUsername: String,
    amountFormatted: String,
    promiseDate: String,
    promiseNote: String,
    whatsAppMessage: String,
    defaultCountryCode: String = "",
    paymentSummary: String = "",
  ) {
    ensureChannel(context)
    if (!hasNotificationPermission(context)) return

    val tapIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId,
        tapIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val whatsAppIntent =
      WhatsAppHelper.buildWhatsAppIntent(clientPhone, whatsAppMessage, defaultCountryCode)
    val whatsAppPendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId + 200_000,
        whatsAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val noteSuffix = if (promiseNote.isNotBlank()) " Nota: \"$promiseNote\"." else ""
    val paymentHint = buildOneLinePaymentHint(paymentSummary)
    val compactText =
      if (paymentHint.isNotBlank()) {
        "Prometió pagar $amountFormatted hoy ($promiseDate) · $paymentHint"
      } else {
        "Prometió pagar $amountFormatted hoy ($promiseDate) · @$vpnUsername"
      }
    val paymentSection = if (paymentSummary.isNotBlank()) "\n\n$paymentSummary" else ""
    val builder =
      NotificationCompat.Builder(context, PROMISE_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("Promesa de pago hoy: $clientName")
        .setContentText(compactText)
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText(
              "$clientName (@$vpnUsername) tiene promesa de pago para hoy ($promiseDate) por $amountFormatted.$noteSuffix$paymentSection\n\n" +
                "Tocá 'Avisar por WhatsApp' o abrí la app para registrar el cobro."
            )
        )
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(contentPendingIntent)
        .addAction(
          android.R.drawable.ic_menu_send,
          "Avisar por WhatsApp",
          whatsAppPendingIntent,
        )

    NotificationManagerCompat.from(context).notify(notificationId, builder.build())
  }

  fun showResellerNotification(
    context: Context,
    notificationId: Int,
    resellerName: String,
    resellerPhone: String,
    creditsCount: Long,
    amountFormatted: String,
    expirationDate: String,
    whatsAppMessage: String,
    defaultCountryCode: String = "",
    paymentSummary: String = "",
  ) {
    ensureChannel(context)
    if (!hasNotificationPermission(context)) return

    val tapIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId,
        tapIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val whatsAppIntent =
      WhatsAppHelper.buildWhatsAppIntent(resellerPhone, whatsAppMessage, defaultCountryCode)
    val whatsAppPendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId + 300_000,
        whatsAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val paymentHint = buildOneLinePaymentHint(paymentSummary)
    val compactText =
      if (paymentHint.isNotBlank()) {
        "$creditsCount créditos · $amountFormatted · $paymentHint"
      } else {
        "$creditsCount créditos · Cobrar $amountFormatted ($expirationDate)"
      }
    val paymentSection = if (paymentSummary.isNotBlank()) "\n\n$paymentSummary" else ""
    val builder =
      NotificationCompat.Builder(context, RESELLER_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("Revendedor vence mañana: $resellerName")
        .setContentText(compactText)
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText(
              "El ciclo de 30 días de $resellerName ($creditsCount créditos) vence el $expirationDate. " +
                "Total a cobrar: $amountFormatted.$paymentSection\n\n" +
                "Tocá 'Avisar por WhatsApp' para enviarle el resumen con tus datos de pago."
            )
        )
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(contentPendingIntent)
        .addAction(
          android.R.drawable.ic_menu_send,
          "Avisar por WhatsApp",
          whatsAppPendingIntent,
        )

    NotificationManagerCompat.from(context).notify(notificationId, builder.build())
  }

  fun showAdminPinNotification(
    context: Context,
    challengeId: String,
    displayName: String,
    accountId: String,
    formattedPin: String,
    deviceInfo: String = "",
  ) {
    ensureChannel(context)
    if (!hasNotificationPermission(context)) return

    val tapIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val notificationId = ("admin_pin:$challengeId").hashCode()
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId,
        tapIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val deviceLine =
      if (deviceInfo.isNotBlank()) "\nDispositivo: $deviceInfo" else ""
    val deviceSummary =
      if (deviceInfo.isNotBlank()) " desde $deviceInfo" else ""

    val builder =
      NotificationCompat.Builder(context, ADMIN_PIN_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("PIN de acceso: $formattedPin")
        .setContentText("$displayName (@$accountId)$deviceSummary")
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText(
              "$displayName (@$accountId) inició sesión con su usuario y contraseña.$deviceLine\n" +
                "PIN aleatorio: $formattedPin\n" +
                "Abrí Malvinas Pro Service para verlo o rechazar el ingreso."
            )
        )
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(contentPendingIntent)

    NotificationManagerCompat.from(context).notify(notificationId, builder.build())
  }

  fun sendTestNotification(
    context: Context,
    settings: UserSettings = UserSettings(),
  ) {
    val tomorrowMillis = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 1)
    val dateStr = Formatters.formatDate(tomorrowMillis)
    val amountStr = Formatters.formatCurrency(10000.0)
    val demoAccount =
      VpnAccount(
        clientName = "Prueba Malvinas Pro",
        vpnUsername = "cliente_demo",
        planName = "Internet Ilimitado",
        amountToCharge = 10000.0,
        expirationMillis = tomorrowMillis,
      )
    showNotification(
      context = context,
      notificationId = 9901,
      clientName = demoAccount.clientName,
      clientPhone = "",
      vpnUsername = demoAccount.vpnUsername,
      amountFormatted = amountStr,
      expirationDate = dateStr,
      whatsAppMessage =
        WhatsAppHelper.buildVpnReminderMessage(
          vpn = demoAccount,
          settings = settings,
          forceTomorrowLabel = true,
        ),
      defaultCountryCode = settings.defaultCountryCode,
      paymentSummary = WhatsAppHelper.buildCompactPaymentSummary(settings),
    )
  }

  private fun buildPendingIntentFromRecord(
    context: Context,
    record: CachedReminderRecord,
  ): PendingIntent {
    val actionName: String
    val requestCode: Int
    val intent = Intent(context, VpnReminderReceiver::class.java)
    when (record.alertType) {
      ALERT_TYPE_PROMISE -> {
        actionName = ACTION_PAYMENT_PROMISE
        requestCode = promiseRequestCode(record.itemId)
        intent.putExtra(EXTRA_PROMISE_DATE, record.dateText)
        intent.putExtra(EXTRA_PROMISE_MILLIS, record.expirationOrTargetMillis)
        intent.putExtra(EXTRA_PROMISE_NOTE, record.promiseNote)
      }
      ALERT_TYPE_RESELLER -> {
        actionName = ACTION_RESELLER_EXPIRATION
        requestCode = resellerRequestCode(record.itemId)
        intent.putExtra(EXTRA_CREDITS_COUNT, record.creditsCount)
        intent.putExtra(EXTRA_EXPIRATION_DATE, record.dateText)
        intent.putExtra(EXTRA_PROMISE_MILLIS, record.expirationOrTargetMillis)
      }
      else -> {
        actionName = ACTION_VPN_EXPIRATION
        requestCode = record.itemId.hashCode()
        intent.putExtra(EXTRA_EXPIRATION_DATE, record.dateText)
      }
    }
    intent.apply {
      action = actionName
      putExtra(EXTRA_ALERT_TYPE, record.alertType)
      putExtra(EXTRA_VPN_ID, record.itemId)
      putExtra(EXTRA_CLIENT_NAME, record.clientName)
      putExtra(EXTRA_CLIENT_PHONE, record.clientPhone)
      putExtra(EXTRA_VPN_USERNAME, record.vpnUsername)
      putExtra(EXTRA_AMOUNT_FORMATTED, record.amountFormatted)
      putExtra(EXTRA_WHATSAPP_MESSAGE, record.whatsAppMessage)
      putExtra(EXTRA_COUNTRY_CODE, record.countryCode)
      putExtra(EXTRA_PAYMENT_SUMMARY, record.paymentSummary)
    }
    return PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  private fun updateSingleCachedReminder(
    context: Context,
    key: String,
    record: CachedReminderRecord?,
  ) {
    val map = loadCachedReminders(context).toMutableMap()
    if (record == null) {
      map.remove(key)
    } else {
      map[key] = record
    }
    saveCachedReminders(context, map.values.toList())
  }

  private fun loadCachedReminders(context: Context): Map<String, CachedReminderRecord> {
    val raw =
      context
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_CACHED_ALARMS_JSON, null)
        ?: return emptyMap()
    return parseCachedReminders(raw).associateBy { it.key }
  }

  private fun saveCachedReminders(context: Context, records: List<CachedReminderRecord>) {
    val json = serializeCachedReminders(records)
    context
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_CACHED_ALARMS_JSON, json)
      .apply()
  }

  private const val CACHE_FORMAT_HEADER = "v1"

  internal fun serializeCachedReminders(records: List<CachedReminderRecord>): String {
    if (records.isEmpty()) return ""
    return buildString {
      append(CACHE_FORMAT_HEADER)
      records.forEach { rec ->
        append('\n')
        append(escapeCacheField(rec.key)).append('\t')
        append(escapeCacheField(rec.alertType)).append('\t')
        append(escapeCacheField(rec.itemId)).append('\t')
        append(rec.triggerAtMillis).append('\t')
        append(rec.expirationOrTargetMillis).append('\t')
        append(escapeCacheField(rec.clientName)).append('\t')
        append(escapeCacheField(rec.clientPhone)).append('\t')
        append(escapeCacheField(rec.vpnUsername)).append('\t')
        append(rec.creditsCount).append('\t')
        append(escapeCacheField(rec.amountFormatted)).append('\t')
        append(escapeCacheField(rec.dateText)).append('\t')
        append(escapeCacheField(rec.promiseNote)).append('\t')
        append(escapeCacheField(rec.whatsAppMessage)).append('\t')
        append(escapeCacheField(rec.countryCode)).append('\t')
        append(escapeCacheField(rec.paymentSummary))
      }
    }
  }

  internal fun parseCachedReminders(rawData: String): List<CachedReminderRecord> {
    if (rawData.isBlank()) return emptyList()
    val lines = rawData.split('\n')
    if (lines.firstOrNull() != CACHE_FORMAT_HEADER) return emptyList()
    return buildList {
      for (idx in 1 until lines.size) {
        val line = lines[idx]
        if (line.isBlank()) continue
        val parts = line.split('\t')
        if (parts.size < 14) continue
        val key = unescapeCacheField(parts[0])
        val itemId = unescapeCacheField(parts[2])
        if (key.isBlank() || itemId.isBlank()) continue
        val triggerAtMillis = parts[3].toLongOrNull() ?: continue
        val expirationOrTargetMillis = parts[4].toLongOrNull() ?: continue
        val creditsCount = parts[8].toLongOrNull() ?: 0L
        add(
          CachedReminderRecord(
            key = key,
            alertType = unescapeCacheField(parts[1]).ifBlank { ALERT_TYPE_EXPIRATION },
            itemId = itemId,
            triggerAtMillis = triggerAtMillis,
            expirationOrTargetMillis = expirationOrTargetMillis,
            clientName = unescapeCacheField(parts[5]).ifBlank { "Cliente" },
            clientPhone = unescapeCacheField(parts[6]),
            vpnUsername = unescapeCacheField(parts[7]),
            creditsCount = creditsCount,
            amountFormatted = unescapeCacheField(parts[9]),
            dateText = unescapeCacheField(parts[10]),
            promiseNote = unescapeCacheField(parts[11]),
            whatsAppMessage = unescapeCacheField(parts[12]),
            countryCode = unescapeCacheField(parts[13]),
            paymentSummary = if (parts.size >= 15) unescapeCacheField(parts[14]) else "",
          )
        )
      }
    }
  }

  private fun escapeCacheField(value: String): String {
    if (value.isEmpty()) return ""
    val sb = StringBuilder(value.length)
    value.forEach { ch ->
      when (ch) {
        '\\' -> sb.append("\\\\")
        '\t' -> sb.append("\\t")
        '\n' -> sb.append("\\n")
        '\r' -> sb.append("\\r")
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  private fun unescapeCacheField(value: String): String {
    if (value.isEmpty() || !value.contains('\\')) return value
    val sb = StringBuilder(value.length)
    var i = 0
    while (i < value.length) {
      val ch = value[i]
      if (ch == '\\' && i + 1 < value.length) {
        when (value[i + 1]) {
          '\\' -> sb.append('\\')
          't' -> sb.append('\t')
          'n' -> sb.append('\n')
          'r' -> sb.append('\r')
          else -> {
            sb.append('\\')
            sb.append(value[i + 1])
          }
        }
        i += 2
      } else {
        sb.append(ch)
        i++
      }
    }
    return sb.toString()
  }

  internal fun promiseRequestCode(vpnId: String): Int = ("promise:$vpnId").hashCode()

  internal fun resellerRequestCode(resellerId: String): Int = ("reseller:$resellerId").hashCode()

  internal fun computeOneDayBeforeTriggerMillis(
    expirationMillis: Long,
    reminderHour: Int = 9,
  ): Long {
    val clampedHour = reminderHour.coerceIn(0, 23)
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = expirationMillis
        add(Calendar.DAY_OF_YEAR, -1)
        set(Calendar.HOUR_OF_DAY, clampedHour)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    return cal.timeInMillis
  }

  internal fun buildOneLinePaymentHint(paymentSummary: String): String {
    if (paymentSummary.isBlank()) return ""
    val detailLines =
      paymentSummary
        .lines()
        .map { it.trim() }
        .filter { it.isNotBlank() && !it.startsWith("Datos de pago", ignoreCase = true) }
    if (detailLines.isEmpty()) return ""
    val preferred =
      detailLines.firstOrNull { it.startsWith("Alias:", ignoreCase = true) }
        ?: detailLines.firstOrNull { it.startsWith("CBU/CVU:", ignoreCase = true) }
        ?: detailLines.first()
    return "Datos de pago · $preferred"
  }

  internal fun computeOnDayTriggerMillis(
    targetMillis: Long,
    reminderHour: Int = 9,
  ): Long {
    val clampedHour = reminderHour.coerceIn(0, 23)
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = targetMillis
        set(Calendar.HOUR_OF_DAY, clampedHour)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    return cal.timeInMillis
  }
}
