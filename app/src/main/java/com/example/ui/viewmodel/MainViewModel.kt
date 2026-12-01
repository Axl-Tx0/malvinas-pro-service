package com.example.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.FinancialTransaction
import com.example.data.model.ProfileType
import com.example.data.model.RecurringExpense
import com.example.data.model.Reseller
import com.example.data.model.ServicePlan
import com.example.data.model.TransactionType
import com.example.data.model.UserSettings
import com.example.data.model.VpnAccount
import com.example.data.repository.MalvinasRepository
import kotlin.math.roundToLong
import com.example.util.CloudBackupHelper
import com.example.util.CloudBackupPayload
import com.example.util.Formatters
import com.example.util.PaymentReceiptData
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}

@Immutable
data class MonthlyChartPoint(
  val monthKey: String,
  val shortLabel: String,
  val fullLabel: String,
  val totalIncome: Double,
  val totalExpenses: Double,
  val netBalance: Double,
)

@Immutable
data class MonthlySummary(
  val totalIncome: Double = 0.0,
  val totalExpenses: Double = 0.0,
  val netBalance: Double = 0.0,
  val vpnPaidCount: Int = 0,
  val vpnUnpaidCount: Int = 0,
  val vpnDueSoonCount: Int = 0,
  val vpnDueSoonAmount: Double = 0.0,
  val vpnPromiseCount: Int = 0,
  val vpnPromiseDueTodayCount: Int = 0,
  val vpnPendingAmount: Double = 0.0,
  val vpnReferredCount: Int = 0,
  val vpnArchivedCount: Int = 0,
  val vpnGroupCount: Int = 0,
  val vpnIndividualCount: Int = 0,
  val vpnGroupMonthlyProjection: Double = 0.0,
  val vpnIndividualMonthlyProjection: Double = 0.0,
  val pendingRecurringExpensesCount: Int = 0,
  val pendingRecurringExpensesAmount: Double = 0.0,
  val resellerCount: Int = 0,
  val resellerDueSoonCount: Int = 0,
  val totalResellerCredits: Long = 0L,
  val totalResellerAmount: Double = 0.0,
)

@Immutable
data class DashboardData(
  val activeProfile: ProfileType,
  val selectedMonthKey: String,
  val transactions: List<FinancialTransaction>,
  val allTransactions: List<FinancialTransaction>,
  val profileMonthlyHistory: List<MonthlyChartPoint>,
  val combinedMonthlyHistory: List<MonthlyChartPoint>,
  val vpnAccounts: List<VpnAccount>,
  val allVpnAccounts: List<VpnAccount>,
  val resellers: List<Reseller> = emptyList(),
  val allResellers: List<Reseller> = emptyList(),
  val servicePlans: List<ServicePlan> = emptyList(),
  val recurringExpenses: List<RecurringExpense> = emptyList(),
  val summary: MonthlySummary,
  val settings: UserSettings = UserSettings(),
)

@Immutable
data class CloudSyncUiState(
  val isSyncing: Boolean = false,
  val lastReport: MalvinasRepository.CloudSyncReport? = null,
  val lastError: String? = null,
)

