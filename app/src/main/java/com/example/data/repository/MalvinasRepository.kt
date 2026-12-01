package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.FinancialTransaction
import com.example.data.model.RecurringExpense
import com.example.data.model.Reseller
import com.example.data.model.ServicePlan
import com.example.data.model.ProfileType
import com.example.data.model.TransactionType
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount
import com.example.util.ClientCsvImportSummary
import com.example.util.CloudBackupPayload
import com.example.util.Formatters
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MalvinasRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(
    context: Context
  ) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("El usuario debe iniciar sesión con Google primero.")

  // --- Transactions (Monthly Income & Expenses) ---

  fun observeTransactions(userId: String): Flow<List<FinancialTransaction>> = flow {
    val path = "users/$userId/transactions"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("transactions")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(FinancialTransaction::class.java, ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.dateMillis }
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  suspend fun addTransaction(transaction: FinancialTransaction): Result<String> {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid).collection("transactions").document()
    val payload =
      mapOf(
        "userId" to uid,
        "profileType" to transaction.profileType,
        "type" to transaction.type,
        "title" to transaction.title.trim(),
        "category" to transaction.category.trim(),
        "amount" to transaction.amount,
        "monthKey" to transaction.monthKey,
        "dateMillis" to transaction.dateMillis,
        "linkedClientId" to transaction.linkedClientId,
        "notes" to transaction.notes.trim(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun updateTransaction(transaction: FinancialTransaction): Result<Unit> {
    val uid = requireUserId()
    require(transaction.id.isNotBlank()) { "El ID del movimiento es requerido." }
    val docRef =
      db.collection("users").document(uid).collection("transactions").document(transaction.id)
    val updates =
      mapOf(
        "profileType" to transaction.profileType,
        "type" to transaction.type,
        "title" to transaction.title.trim(),
        "category" to transaction.category.trim(),
        "amount" to transaction.amount,
        "monthKey" to transaction.monthKey,
        "dateMillis" to transaction.dateMillis,
        "linkedClientId" to transaction.linkedClientId,
        "notes" to transaction.notes.trim(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun deleteTransaction(transactionId: String): Result<Unit> {
    val uid = requireUserId()
    val docRef =
      db.collection("users").document(uid).collection("transactions").document(transactionId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path, auth)
      Result.failure(e)
    }
  }

  // --- VPN Accounts (Expiration Dates, Charges & 1-Day Alerts) ---

  fun observeVpnAccounts(userId: String): Flow<List<VpnAccount>> = flow {
    val path = "users/$userId/vpnAccounts"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("vpnAccounts")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(VpnAccount::class.java, ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.expirationMillis }
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  suspend fun addVpnAccount(vpn: VpnAccount): Result<String> {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid).collection("vpnAccounts").document()
    val payload =
      mapOf(
        "userId" to uid,
        "profileType" to vpn.profileType,
        "clientSegment" to VpnAccount.normalizeSegment(vpn.clientSegment),
        "archived" to vpn.archived,
        "clientName" to vpn.clientName.trim(),
        "clientPhone" to vpn.clientPhone.trim(),
        "vpnUsername" to vpn.vpnUsername.trim(),
        "planName" to vpn.planName.trim(),
        "amountToCharge" to vpn.amountToCharge,
        "expirationMillis" to vpn.expirationMillis,
        "isPaid" to vpn.isPaid,
        "notifyOneDayBefore" to vpn.notifyOneDayBefore,
        "paymentPromiseMillis" to vpn.paymentPromiseMillis.coerceAtLeast(0L),
        "paymentPromiseNote" to vpn.paymentPromiseNote.trim().take(160),
        "statusTag" to vpn.statusTag.trim().take(40),
        "referredBy" to vpn.referredBy.trim().take(80),
        "notes" to vpn.notes.trim().take(300),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun updateVpnAccount(vpn: VpnAccount): Result<Unit> {
    val uid = requireUserId()
    require(vpn.id.isNotBlank()) { "El ID de cuenta VPN es requerido." }
    val docRef = db.collection("users").document(uid).collection("vpnAccounts").document(vpn.id)
    val updates =
      mapOf(
        "profileType" to vpn.profileType,
        "clientSegment" to VpnAccount.normalizeSegment(vpn.clientSegment),
        "archived" to vpn.archived,
        "clientName" to vpn.clientName.trim().take(80),
        "clientPhone" to vpn.clientPhone.trim().take(30),
        "vpnUsername" to vpn.vpnUsername.trim().take(60),
        "planName" to vpn.planName.trim().take(60),
        "amountToCharge" to vpn.amountToCharge,
        "expirationMillis" to vpn.expirationMillis,
        "isPaid" to vpn.isPaid,
        "notifyOneDayBefore" to vpn.notifyOneDayBefore,
        "paymentPromiseMillis" to vpn.paymentPromiseMillis.coerceAtLeast(0L),
        "paymentPromiseNote" to vpn.paymentPromiseNote.trim().take(160),
        "statusTag" to vpn.statusTag.trim().take(40),
        "referredBy" to vpn.referredBy.trim().take(80),
        "notes" to vpn.notes.trim().take(300),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun renewVpnAccount(
    vpn: VpnAccount,
    newExpirationMillis: Long,
    monthKey: String,
    recordIncome: Boolean,
    nowMillis: Long = System.currentTimeMillis(),
  ): Result<Unit> {
    val uid = requireUserId()
    val vpnRef = db.collection("users").document(uid).collection("vpnAccounts").document(vpn.id)
    return try {
      val batch = db.batch()
      batch.update(
        vpnRef,
        mapOf(
          "expirationMillis" to newExpirationMillis,
          "isPaid" to true,
          "paymentPromiseMillis" to 0L,
          "paymentPromiseNote" to "",
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )

      if (recordIncome && vpn.amountToCharge > 0.0) {
        val txRef = db.collection("users").document(uid).collection("transactions").document()
        batch.set(
          txRef,
          mapOf(
            "userId" to uid,
            "profileType" to vpn.profileType,
            "type" to TransactionType.INCOME.id,
            "title" to "Cliente: ${vpn.clientName} (@${vpn.vpnUsername})".take(100),
            "category" to "Clientes",
            "amount" to vpn.amountToCharge,
            "monthKey" to monthKey,
            "dateMillis" to nowMillis,
            "linkedClientId" to vpn.id,
            "notes" to "Renovación cliente",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      }

      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, vpnRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun grantReferralBonusDays(
    vpn: VpnAccount,
    newExpirationMillis: Long,
  ): Result<Unit> {
    val uid = requireUserId()
    require(vpn.id.isNotBlank()) { "El ID del cliente es requerido." }
    val docRef = db.collection("users").document(uid).collection("vpnAccounts").document(vpn.id)
    return try {
      docRef
        .update(
          mapOf(
            "expirationMillis" to newExpirationMillis.coerceAtLeast(0L),
            "isPaid" to true,
            "paymentPromiseMillis" to 0L,
            "paymentPromiseNote" to "",
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun updatePaymentPromise(
    vpn: VpnAccount,
    promiseMillis: Long,
    promiseNote: String,
  ): Result<Unit> {
    val uid = requireUserId()
    require(vpn.id.isNotBlank()) { "El ID de cuenta VPN es requerido." }
    val docRef = db.collection("users").document(uid).collection("vpnAccounts").document(vpn.id)
    val sanitizedMillis = promiseMillis.coerceAtLeast(0L)
    val sanitizedNote = if (sanitizedMillis > 0L) promiseNote.trim().take(160) else ""
    val updates =
      buildMap<String, Any> {
        put("paymentPromiseMillis", sanitizedMillis)
        put("paymentPromiseNote", sanitizedNote)
        if (sanitizedMillis > 0L) {
          put("isPaid", false)
        }
        put("updatedAt", FieldValue.serverTimestamp())
      }
    return try {
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun setVpnArchived(vpnId: String, archived: Boolean): Result<Unit> {
    val uid = requireUserId()
    require(vpnId.isNotBlank()) { "El ID del cliente es requerido." }
    val docRef = db.collection("users").document(uid).collection("vpnAccounts").document(vpnId)
    val updates =
      buildMap<String, Any> {
        put("archived", archived)
        if (archived) {
          put("paymentPromiseMillis", 0L)
          put("paymentPromiseNote", "")
        }
        put("updatedAt", FieldValue.serverTimestamp())
      }
    return try {
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun batchRenewVpnAccounts(
    vpns: List<VpnAccount>,
    newExpirationById: Map<String, Long>,
    monthKey: String,
    recordIncome: Boolean,
    nowMillis: Long = System.currentTimeMillis(),
  ): Result<Int> {
    val uid = requireUserId()
    val validVpns = vpns.filter { it.id.isNotBlank() && newExpirationById.containsKey(it.id) }
    if (validVpns.isEmpty()) return Result.success(0)
    val userRef = db.collection("users").document(uid)
    return try {
      validVpns.chunked(200).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { vpn ->
          val nextExp = newExpirationById[vpn.id] ?: return@forEach
          val vpnRef = userRef.collection("vpnAccounts").document(vpn.id)
          batch.update(
            vpnRef,
            mapOf(
              "expirationMillis" to nextExp.coerceAtLeast(0L),
              "isPaid" to true,
              "archived" to false,
              "paymentPromiseMillis" to 0L,
              "paymentPromiseNote" to "",
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          if (recordIncome && vpn.amountToCharge > 0.0) {
            val txRef = userRef.collection("transactions").document()
            batch.set(
              txRef,
              mapOf(
                "userId" to uid,
                "profileType" to vpn.profileType,
                "type" to TransactionType.INCOME.id,
                "title" to "Cliente: ${vpn.clientName} (@${vpn.vpnUsername})".take(100),
                "category" to if (vpn.isGroupClient) "Grupo" else "Clientes",
                "amount" to vpn.amountToCharge.coerceIn(0.01, 1_000_000_000.0),
                "monthKey" to monthKey,
                "dateMillis" to nowMillis,
                "linkedClientId" to vpn.id,
                "notes" to "Cobro en lote",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        batch.commit().await()
      }
      Result.success(validVpns.size)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userRef.collection("vpnAccounts").path, auth)
      Result.failure(e)
    }
  }

  suspend fun batchUpdateVpnPrices(updates: List<Pair<String, Double>>): Result<Int> {
    val uid = requireUserId()
    val valid = updates.filter { it.first.isNotBlank() && it.second.isFinite() && it.second >= 0.0 }
    if (valid.isEmpty()) return Result.success(0)
    val collectionRef = db.collection("users").document(uid).collection("vpnAccounts")
    return try {
      valid.chunked(400).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { (vpnId, newAmount) ->
          val ref = collectionRef.document(vpnId)
          batch.update(
            ref,
            mapOf(
              "amountToCharge" to newAmount.coerceIn(0.0, 1_000_000_000.0),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        batch.commit().await()
      }
      Result.success(valid.size)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, collectionRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun batchUpdateVpnSegment(
    vpnIds: List<String>,
    clientSegment: String,
    updatedAmount: Double? = null,
  ): Result<Int> {
    val uid = requireUserId()
    val validIds = vpnIds.filter { it.isNotBlank() }.distinct()
    if (validIds.isEmpty()) return Result.success(0)
    val safeSegment = VpnAccount.normalizeSegment(clientSegment)
    val collectionRef = db.collection("users").document(uid).collection("vpnAccounts")
    return try {
      validIds.chunked(400).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { vpnId ->
          val ref = collectionRef.document(vpnId)
          val fields =
            mutableMapOf<String, Any>(
              "clientSegment" to safeSegment,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          if (updatedAmount != null && updatedAmount.isFinite() && updatedAmount >= 0.0) {
            fields["amountToCharge"] = updatedAmount.coerceIn(0.0, 1_000_000_000.0)
          }
          batch.update(ref, fields)
        }
        batch.commit().await()
      }
      Result.success(validIds.size)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, collectionRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun deleteVpnAccount(vpnId: String): Result<Unit> {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid).collection("vpnAccounts").document(vpnId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun importVpnAccounts(accounts: List<VpnAccount>): Result<ClientCsvImportSummary> {
    val uid = requireUserId()
    val collectionRef = db.collection("users").document(uid).collection("vpnAccounts")
    return try {
      val existingKeys =
        collectionRef.get().await().toObjects(VpnAccount::class.java)
          .map { "${it.profileType}|${it.vpnUsername.trim().lowercase()}" }
          .toHashSet()

      val ops =
        mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()
      var skippedDuplicates = 0

      accounts.forEach { vpn ->
        val cleanName = vpn.clientName.trim().take(80)
        val cleanUser = vpn.vpnUsername.trim().take(60)
        if (cleanName.isBlank() || cleanUser.isBlank()) return@forEach

        val safeProfile = ProfileType.fromId(vpn.profileType).id
        val dedupKey = "$safeProfile|${cleanUser.lowercase()}"
        if (!existingKeys.add(dedupKey)) {
          skippedDuplicates++
          return@forEach
        }

        val ref = collectionRef.document()
        ops.add(
          ref to
            mapOf(
              "userId" to uid,
              "profileType" to safeProfile,
              "clientSegment" to VpnAccount.normalizeSegment(vpn.clientSegment),
              "archived" to vpn.archived,
              "clientName" to cleanName,
              "clientPhone" to vpn.clientPhone.trim().take(30),
              "vpnUsername" to cleanUser,
              "planName" to vpn.planName.trim().take(60),
              "amountToCharge" to vpn.amountToCharge.coerceIn(0.0, 1_000_000_000.0),
              "expirationMillis" to vpn.expirationMillis.coerceAtLeast(0L),
              "isPaid" to vpn.isPaid,
              "notifyOneDayBefore" to vpn.notifyOneDayBefore,
              "paymentPromiseMillis" to vpn.paymentPromiseMillis.coerceAtLeast(0L),
              "paymentPromiseNote" to vpn.paymentPromiseNote.trim().take(160),
              "statusTag" to vpn.statusTag.trim().take(40),
              "referredBy" to vpn.referredBy.trim().take(80),
              "notes" to vpn.notes.trim().take(300),
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
      }

      ops.chunked(400).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { (ref, payload) -> batch.set(ref, payload) }
        batch.commit().await()
      }

      Result.success(
        ClientCsvImportSummary(
          importedCount = ops.size,
          skippedDuplicatesCount = skippedDuplicates,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, collectionRef.path, auth)
      Result.failure(e)
    }
  }

  // --- Resellers (Credit Counts, Unit Price & Total Value) ---

  fun observeResellers(userId: String): Flow<List<Reseller>> = flow {
    val path = "users/$userId/resellers"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("resellers")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(Reseller::class.java, ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareBy<Reseller> {
                if (it.expirationMillis > 0L) it.expirationMillis else Long.MAX_VALUE
              }.thenByDescending { it.computedTotal }.thenBy { it.name.lowercase() }
            )
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  suspend fun addReseller(reseller: Reseller): Result<String> {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid).collection("resellers").document()
    val credits = reseller.creditsCount.coerceIn(0L, 1_000_000L)
    val price = reseller.pricePerCredit.coerceIn(0.0, 1_000_000_000.0)
    val total = (credits * price).coerceIn(0.0, 1_000_000_000_000.0)
    val payload =
      mapOf(
        "userId" to uid,
        "profileType" to reseller.profileType,
        "name" to reseller.name.trim().take(80),
        "phone" to reseller.phone.trim().take(30),
        "creditsCount" to credits,
        "pricePerCredit" to price,
        "totalAmount" to total,
        "expirationMillis" to reseller.expirationMillis.coerceAtLeast(0L),
        "notes" to reseller.notes.trim().take(300),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun updateReseller(reseller: Reseller): Result<Unit> {
    val uid = requireUserId()
    require(reseller.id.isNotBlank()) { "El ID del revendedor es requerido." }
    val docRef = db.collection("users").document(uid).collection("resellers").document(reseller.id)
    val credits = reseller.creditsCount.coerceIn(0L, 1_000_000L)
    val price = reseller.pricePerCredit.coerceIn(0.0, 1_000_000_000.0)
    val total = (credits * price).coerceIn(0.0, 1_000_000_000_000.0)
    val updates =
      mapOf(
        "profileType" to reseller.profileType,
        "name" to reseller.name.trim().take(80),
        "phone" to reseller.phone.trim().take(30),
        "creditsCount" to credits,
        "pricePerCredit" to price,
        "totalAmount" to total,
        "expirationMillis" to reseller.expirationMillis.coerceAtLeast(0L),
        "notes" to reseller.notes.trim().take(300),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun renewResellerCycle(
    reseller: Reseller,
    newExpirationMillis: Long,
    monthKey: String,
    recordIncome: Boolean,
    nowMillis: Long = System.currentTimeMillis(),
  ): Result<Unit> {
    val uid = requireUserId()
    require(reseller.id.isNotBlank()) { "El ID del revendedor es requerido." }
    val resellerRef = db.collection("users").document(uid).collection("resellers").document(reseller.id)
    return try {
      val batch = db.batch()
      batch.update(
        resellerRef,
        mapOf(
          "expirationMillis" to newExpirationMillis.coerceAtLeast(0L),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )

      val amount = reseller.computedTotal
      if (recordIncome && amount > 0.0) {
        val txRef = db.collection("users").document(uid).collection("transactions").document()
        batch.set(
          txRef,
          mapOf(
            "userId" to uid,
            "profileType" to reseller.profileType,
            "type" to TransactionType.INCOME.id,
            "title" to "Revendedor: ${reseller.name} (${reseller.creditsCount} créd.)".take(100),
            "category" to "Revendedores",
            "amount" to amount,
            "monthKey" to monthKey,
            "dateMillis" to nowMillis,
            "linkedClientId" to reseller.id,
            "notes" to "Pago ciclo 30 días revendedor",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      }

      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, resellerRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun deleteReseller(resellerId: String): Result<Unit> {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid).collection("resellers").document(resellerId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path, auth)
      Result.failure(e)
    }
  }

  // --- Service Plans (Saved Pricing Presets) ---

  fun observeServicePlans(userId: String): Flow<List<ServicePlan>> = flow {
    val path = "users/$userId/servicePlans"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("servicePlans")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(ServicePlan::class.java, ServerTimestampBehavior.ESTIMATE)
            .sortedWith(compareBy<ServicePlan> { it.targetType }.thenBy { it.name.lowercase() })
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  suspend fun addServicePlan(plan: ServicePlan): Result<String> {
    val uid = requireUserId()
    val cleanName = plan.name.trim().take(60)
    if (cleanName.isBlank()) {
      return Result.failure(IllegalArgumentException("Ingresá un nombre para el plan."))
    }
    val safeTarget =
      if (plan.targetType == ServicePlan.TARGET_RESELLER) {
        ServicePlan.TARGET_RESELLER
      } else {
        ServicePlan.TARGET_CLIENT
      }
    val docRef = db.collection("users").document(uid).collection("servicePlans").document()
    val payload =
      mapOf(
        "userId" to uid,
        "name" to cleanName,
        "price" to plan.price.coerceIn(0.0, 1_000_000_000.0),
        "durationDays" to plan.durationDays.coerceIn(1L, 365L),
        "targetType" to safeTarget,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun updateServicePlan(plan: ServicePlan): Result<Unit> {
    val uid = requireUserId()
    require(plan.id.isNotBlank()) { "El ID del plan es requerido." }
    val cleanName = plan.name.trim().take(60)
    if (cleanName.isBlank()) {
      return Result.failure(IllegalArgumentException("Ingresá un nombre para el plan."))
    }
    val safeTarget =
      if (plan.targetType == ServicePlan.TARGET_RESELLER) {
        ServicePlan.TARGET_RESELLER
      } else {
        ServicePlan.TARGET_CLIENT
      }
    val docRef = db.collection("users").document(uid).collection("servicePlans").document(plan.id)
    val updates =
      mapOf(
        "name" to cleanName,
        "price" to plan.price.coerceIn(0.0, 1_000_000_000.0),
        "durationDays" to plan.durationDays.coerceIn(1L, 365L),
        "targetType" to safeTarget,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun deleteServicePlan(planId: String): Result<Unit> {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid).collection("servicePlans").document(planId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path, auth)
      Result.failure(e)
    }
  }

  // --- Recurring Fixed Expenses (VPS, Panels, Domains, Servers) ---

  fun observeRecurringExpenses(userId: String): Flow<List<RecurringExpense>> = flow {
    val path = "users/$userId/recurringExpenses"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("recurringExpenses")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(RecurringExpense::class.java, ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareByDescending<RecurringExpense> { it.active }
                .thenBy { it.dueDay }
                .thenBy { it.title.lowercase() }
            )
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  suspend fun addRecurringExpense(expense: RecurringExpense): Result<String> {
    val uid = requireUserId()
    val cleanTitle = expense.title.trim().take(100)
    if (cleanTitle.isBlank()) {
      return Result.failure(IllegalArgumentException("Ingresá un nombre para el gasto fijo."))
    }
    val safeAmount = expense.amount.coerceIn(0.01, 1_000_000_000.0)
    val docRef = db.collection("users").document(uid).collection("recurringExpenses").document()
    val payload =
      mapOf(
        "userId" to uid,
        "title" to cleanTitle,
        "category" to expense.category.trim().ifBlank { "Gastos fijos" }.take(50),
        "amount" to safeAmount,
        "dueDay" to expense.dueDay.coerceIn(1L, 31L),
        "active" to expense.active,
        "lastAppliedMonthKey" to expense.lastAppliedMonthKey.trim(),
        "notes" to expense.notes.trim().take(300),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun updateRecurringExpense(expense: RecurringExpense): Result<Unit> {
    val uid = requireUserId()
    require(expense.id.isNotBlank()) { "El ID del gasto fijo es requerido." }
    val cleanTitle = expense.title.trim().take(100)
    if (cleanTitle.isBlank()) {
      return Result.failure(IllegalArgumentException("Ingresá un nombre para el gasto fijo."))
    }
    val docRef =
      db.collection("users").document(uid).collection("recurringExpenses").document(expense.id)
    val updates =
      mapOf(
        "title" to cleanTitle,
        "category" to expense.category.trim().ifBlank { "Gastos fijos" }.take(50),
        "amount" to expense.amount.coerceIn(0.01, 1_000_000_000.0),
        "dueDay" to expense.dueDay.coerceIn(1L, 31L),
        "active" to expense.active,
        "lastAppliedMonthKey" to expense.lastAppliedMonthKey.trim(),
        "notes" to expense.notes.trim().take(300),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun deleteRecurringExpense(expenseId: String): Result<Unit> {
    val uid = requireUserId()
    val docRef =
      db.collection("users").document(uid).collection("recurringExpenses").document(expenseId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun applyRecurringExpensesForMonth(
    expenses: List<RecurringExpense>,
    monthKey: String,
  ): Result<Int> {
    val uid = requireUserId()
    val pending =
      expenses.filter {
        it.id.isNotBlank() && it.active && it.amount > 0.0 && !it.isAppliedForMonth(monthKey)
      }
    if (pending.isEmpty()) return Result.success(0)
    val userRef = db.collection("users").document(uid)
    return try {
      pending.chunked(200).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { expense ->
          val txRef = userRef.collection("transactions").document()
          val dateMillis = Formatters.localNoonForMonthAndDay(monthKey, expense.dueDay.toInt())
          batch.set(
            txRef,
            mapOf(
              "userId" to uid,
              "profileType" to ProfileType.PREMIUM.id,
              "type" to TransactionType.EXPENSE.id,
              "title" to expense.title.trim().take(100),
              "category" to expense.category.trim().ifBlank { "Gastos fijos" }.take(50),
              "amount" to expense.amount.coerceIn(0.01, 1_000_000_000.0),
              "monthKey" to monthKey,
              "dateMillis" to dateMillis,
              "linkedClientId" to "",
              "notes" to
                expense.notes.trim().ifBlank { "Gasto fijo mensual (día ${expense.dueDay})" }.take(300),
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          val expRef = userRef.collection("recurringExpenses").document(expense.id)
          batch.update(
            expRef,
            mapOf(
              "lastAppliedMonthKey" to monthKey,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        batch.commit().await()
      }
      Result.success(pending.size)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userRef.collection("recurringExpenses").path, auth)
      Result.failure(e)
    }
  }

  // --- User Settings (WhatsApp Templates, Reminder Hour & Defaults) ---

  fun observeUserSettings(userId: String): Flow<UserSettings> = flow {
    val docRef =
      db.collection("users")
        .document(userId)
        .collection("settings")
        .document(UserSettings.PREFERENCES_DOC_ID)
    emitAll(
      docRef
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(UserSettings::class.java, ServerTimestampBehavior.ESTIMATE)
              ?: UserSettings(userId = userId)
          } else {
            UserSettings(userId = userId)
          }
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.GET, docRef.path, userId)
          throw error
        }
    )
  }

  suspend fun saveUserSettings(settings: UserSettings): Result<Unit> {
    val uid = requireUserId()
    val docRef =
      db.collection("users")
        .document(uid)
        .collection("settings")
        .document(UserSettings.PREFERENCES_DOC_ID)
    val sanitizedBusiness =
      settings.businessName.trim().ifBlank { UserSettings.DEFAULT_BUSINESS_NAME }.take(80)
    val sanitizedClientTemplate =
      settings.whatsappClientTemplate.trim().ifBlank { UserSettings.DEFAULT_CLIENT_TEMPLATE }.take(1500)
    val sanitizedVpnTemplate =
      settings.whatsappVpnTemplate.trim().ifBlank { UserSettings.DEFAULT_VPN_TEMPLATE }.take(1500)
    val sanitizedCountry = settings.defaultCountryCode.filter { it.isDigit() }.take(10)
    val clampedHour = settings.reminderHour.coerceIn(0L, 23L)
    val clampedVpnDays = settings.defaultVpnDays.coerceIn(1L, 365L)
    val sanitizedAlias = settings.paymentAlias.trim().take(80)
    val sanitizedCbuCvu = settings.paymentCbuCvu.trim().take(40)
    val sanitizedHolder = settings.paymentHolderName.trim().take(80)
    val sanitizedBank = settings.paymentBankOrWallet.trim().take(60)
    val rawLink = settings.paymentLink.trim().take(250)
    val sanitizedLink =
      when {
        rawLink.isBlank() -> ""
        rawLink.startsWith("https://", ignoreCase = true) ||
          rawLink.startsWith("http://", ignoreCase = true) -> rawLink
        !rawLink.contains("://") && rawLink.contains(".") && !rawLink.contains(" ") ->
          "https://$rawLink".take(250)
        else ->
          return Result.failure(
            IllegalArgumentException("El link de pago debe comenzar con https://")
          )
      }

    return try {
      val existingSnapshot = docRef.get().await()
      if (!existingSnapshot.exists()) {
        val createPayload =
          mapOf(
            "userId" to uid,
            "businessName" to sanitizedBusiness,
            "whatsappClientTemplate" to sanitizedClientTemplate,
            "whatsappVpnTemplate" to sanitizedVpnTemplate,
            "defaultCountryCode" to sanitizedCountry,
            "reminderHour" to clampedHour,
            "defaultVpnDays" to clampedVpnDays,
            "autoRecordIncomeOnPay" to settings.autoRecordIncomeOnPay,
            "paymentAlias" to sanitizedAlias,
            "paymentCbuCvu" to sanitizedCbuCvu,
            "paymentHolderName" to sanitizedHolder,
            "paymentBankOrWallet" to sanitizedBank,
            "paymentLink" to sanitizedLink,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(createPayload).await()
      } else {
        val updatePayload =
          mapOf(
            "businessName" to sanitizedBusiness,
            "whatsappClientTemplate" to sanitizedClientTemplate,
            "whatsappVpnTemplate" to sanitizedVpnTemplate,
            "defaultCountryCode" to sanitizedCountry,
            "reminderHour" to clampedHour,
            "defaultVpnDays" to clampedVpnDays,
            "autoRecordIncomeOnPay" to settings.autoRecordIncomeOnPay,
            "paymentAlias" to sanitizedAlias,
            "paymentCbuCvu" to sanitizedCbuCvu,
            "paymentHolderName" to sanitizedHolder,
            "paymentBankOrWallet" to sanitizedBank,
            "paymentLink" to sanitizedLink,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
      Result.failure(e)
    }
  }

  // --- Cloud Sync Verification & Google Account Backup Restore ---

  data class CloudSyncReport(
    val syncedAtMillis: Long,
    val transactionsCount: Int,
    val vpnAccountsCount: Int,
    val resellersCount: Int = 0,
    val servicePlansCount: Int = 0,
    val recurringExpensesCount: Int = 0,
    val hasSettingsDoc: Boolean,
    val isFromServer: Boolean,
  ) {
    val totalRecords: Int
      get() =
        transactionsCount +
          vpnAccountsCount +
          resellersCount +
          servicePlansCount +
          recurringExpensesCount +
          if (hasSettingsDoc) 1 else 0
  }

  suspend fun syncCloudNow(userId: String): Result<CloudSyncReport> {
    val uid = requireUserId()
    if (uid != userId) {
      return Result.failure(IllegalStateException("La sesión activa de Google no coincide."))
    }
    val userRef = db.collection("users").document(uid)
    return try {
      db.waitForPendingWrites().await()
      val txSnap = userRef.collection("transactions").get(Source.SERVER).await()
      val vpnSnap = userRef.collection("vpnAccounts").get(Source.SERVER).await()
      val resellersSnap = userRef.collection("resellers").get(Source.SERVER).await()
      val plansSnap = userRef.collection("servicePlans").get(Source.SERVER).await()
      val recurringSnap = userRef.collection("recurringExpenses").get(Source.SERVER).await()
      val settingsSnap =
        userRef.collection("settings").document(UserSettings.PREFERENCES_DOC_ID).get(Source.SERVER).await()
      Result.success(
        CloudSyncReport(
          syncedAtMillis = System.currentTimeMillis(),
          transactionsCount = txSnap.size(),
          vpnAccountsCount = vpnSnap.size(),
          resellersCount = resellersSnap.size(),
          servicePlansCount = plansSnap.size(),
          recurringExpensesCount = recurringSnap.size(),
          hasSettingsDoc = settingsSnap.exists(),
          isFromServer = true,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, userRef.path, auth)
      Result.failure(e)
    }
  }

  suspend fun importCloudBackup(backup: CloudBackupPayload): Result<Int> {
    val uid = requireUserId()
    val userRef = db.collection("users").document(uid)
    return try {
      val settingsResult = saveUserSettings(backup.settings.copy(userId = uid))
      if (settingsResult.isFailure) {
        return Result.failure(
          settingsResult.exceptionOrNull() ?: IllegalStateException("No se pudieron restaurar los ajustes.")
        )
      }

      val existingTxKeys =
        userRef.collection("transactions").get().await().toObjects(FinancialTransaction::class.java)
          .map { "${it.profileType}|${it.type}|${it.title}|${it.amount}|${it.monthKey}|${it.dateMillis}" }
          .toHashSet()
      val existingVpnKeys =
        userRef.collection("vpnAccounts").get().await().toObjects(VpnAccount::class.java)
          .map { "${it.profileType}|${it.vpnUsername.lowercase()}|${it.expirationMillis}" }
          .toHashSet()
      val existingResellerKeys =
        userRef.collection("resellers").get().await().toObjects(Reseller::class.java)
          .map { "${it.profileType}|${it.name.lowercase()}" }
          .toHashSet()
      val existingPlanKeys =
        userRef.collection("servicePlans").get().await().toObjects(ServicePlan::class.java)
          .map { "${it.targetType}|${it.name.lowercase()}" }
          .toHashSet()
      val existingRecurringKeys =
        userRef.collection("recurringExpenses").get().await().toObjects(RecurringExpense::class.java)
          .map { it.title.trim().lowercase() }
          .toHashSet()

      val ops = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()

      backup.transactions.forEach { tx ->
        val key = "${tx.profileType}|${tx.type}|${tx.title}|${tx.amount}|${tx.monthKey}|${tx.dateMillis}"
        if (existingTxKeys.add(key)) {
          val ref = userRef.collection("transactions").document()
          ops.add(
            ref to
              mapOf(
                "userId" to uid,
                "profileType" to tx.profileType,
                "type" to tx.type,
                "title" to tx.title.trim().take(100),
                "category" to tx.category.trim().take(50),
                "amount" to tx.amount.coerceIn(0.01, 1_000_000_000.0),
                "monthKey" to tx.monthKey,
                "dateMillis" to tx.dateMillis.coerceAtLeast(0L),
                "linkedClientId" to tx.linkedClientId.take(128),
                "notes" to tx.notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
          )
        }
      }

      backup.vpnAccounts.forEach { vpn ->
        val key = "${vpn.profileType}|${vpn.vpnUsername.lowercase()}|${vpn.expirationMillis}"
        if (existingVpnKeys.add(key)) {
          val ref = userRef.collection("vpnAccounts").document()
          ops.add(
            ref to
              mapOf(
                "userId" to uid,
                "profileType" to vpn.profileType,
                "clientSegment" to VpnAccount.normalizeSegment(vpn.clientSegment),
                "archived" to vpn.archived,
                "clientName" to vpn.clientName.trim().take(80),
                "clientPhone" to vpn.clientPhone.trim().take(30),
                "vpnUsername" to vpn.vpnUsername.trim().take(60),
                "planName" to vpn.planName.trim().take(60),
                "amountToCharge" to vpn.amountToCharge.coerceIn(0.0, 1_000_000_000.0),
                "expirationMillis" to vpn.expirationMillis.coerceAtLeast(0L),
                "isPaid" to vpn.isPaid,
                "notifyOneDayBefore" to vpn.notifyOneDayBefore,
                "paymentPromiseMillis" to vpn.paymentPromiseMillis.coerceAtLeast(0L),
                "paymentPromiseNote" to vpn.paymentPromiseNote.trim().take(160),
                "statusTag" to vpn.statusTag.trim().take(40),
                "referredBy" to vpn.referredBy.trim().take(80),
                "notes" to vpn.notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
          )
        }
      }

      backup.resellers.forEach { reseller ->
        val key = "${reseller.profileType}|${reseller.name.lowercase()}"
        if (existingResellerKeys.add(key)) {
          val ref = userRef.collection("resellers").document()
          val credits = reseller.creditsCount.coerceIn(0L, 1_000_000L)
          val price = reseller.pricePerCredit.coerceIn(0.0, 1_000_000_000.0)
          ops.add(
            ref to
              mapOf(
                "userId" to uid,
                "profileType" to reseller.profileType,
                "name" to reseller.name.trim().take(80),
                "phone" to reseller.phone.trim().take(30),
                "creditsCount" to credits,
                "pricePerCredit" to price,
                "totalAmount" to (credits * price).coerceIn(0.0, 1_000_000_000_000.0),
                "expirationMillis" to reseller.expirationMillis.coerceAtLeast(0L),
                "notes" to reseller.notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
          )
        }
      }

      backup.servicePlans.forEach { plan ->
        val safeTarget =
          if (plan.targetType == ServicePlan.TARGET_RESELLER) {
            ServicePlan.TARGET_RESELLER
          } else {
            ServicePlan.TARGET_CLIENT
          }
        val cleanName = plan.name.trim().take(60)
        val key = "$safeTarget|${cleanName.lowercase()}"
        if (cleanName.isNotBlank() && existingPlanKeys.add(key)) {
          val ref = userRef.collection("servicePlans").document()
          ops.add(
            ref to
              mapOf(
                "userId" to uid,
                "name" to cleanName,
                "price" to plan.price.coerceIn(0.0, 1_000_000_000.0),
                "durationDays" to plan.durationDays.coerceIn(1L, 365L),
                "targetType" to safeTarget,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
          )
        }
      }

      backup.recurringExpenses.forEach { exp ->
        val cleanTitle = exp.title.trim().take(100)
        val key = cleanTitle.lowercase()
        if (cleanTitle.isNotBlank() && exp.amount > 0.0 && existingRecurringKeys.add(key)) {
          val ref = userRef.collection("recurringExpenses").document()
          ops.add(
            ref to
              mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "category" to exp.category.trim().ifBlank { "Gastos fijos" }.take(50),
                "amount" to exp.amount.coerceIn(0.01, 1_000_000_000.0),
                "dueDay" to exp.dueDay.coerceIn(1L, 31L),
                "active" to exp.active,
                "lastAppliedMonthKey" to exp.lastAppliedMonthKey.trim(),
                "notes" to exp.notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
          )
        }
      }

      ops.chunked(400).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { (ref, payload) -> batch.set(ref, payload) }
        batch.commit().await()
      }

      Result.success(ops.size)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userRef.path, auth)
      Result.failure(e)
    }
  }

  private fun logStreamErrorIfActive(
    error: Throwable,
    operationType: OperationType,
    path: String,
    expectedUid: String,
  ) {
    val firestoreError =
      generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    if (firestoreError == null && error is CancellationException) return
    val toLog = firestoreError ?: (error as? Exception) ?: return
    if (auth.currentUser?.uid == expectedUid) {
      handleFirestoreError(toLog, operationType, path, auth)
    }
  }
}