class MainViewModel(
  private val repository: MalvinasRepository,
  private val currentUserId: String,
) : ViewModel() {

  private val _activeProfile = MutableStateFlow(ProfileType.PREMIUM)
  val activeProfile: StateFlow<ProfileType> = _activeProfile.asStateFlow()

  private val _selectedMonthKey = MutableStateFlow(Formatters.currentMonthKey())
  val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarEvents = _snackbarEvents.asSharedFlow()

  private val _cloudSyncState = MutableStateFlow(CloudSyncUiState())
  val cloudSyncState: StateFlow<CloudSyncUiState> = _cloudSyncState.asStateFlow()

  private val transactionsState: StateFlow<UiState<List<FinancialTransaction>>> =
    repository
      .observeTransactions(currentUserId)
      .map<List<FinancialTransaction>, UiState<List<FinancialTransaction>>> { UiState.Success(it) }
      .catch { error -> emit(UiState.Error(unwrapFirestoreMessage(error, "movimientos"))) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val vpnState: StateFlow<UiState<List<VpnAccount>>> =
    repository
      .observeVpnAccounts(currentUserId)
      .map<List<VpnAccount>, UiState<List<VpnAccount>>> { UiState.Success(it) }
      .catch { error -> emit(UiState.Error(unwrapFirestoreMessage(error, "clientes"))) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val resellersState: StateFlow<UiState<List<Reseller>>> =
    repository
      .observeResellers(currentUserId)
      .map<List<Reseller>, UiState<List<Reseller>>> { UiState.Success(it) }
      .catch { error -> emit(UiState.Error(unwrapFirestoreMessage(error, "revendedores"))) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val servicePlansState: StateFlow<UiState<List<ServicePlan>>> =
    repository
      .observeServicePlans(currentUserId)
      .map<List<ServicePlan>, UiState<List<ServicePlan>>> { UiState.Success(it) }
      .catch { error -> emit(UiState.Error(unwrapFirestoreMessage(error, "planes"))) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val recurringExpensesState: StateFlow<UiState<List<RecurringExpense>>> =
    repository
      .observeRecurringExpenses(currentUserId)
      .map<List<RecurringExpense>, UiState<List<RecurringExpense>>> { UiState.Success(it) }
      .catch { error -> emit(UiState.Error(unwrapFirestoreMessage(error, "gastos fijos"))) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val settingsState: StateFlow<UiState<UserSettings>> =
    repository
      .observeUserSettings(currentUserId)
      .map<UserSettings, UiState<UserSettings>> { UiState.Success(it) }
      .catch { error -> emit(UiState.Error(unwrapFirestoreMessage(error, "configuración"))) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val filterState = combine(_activeProfile, _selectedMonthKey, ::Pair)
  private val catalogTripleState = combine(vpnState, resellersState, servicePlansState, ::Triple)
  private val configPairState = combine(recurringExpensesState, settingsState, ::Pair)

  val dashboardState: StateFlow<UiState<DashboardData>> =
    combine(
        filterState,
        transactionsState,
        catalogTripleState,
        configPairState,
      ) { (profile, monthKey), txUi, (vpnUi, resellersUi, plansUi), (recurringUi, userSettingsUi) ->
        val firstError =
          listOfNotNull(
              (txUi as? UiState.Error)?.message,
              (vpnUi as? UiState.Error)?.message,
              (resellersUi as? UiState.Error)?.message,
              (plansUi as? UiState.Error)?.message,
              (recurringUi as? UiState.Error)?.message,
              (userSettingsUi as? UiState.Error)?.message,
            )
            .firstOrNull()

        if (firstError != null) {
          UiState.Error(firstError)
        } else if (
          txUi is UiState.Success &&
            vpnUi is UiState.Success &&
            resellersUi is UiState.Success &&
            plansUi is UiState.Success &&
            recurringUi is UiState.Success &&
            userSettingsUi is UiState.Success
        ) {
          val profileAllTx = txUi.data
          val profileVpns = vpnUi.data
          val profileResellers = resellersUi.data
          val recurringExpenses = recurringUi.data
          val startOfToday = Formatters.startOfLocalDayMillis()

          val profileTx = ArrayList<FinancialTransaction>()
          var income = 0.0
          var expenses = 0.0
          for (tx in profileAllTx) {
            if (tx.monthKey == monthKey) {
              profileTx.add(tx)
              if (tx.type == TransactionType.INCOME.id) {
                income += tx.amount
              } else if (tx.type == TransactionType.EXPENSE.id) {
                expenses += tx.amount
              }
            }
          }

          var vpnPaidCount = 0
          var vpnUnpaidCount = 0
          var vpnDueSoonCount = 0
          var vpnDueSoonAmount = 0.0
          var vpnPromiseCount = 0
          var vpnPromiseDueTodayCount = 0
          var vpnPendingAmount = 0.0
          var vpnReferredCount = 0
          var vpnArchivedCount = 0
          var vpnGroupCount = 0
          var vpnIndividualCount = 0
          var vpnGroupMonthlyProjection = 0.0
          var vpnIndividualMonthlyProjection = 0.0
          for (vpn in profileVpns) {
            if (vpn.archived) {
              vpnArchivedCount++
              continue
            }
            if (vpn.isGroupClient) {
              vpnGroupCount++
              vpnGroupMonthlyProjection += vpn.amountToCharge.coerceAtLeast(0.0)
            } else {
              vpnIndividualCount++
              vpnIndividualMonthlyProjection += vpn.amountToCharge.coerceAtLeast(0.0)
            }
            if (vpn.referredBy.isNotBlank()) vpnReferredCount++
            if (vpn.isPaid) {
              vpnPaidCount++
            } else {
              vpnUnpaidCount++
              vpnPendingAmount += vpn.amountToCharge
              if (Formatters.daysUntilLocalDayFromStart(vpn.expirationMillis, startOfToday) <= 1) {
                vpnDueSoonCount++
                vpnDueSoonAmount += vpn.amountToCharge.coerceAtLeast(0.0)
              }
              if (vpn.paymentPromiseMillis > 0L) {
                vpnPromiseCount++
                if (Formatters.daysUntilLocalDayFromStart(vpn.paymentPromiseMillis, startOfToday) <= 0) {
                  vpnPromiseDueTodayCount++
                }
              }
            }
          }

          var pendingRecurringCount = 0
          var pendingRecurringAmount = 0.0
          for (exp in recurringExpenses) {
            if (exp.active && !exp.isAppliedForMonth(monthKey)) {
              pendingRecurringCount++
              pendingRecurringAmount += exp.amount
            }
          }

          var totalResellerCredits = 0L
          var totalResellerAmount = 0.0
          var resellerDueSoonCount = 0
          for (reseller in profileResellers) {
            totalResellerCredits += reseller.creditsCount.coerceAtLeast(0L)
            totalResellerAmount += reseller.computedTotal
            if (
              reseller.expirationMillis > 0L &&
                Formatters.daysUntilLocalDayFromStart(reseller.expirationMillis, startOfToday) <= 3
            ) {
              resellerDueSoonCount++
            }
          }

          val monthlyHistory =
            buildMonthlyHistory(
              transactions = profileAllTx,
              endMonthKey = monthKey,
              monthsCount = HISTORY_MONTHS_COUNT,
            )

          UiState.Success(
            DashboardData(
              activeProfile = profile,
              selectedMonthKey = monthKey,
              transactions = profileTx,
              allTransactions = txUi.data,
              profileMonthlyHistory = monthlyHistory,
              combinedMonthlyHistory = monthlyHistory,
              vpnAccounts = profileVpns,
              allVpnAccounts = vpnUi.data,
              resellers = profileResellers,
              allResellers = resellersUi.data,
              servicePlans = plansUi.data,
              recurringExpenses = recurringExpenses,
              summary =
                MonthlySummary(
                  totalIncome = income,
                  totalExpenses = expenses,
                  netBalance = income - expenses,
                  vpnPaidCount = vpnPaidCount,
                  vpnUnpaidCount = vpnUnpaidCount,
                  vpnDueSoonCount = vpnDueSoonCount,
                  vpnDueSoonAmount = vpnDueSoonAmount,
                  vpnPromiseCount = vpnPromiseCount,
                  vpnPromiseDueTodayCount = vpnPromiseDueTodayCount,
                  vpnPendingAmount = vpnPendingAmount,
                  vpnReferredCount = vpnReferredCount,
                  vpnArchivedCount = vpnArchivedCount,
                  vpnGroupCount = vpnGroupCount,
                  vpnIndividualCount = vpnIndividualCount,
                  vpnGroupMonthlyProjection = vpnGroupMonthlyProjection,
                  vpnIndividualMonthlyProjection = vpnIndividualMonthlyProjection,
                  pendingRecurringExpensesCount = pendingRecurringCount,
                  pendingRecurringExpensesAmount = pendingRecurringAmount,
                  resellerCount = profileResellers.size,
                  resellerDueSoonCount = resellerDueSoonCount,
                  totalResellerCredits = totalResellerCredits,
                  totalResellerAmount = totalResellerAmount,
                ),
              settings = userSettingsUi.data,
            )
          )
        } else {
          UiState.Loading
        }
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  fun setProfile(profile: ProfileType) {
    _activeProfile.value = ProfileType.PREMIUM
  }

  fun previousMonth() {
    _selectedMonthKey.value = Formatters.shiftMonthKey(_selectedMonthKey.value, -1)
  }

  fun nextMonth() {
    _selectedMonthKey.value = Formatters.shiftMonthKey(_selectedMonthKey.value, 1)
  }

  fun saveTransaction(
    existing: FinancialTransaction?,
    profile: ProfileType,
    type: TransactionType,
    title: String,
    category: String,
    amount: Double,
    dateMillis: Long,
    notes: String,
  ) {
    val monthKey = Formatters.monthKeyFromMillis(dateMillis)
    viewModelScope.launch {
      val result =
        if (existing == null) {
          repository.addTransaction(
            FinancialTransaction(
              userId = currentUserId,
              profileType = profile.id,
              type = type.id,
              title = title,
              category = category,
              amount = amount,
              monthKey = monthKey,
              dateMillis = dateMillis,
              notes = notes,
            )
          )
        } else {
          repository.updateTransaction(
            existing.copy(
              profileType = profile.id,
              type = type.id,
              title = title,
              category = category,
              amount = amount,
              monthKey = monthKey,
              dateMillis = dateMillis,
              notes = notes,
            )
          )
        }
      if (result.isSuccess) {
        _selectedMonthKey.value = monthKey
        _activeProfile.value = ProfileType.PREMIUM
        _snackbarEvents.tryEmit("${type.label} guardado")
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar el movimiento"
        )
      }
    }
  }

  fun deleteTransaction(transactionId: String) {
    viewModelScope.launch {
      val result = repository.deleteTransaction(transactionId)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Movimiento eliminado")
      } else {
        _snackbarEvents.tryEmit("Error al eliminar movimiento")
      }
    }
  }

  fun saveVpnAccount(
    existing: VpnAccount?,
    profile: ProfileType,
    clientName: String,
    clientPhone: String,
    vpnUsername: String,
    planName: String,
    amountToCharge: Double,
    expirationMillis: Long,
    isPaid: Boolean,
    notifyOneDayBefore: Boolean,
    paymentPromiseMillis: Long = 0L,
    paymentPromiseNote: String = "",
    statusTag: String = "",
    referredBy: String = "",
    notes: String,
    clientSegment: String = existing?.clientSegment ?: VpnAccount.SEGMENT_INDIVIDUAL,
    archived: Boolean = existing?.archived ?: false,
  ) {
    val sanitizedPromiseMillis = if (isPaid || archived) 0L else paymentPromiseMillis.coerceAtLeast(0L)
    val sanitizedPromiseNote = if (sanitizedPromiseMillis > 0L) paymentPromiseNote else ""
    val sanitizedTag = statusTag.trim().take(40)
    val sanitizedReferredBy = referredBy.trim().take(80)
    val safeSegment = VpnAccount.normalizeSegment(clientSegment)
    viewModelScope.launch {
      val result =
        if (existing == null) {
          repository.addVpnAccount(
            VpnAccount(
              userId = currentUserId,
              profileType = profile.id,
              clientSegment = safeSegment,
              archived = archived,
              clientName = clientName,
              clientPhone = clientPhone,
              vpnUsername = vpnUsername,
              planName = planName,
              amountToCharge = amountToCharge,
              expirationMillis = expirationMillis,
              isPaid = isPaid,
              notifyOneDayBefore = notifyOneDayBefore,
              paymentPromiseMillis = sanitizedPromiseMillis,
              paymentPromiseNote = sanitizedPromiseNote,
              statusTag = sanitizedTag,
              referredBy = sanitizedReferredBy,
              notes = notes,
            )
          )
        } else {
          repository.updateVpnAccount(
            existing.copy(
              profileType = profile.id,
              clientSegment = safeSegment,
              archived = archived,
              clientName = clientName,
              clientPhone = clientPhone,
              vpnUsername = vpnUsername,
              planName = planName,
              amountToCharge = amountToCharge,
              expirationMillis = expirationMillis,
              isPaid = isPaid,
              notifyOneDayBefore = notifyOneDayBefore,
              paymentPromiseMillis = sanitizedPromiseMillis,
              paymentPromiseNote = sanitizedPromiseNote,
              statusTag = sanitizedTag,
              referredBy = sanitizedReferredBy,
              notes = notes,
            )
          )
        }
      if (result.isSuccess) {
        _activeProfile.value = ProfileType.PREMIUM
        _snackbarEvents.tryEmit(
          if (sanitizedPromiseMillis > 0L) {
            "Cliente guardado · Promesa el ${Formatters.formatDate(sanitizedPromiseMillis)}"
          } else {
            "Cliente guardado"
          }
        )
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar el cliente"
        )
      }
    }
  }

  fun setVpnArchived(vpn: VpnAccount, archived: Boolean) {
    viewModelScope.launch {
      val result = repository.setVpnArchived(vpn.id, archived)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit(
          if (archived) "${vpn.clientName} archivado (baja)" else "${vpn.clientName} reactivado"
        )
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo actualizar el estado del cliente"
        )
      }
    }
  }

  fun batchRenewVpns(vpns: List<VpnAccount>, recordIncome: Boolean? = null) {
    if (vpns.isEmpty()) return
    val activeSettings = (dashboardState.value as? UiState.Success)?.data?.settings ?: UserSettings()
    val days = activeSettings.defaultVpnDays.toInt().coerceIn(1, 365)
    val shouldRecordIncome = recordIncome ?: activeSettings.autoRecordIncomeOnPay
    val now = System.currentTimeMillis()
    val expById =
      vpns.associate { vpn ->
        val base = maxOf(vpn.expirationMillis, now)
        vpn.id to Formatters.addDaysLocalNoon(base, days)
      }
    val monthKey = _selectedMonthKey.value
    viewModelScope.launch {
      val result =
        repository.batchRenewVpnAccounts(
          vpns = vpns,
          newExpirationById = expById,
          monthKey = monthKey,
          recordIncome = shouldRecordIncome,
          nowMillis = now,
        )
      if (result.isSuccess) {
        val count = result.getOrNull() ?: vpns.size
        _snackbarEvents.tryEmit("$count cliente(s) cobrados y renovados +$days días")
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudieron cobrar los clientes en lote"
        )
      }
    }
  }

  fun batchUpdateVpnPrices(
    targets: List<VpnAccount>,
    fixedAmount: Double?,
    percentDelta: Double?,
  ) {
    val updates = computeBulkPriceUpdates(targets, fixedAmount, percentDelta)
    if (updates.isEmpty()) {
      _snackbarEvents.tryEmit("No hay clientes seleccionados para actualizar precio")
      return
    }
    viewModelScope.launch {
      val result = repository.batchUpdateVpnPrices(updates)
      if (result.isSuccess) {
        val count = result.getOrNull() ?: updates.size
        _snackbarEvents.tryEmit("Precios actualizados en $count cliente(s)")
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudieron actualizar los precios"
        )
      }
    }
  }

  fun batchUpdateVpnSegment(
    targets: List<VpnAccount>,
    clientSegment: String,
    applyDefaultFee: Boolean = false,
  ) {
    val validIds = targets.filter { !it.archived && it.id.isNotBlank() }.map { it.id }
    if (validIds.isEmpty()) {
      _snackbarEvents.tryEmit("Seleccioná al menos un cliente activo")
      return
    }
    val safeSegment = VpnAccount.normalizeSegment(clientSegment)
    val defaultFee =
      if (applyDefaultFee) {
        if (safeSegment == VpnAccount.SEGMENT_GROUP) VpnAccount.DEFAULT_GROUP_FEE
        else VpnAccount.DEFAULT_INDIVIDUAL_FEE
      } else {
        null
      }
    viewModelScope.launch {
      val result = repository.batchUpdateVpnSegment(validIds, safeSegment, defaultFee)
      if (result.isSuccess) {
        val count = result.getOrNull() ?: validIds.size
        val label = if (safeSegment == VpnAccount.SEGMENT_GROUP) "Grupo" else "Individual"
        val feeSuffix =
          if (defaultFee != null) " (${Formatters.formatCurrency(defaultFee)})" else ""
        _snackbarEvents.tryEmit("$count cliente(s) pasados a $label$feeSuffix")
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo actualizar el tipo de cliente"
        )
      }
    }
  }

  fun saveRecurringExpense(
    existing: RecurringExpense?,
    title: String,
    category: String,
    amount: Double,
    dueDay: Long,
    active: Boolean,
    notes: String,
  ) {
    viewModelScope.launch {
      val result =
        if (existing == null) {
          repository.addRecurringExpense(
            RecurringExpense(
              userId = currentUserId,
              title = title,
              category = category,
              amount = amount,
              dueDay = dueDay,
              active = active,
              notes = notes,
            )
          )
        } else {
          repository.updateRecurringExpense(
            existing.copy(
              title = title,
              category = category,
              amount = amount,
              dueDay = dueDay,
              active = active,
              notes = notes,
            )
          )
        }
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Gasto fijo guardado")
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar el gasto fijo"
        )
      }
    }
  }

  fun toggleRecurringExpenseActive(expense: RecurringExpense, active: Boolean) {
    viewModelScope.launch {
      val result = repository.updateRecurringExpense(expense.copy(active = active))
      if (result.isFailure) {
        _snackbarEvents.tryEmit("No se pudo actualizar el gasto fijo")
      }
    }
  }

  fun deleteRecurringExpense(expenseId: String) {
    viewModelScope.launch {
      val result = repository.deleteRecurringExpense(expenseId)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Gasto fijo eliminado")
      } else {
        _snackbarEvents.tryEmit("Error al eliminar el gasto fijo")
      }
    }
  }

  fun applyPendingRecurringExpenses(monthKey: String = _selectedMonthKey.value) {
    val currentExpenses =
      (dashboardState.value as? UiState.Success)?.data?.recurringExpenses ?: emptyList()
    val pending = currentExpenses.filter { it.active && !it.isAppliedForMonth(monthKey) }
    if (pending.isEmpty()) {
      _snackbarEvents.tryEmit("Todos los gastos fijos activos ya están registrados en este mes")
      return
    }
    viewModelScope.launch {
      val result = repository.applyRecurringExpensesForMonth(pending, monthKey)
      if (result.isSuccess) {
        val count = result.getOrNull() ?: pending.size
        _snackbarEvents.tryEmit(
          "$count gasto(s) fijo(s) registrados en ${Formatters.formatMonthTitle(monthKey)}"
        )
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudieron registrar los gastos fijos"
        )
      }
    }
  }

  fun toggleVpnPaid(
    vpn: VpnAccount,
    isPaid: Boolean,
    onReceiptReady: ((PaymentReceiptData) -> Unit)? = null,
  ) {
    viewModelScope.launch {
      val updated =
        if (isPaid) {
          vpn.copy(isPaid = true, paymentPromiseMillis = 0L, paymentPromiseNote = "")
        } else {
          vpn.copy(isPaid = false)
        }
      val result = repository.updateVpnAccount(updated)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit(if (isPaid) "Cliente marcado como pagado" else "Cliente marcado como pendiente")
        if (isPaid) {
          onReceiptReady?.invoke(buildVpnReceipt(updated, updated.expirationMillis))
        }
      } else {
        _snackbarEvents.tryEmit("No se pudo actualizar el estado del cliente")
      }
    }
  }

  fun savePaymentPromise(
    vpn: VpnAccount,
    promiseMillis: Long,
    promiseNote: String,
  ) {
    viewModelScope.launch {
      val result = repository.updatePaymentPromise(vpn, promiseMillis, promiseNote)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit(
          if (promiseMillis > 0L) {
            "Promesa de pago agendada para el ${Formatters.formatDate(promiseMillis)}"
          } else {
            "Promesa de pago eliminada"
          }
        )
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar la promesa de pago"
        )
      }
    }
  }

  fun renewVpn(
    vpn: VpnAccount,
    recordIncome: Boolean? = null,
    onReceiptReady: ((PaymentReceiptData) -> Unit)? = null,
  ) {
    val activeSettings = (dashboardState.value as? UiState.Success)?.data?.settings ?: UserSettings()
    val days = activeSettings.defaultVpnDays.toInt().coerceIn(1, 365)
    val shouldRecordIncome = recordIncome ?: activeSettings.autoRecordIncomeOnPay
    val base = maxOf(vpn.expirationMillis, System.currentTimeMillis())
    val nextExp = Formatters.addDaysLocalNoon(base, days)
    val monthKey = _selectedMonthKey.value
    viewModelScope.launch {
      val result = repository.renewVpnAccount(vpn, nextExp, monthKey, shouldRecordIncome)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Cliente renovado +$days días (${Formatters.formatDate(nextExp)})")
        onReceiptReady?.invoke(buildVpnReceipt(vpn, nextExp))
      } else {
        _snackbarEvents.tryEmit("Error al renovar cliente")
      }
    }
  }

  fun grantReferralBonusDays(
    vpn: VpnAccount,
    bonusDays: Int,
    onGranted: ((Long) -> Unit)? = null,
  ) {
    val safeDays = bonusDays.coerceIn(1, 365)
    val base = maxOf(vpn.expirationMillis, System.currentTimeMillis())
    val nextExp = Formatters.addDaysLocalNoon(base, safeDays)
    viewModelScope.launch {
      val result = repository.grantReferralBonusDays(vpn, nextExp)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit(
          "Premio acreditado a ${vpn.clientName}: +$safeDays días gratis (vence ${Formatters.formatDate(nextExp)})"
        )
        onGranted?.invoke(nextExp)
      } else {
        _snackbarEvents.tryEmit("No se pudieron acreditar los días de premio")
      }
    }
  }

  fun saveServicePlan(
    existing: ServicePlan?,
    name: String,
    price: Double,
    durationDays: Long,
    targetType: String,
  ) {
    val safeTarget =
      if (targetType == ServicePlan.TARGET_RESELLER) {
        ServicePlan.TARGET_RESELLER
      } else {
        ServicePlan.TARGET_CLIENT
      }
    viewModelScope.launch {
      val result =
        if (existing == null) {
          repository.addServicePlan(
            ServicePlan(
              userId = currentUserId,
              name = name,
              price = price,
              durationDays = durationDays,
              targetType = safeTarget,
            )
          )
        } else {
          repository.updateServicePlan(
            existing.copy(
              name = name,
              price = price,
              durationDays = durationDays,
              targetType = safeTarget,
            )
          )
        }
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Plan guardado en la nube")
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar el plan"
        )
      }
    }
  }

  fun deleteServicePlan(planId: String) {
    viewModelScope.launch {
      val result = repository.deleteServicePlan(planId)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Plan eliminado")
      } else {
        _snackbarEvents.tryEmit("Error al eliminar el plan")
      }
    }
  }

  fun saveSettings(settings: UserSettings) {
    viewModelScope.launch {
      val result = repository.saveUserSettings(settings.copy(userId = currentUserId))
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Configuración guardada en la nube")
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar la configuración"
        )
      }
    }
  }

  fun syncWithGoogleCloudNow() {
    if (_cloudSyncState.value.isSyncing) return
    _cloudSyncState.value = _cloudSyncState.value.copy(isSyncing = true, lastError = null)
    viewModelScope.launch {
      val result = repository.syncCloudNow(currentUserId)
      if (result.isSuccess) {
        val report = result.getOrNull()
        _cloudSyncState.value =
          CloudSyncUiState(
            isSyncing = false,
            lastReport = report,
            lastError = null,
          )
        val countText = report?.totalRecords ?: 0
        _snackbarEvents.tryEmit("Nube sincronizada con tu cuenta de Google ($countText registros)")
      } else {
        val msg =
          result.exceptionOrNull()?.localizedMessage
            ?: "Sin conexión; los cambios pendientes se subirán al reconectar."
        _cloudSyncState.value =
          _cloudSyncState.value.copy(
            isSyncing = false,
            lastError = msg,
          )
        _snackbarEvents.tryEmit(msg)
      }
    }
  }

  fun buildBackupJson(userEmail: String?): String? {
    val data = (dashboardState.value as? UiState.Success)?.data ?: return null
    val payload =
      CloudBackupPayload(
        exportedAtMillis = System.currentTimeMillis(),
        sourceEmail = userEmail.orEmpty(),
        settings = data.settings,
        transactions = data.allTransactions,
        vpnAccounts = data.allVpnAccounts,
        resellers = data.allResellers,
        servicePlans = data.servicePlans,
        recurringExpenses = data.recurringExpenses,
      )
    return CloudBackupHelper.toJsonString(payload)
  }

  fun notifyMessage(message: String) {
    _snackbarEvents.tryEmit(message)
  }

  fun restoreBackupFromJson(rawJson: String) {
    if (_cloudSyncState.value.isSyncing) return
    val parsed = CloudBackupHelper.fromJsonString(rawJson)
    if (parsed.isFailure) {
      _snackbarEvents.tryEmit(
        parsed.exceptionOrNull()?.localizedMessage ?: "Archivo de respaldo inválido"
      )
      return
    }
    val payload = parsed.getOrNull() ?: return
    _cloudSyncState.value = _cloudSyncState.value.copy(isSyncing = true, lastError = null)
    viewModelScope.launch {
      val result = repository.importCloudBackup(payload)
      if (result.isSuccess) {
        val addedCount = result.getOrNull() ?: 0
        _cloudSyncState.value = _cloudSyncState.value.copy(isSyncing = false)
        _snackbarEvents.tryEmit(
          if (addedCount > 0) {
            "Respaldo restaurado en tu nube de Google (+$addedCount registros y ajustes)"
          } else {
            "Ajustes restaurados; tus registros ya estaban actualizados en la nube"
          }
        )
        syncWithGoogleCloudNow()
      } else {
        val msg = result.exceptionOrNull()?.localizedMessage ?: "No se pudo restaurar el respaldo"
        _cloudSyncState.value = _cloudSyncState.value.copy(isSyncing = false, lastError = msg)
        _snackbarEvents.tryEmit(msg)
      }
    }
  }

  fun deleteVpnAccount(vpnId: String) {
    viewModelScope.launch {
      val result = repository.deleteVpnAccount(vpnId)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Cliente eliminado")
      } else {
        _snackbarEvents.tryEmit("Error al eliminar cliente")
      }
    }
  }

  fun importVpnAccountsCsv(accounts: List<VpnAccount>) {
    if (accounts.isEmpty()) {
      _snackbarEvents.tryEmit("No se encontraron clientes válidos para importar")
      return
    }
    viewModelScope.launch {
      val result = repository.importVpnAccounts(accounts)
      if (result.isSuccess) {
        val summary = result.getOrNull()
        val imported = summary?.importedCount ?: 0
        val skipped = summary?.skippedDuplicatesCount ?: 0
        val msg =
          when {
            imported > 0 && skipped > 0 ->
              "Se importaron $imported cliente(s) ($skipped duplicado(s) omitido(s))"
            imported > 0 ->
              "Se importaron $imported cliente(s) correctamente"
            else ->
              "Todos los clientes del archivo ya estaban cargados ($skipped duplicado(s))"
          }
        _snackbarEvents.tryEmit(msg)
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo importar el listado CSV"
        )
      }
    }
  }

  fun saveReseller(
    existing: Reseller?,
    profile: ProfileType,
    name: String,
    phone: String,
    creditsCount: Long,
    pricePerCredit: Double,
    expirationMillis: Long,
    notes: String,
  ) {
    val credits = creditsCount.coerceIn(0L, 1_000_000L)
    val price = pricePerCredit.coerceIn(0.0, 1_000_000_000.0)
    val total = credits * price
    val safeExpiration = expirationMillis.coerceAtLeast(0L)
    viewModelScope.launch {
      val result =
        if (existing == null) {
          repository.addReseller(
            Reseller(
              userId = currentUserId,
              profileType = profile.id,
              name = name,
              phone = phone,
              creditsCount = credits,
              pricePerCredit = price,
              totalAmount = total,
              expirationMillis = safeExpiration,
              notes = notes,
            )
          )
        } else {
          repository.updateReseller(
            existing.copy(
              profileType = profile.id,
              name = name,
              phone = phone,
              creditsCount = credits,
              pricePerCredit = price,
              totalAmount = total,
              expirationMillis = safeExpiration,
              notes = notes,
            )
          )
        }
      if (result.isSuccess) {
        _activeProfile.value = ProfileType.PREMIUM
        _snackbarEvents.tryEmit(
          "Revendedor guardado · Total: ${Formatters.formatCurrency(total)}"
        )
      } else {
        _snackbarEvents.tryEmit(
          result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar el revendedor"
        )
      }
    }
  }

  fun renewReseller30Days(
    reseller: Reseller,
    recordIncome: Boolean? = null,
    onReceiptReady: ((PaymentReceiptData) -> Unit)? = null,
  ) {
    val activeSettings = (dashboardState.value as? UiState.Success)?.data?.settings ?: UserSettings()
    val shouldRecordIncome = recordIncome ?: activeSettings.autoRecordIncomeOnPay
    val base = maxOf(reseller.expirationMillis, System.currentTimeMillis())
    val nextExp = Formatters.addDaysLocalNoon(base, 30)
    val monthKey = _selectedMonthKey.value
    viewModelScope.launch {
      val result =
        repository.renewResellerCycle(
          reseller = reseller,
          newExpirationMillis = nextExp,
          monthKey = monthKey,
          recordIncome = shouldRecordIncome,
        )
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Revendedor renovado +30 días (${Formatters.formatDate(nextExp)})")
        onReceiptReady?.invoke(buildResellerReceipt(reseller, nextExp))
      } else {
        _snackbarEvents.tryEmit("Error al renovar ciclo del revendedor")
      }
    }
  }

  fun buildVpnReceipt(
    vpn: VpnAccount,
    nextExpirationMillis: Long = vpn.expirationMillis,
  ): PaymentReceiptData {
    val detail =
      when {
        vpn.planName.isNotBlank() && vpn.vpnUsername.isNotBlank() ->
          "${vpn.planName} (@${vpn.vpnUsername})"
        vpn.vpnUsername.isNotBlank() -> "@${vpn.vpnUsername}"
        vpn.planName.isNotBlank() -> vpn.planName
        else -> "Servicio contratado"
      }
    return PaymentReceiptData(
      recipientName = vpn.clientName,
      recipientPhone = vpn.clientPhone,
      serviceDetail = detail,
      amount = vpn.amountToCharge,
      paidAtMillis = System.currentTimeMillis(),
      nextExpirationMillis = nextExpirationMillis,
    )
  }

  fun buildHistoricalVpnReceipt(
    vpn: VpnAccount,
    tx: FinancialTransaction,
  ): PaymentReceiptData {
    val detail =
      when {
        vpn.planName.isNotBlank() && vpn.vpnUsername.isNotBlank() ->
          "${vpn.planName} (@${vpn.vpnUsername})"
        vpn.vpnUsername.isNotBlank() -> "@${vpn.vpnUsername}"
        vpn.planName.isNotBlank() -> vpn.planName
        else -> tx.title.ifBlank { "Servicio contratado" }
      }
    return PaymentReceiptData(
      recipientName = vpn.clientName,
      recipientPhone = vpn.clientPhone,
      serviceDetail = detail,
      amount = tx.amount,
      paidAtMillis = tx.dateMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
      nextExpirationMillis = 0L,
    )
  }

  fun buildResellerReceipt(
    reseller: Reseller,
    nextExpirationMillis: Long = reseller.expirationMillis,
  ): PaymentReceiptData {
    val detail =
      "Revendedor · ${reseller.creditsCount} créditos (${Formatters.formatCurrency(reseller.pricePerCredit)} c/u)"
    return PaymentReceiptData(
      recipientName = reseller.name,
      recipientPhone = reseller.phone,
      serviceDetail = detail,
      amount = reseller.computedTotal,
      paidAtMillis = System.currentTimeMillis(),
      nextExpirationMillis = nextExpirationMillis,
    )
  }

  fun adjustResellerCredits(reseller: Reseller, newCreditsCount: Long) {
    val clamped = newCreditsCount.coerceIn(0L, 1_000_000L)
    val updated =
      reseller.copy(
        creditsCount = clamped,
        totalAmount = clamped * reseller.pricePerCredit.coerceAtLeast(0.0),
      )
    viewModelScope.launch {
      val result = repository.updateReseller(updated)
      if (result.isFailure) {
        _snackbarEvents.tryEmit("No se pudieron actualizar los créditos")
      }
    }
  }

  fun deleteReseller(resellerId: String) {
    viewModelScope.launch {
      val result = repository.deleteReseller(resellerId)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Revendedor eliminado")
      } else {
        _snackbarEvents.tryEmit("Error al eliminar revendedor")
      }
    }
  }

  private fun unwrapFirestoreMessage(error: Throwable, resourceName: String): String {
    val firestoreError =
      generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val rootError = firestoreError ?: error
    Log.w(TAG, "Error observing $resourceName", rootError)
    return rootError.localizedMessage ?: "No se pudieron cargar los $resourceName"
  }

  companion object {
    private const val TAG = "MainViewModel"
    private const val STOP_TIMEOUT_MILLIS = 5000L
    private const val HISTORY_MONTHS_COUNT = 12

    fun buildMonthlyHistory(
      transactions: List<FinancialTransaction>,
      endMonthKey: String,
      monthsCount: Int = HISTORY_MONTHS_COUNT,
    ): List<MonthlyChartPoint> {
      val byMonth = transactions.groupBy { it.monthKey }
      return Formatters.recentMonthKeys(endMonthKey, monthsCount).map { key ->
        val monthTx = byMonth[key].orEmpty()
        val income =
          monthTx.filter { it.type == TransactionType.INCOME.id }.sumOf { it.amount }
        val expenses =
          monthTx.filter { it.type == TransactionType.EXPENSE.id }.sumOf { it.amount }
        MonthlyChartPoint(
          monthKey = key,
          shortLabel = Formatters.formatShortMonthLabel(key),
          fullLabel = Formatters.formatMonthTitle(key),
          totalIncome = income,
          totalExpenses = expenses,
          netBalance = income - expenses,
        )
      }
    }

    fun computeBulkPriceUpdates(
      targets: List<VpnAccount>,
      fixedAmount: Double?,
      percentDelta: Double?,
    ): List<Pair<String, Double>> {
      if (targets.isEmpty()) return emptyList()
      return targets.mapNotNull { vpn ->
        if (vpn.id.isBlank() || vpn.archived) return@mapNotNull null
        val nextAmount =
          when {
            fixedAmount != null && fixedAmount.isFinite() && fixedAmount >= 0.0 ->
              fixedAmount.coerceIn(0.0, 1_000_000_000.0)
            percentDelta != null && percentDelta.isFinite() -> {
              val raw = vpn.amountToCharge * (1.0 + percentDelta / 100.0)
              raw.roundToLong().toDouble().coerceIn(0.0, 1_000_000_000.0)
            }
            else -> return@mapNotNull null
          }
        vpn.id to nextAmount
      }
    }
  }
}
