package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FeeBill
import com.example.data.OperationType
import com.example.data.PaymentReceipt
import com.example.data.PortalRole
import com.example.data.PortalSettings
import com.example.data.SchoolRepository
import com.example.data.Student
import com.example.data.UiState
import com.example.data.logFirestoreError
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PortalDestination(val route: String, val shortLabel: String, val fullLabel: String) {
    OVERVIEW("overview", "Overview", "Overview & Activities"),
    STUDENTS("students", "Students", "Students & Profiles"),
    FEES("fees", "Fees & Bills", "Monthly Fees & Bills"),
    PAYMENTS("payments", "Payments", "Payments & Receipts"),
}

data class PortalMetrics(
    val totalStudents: Int = 0,
    val paidCount: Int = 0,
    val partialCount: Int = 0,
    val overdueCount: Int = 0,
    val totalMonthlyBilledNpr: Long = 0L,
    val totalCollectedNpr: Long = 0L,
    val overdueBalanceNpr: Long = 0L,
    val avgAttendancePercent: Double = 0.0,
    val avgTermScore: Double = 0.0,
)

class SchoolViewModel(
    private val repository: SchoolRepository,
    private val currentUserId: String,
) : ViewModel() {

    private val _activeDestination = MutableStateFlow(PortalDestination.STUDENTS)
    val activeDestination: StateFlow<PortalDestination> = _activeDestination.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGradeFilter = MutableStateFlow("All")
    val selectedGradeFilter: StateFlow<String> = _selectedGradeFilter.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow("All")
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter.asStateFlow()

    private val _selectedBillMonthFilter = MutableStateFlow("Mangsir")
    val selectedBillMonthFilter: StateFlow<String> = _selectedBillMonthFilter.asStateFlow()

    private val _selectedBillStatusFilter = MutableStateFlow("All")
    val selectedBillStatusFilter: StateFlow<String> = _selectedBillStatusFilter.asStateFlow()

    private val _selectedStudentId = MutableStateFlow<String?>(null)
    val selectedStudentId: StateFlow<String?> = _selectedStudentId.asStateFlow()

    private val _compactDetailOpen = MutableStateFlow(false)
    val compactDetailOpen: StateFlow<Boolean> = _compactDetailOpen.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private var seedAttempted = false

    val studentsState: StateFlow<UiState<List<Student>>> = repository.observeStudents(currentUserId)
        .map<List<Student>, UiState<List<Student>>> { UiState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.LIST, "users/$currentUserId/students")
            val isDenied = (e as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            emit(
                UiState.Error(
                    message = if (isDenied) {
                        "Access denied reading student records. Please sign in again."
                    } else {
                        e.localizedMessage ?: "Unable to load students."
                    },
                    permissionDenied = isDenied,
                )
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val billsState: StateFlow<UiState<List<FeeBill>>> = repository.observeBills(currentUserId)
        .map<List<FeeBill>, UiState<List<FeeBill>>> { UiState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.LIST, "users/$currentUserId/bills")
            val isDenied = (e as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            emit(
                UiState.Error(
                    message = if (isDenied) {
                        "Access denied reading fee bills."
                    } else {
                        e.localizedMessage ?: "Unable to load fee bills."
                    },
                    permissionDenied = isDenied,
                )
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val paymentsState: StateFlow<UiState<List<PaymentReceipt>>> = repository.observePayments(currentUserId)
        .map<List<PaymentReceipt>, UiState<List<PaymentReceipt>>> { UiState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.LIST, "users/$currentUserId/payments")
            val isDenied = (e as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            emit(
                UiState.Error(
                    message = if (isDenied) {
                        "Access denied reading payment receipts."
                    } else {
                        e.localizedMessage ?: "Unable to load payment receipts."
                    },
                    permissionDenied = isDenied,
                )
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val settingsState: StateFlow<PortalSettings?> = repository.observePortalSettings(currentUserId)
        .catch { e ->
            if (e is CancellationException) throw e
            logFirestoreError(e, OperationType.GET, "users/$currentUserId/settings/portal")
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeRole: StateFlow<PortalRole> = settingsState
        .map { PortalRole.fromWire(it?.activeRole) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PortalRole.ADMIN)

    val currentMonth: StateFlow<String> = settingsState
        .map { it?.currentMonth?.takeIf(String::isNotBlank) ?: "Mangsir" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "Mangsir")

    val availableGrades: StateFlow<List<String>> = studentsState
        .map { state ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            listOf("All") + list.map { it.gradeSection }.filter { it.isNotBlank() }.distinct().sorted()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), listOf("All"))

    val filteredStudents: StateFlow<List<Student>> = combine(
        studentsState,
        searchQuery,
        selectedGradeFilter,
        selectedStatusFilter,
    ) { state, query, grade, status ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        val q = query.trim().lowercase()
        list.filter { student ->
            val matchesQuery = q.isEmpty() ||
                student.fullName.lowercase().contains(q) ||
                student.rollId.lowercase().contains(q) ||
                student.guardianName.lowercase().contains(q) ||
                student.busRoute.lowercase().contains(q)
            val matchesGrade = grade == "All" || student.gradeSection == grade
            val matchesStatus = status == "All" || student.feeStatus.equals(status, ignoreCase = true)
            matchesQuery && matchesGrade && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val filteredBills: StateFlow<List<FeeBill>> = combine(
        billsState,
        selectedBillMonthFilter,
        selectedBillStatusFilter,
    ) { state, month, status ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.filter { bill ->
            val matchesMonth = month == "All" || bill.billingMonth.equals(month, ignoreCase = true)
            val matchesStatus = status == "All" || bill.status.equals(status, ignoreCase = true)
            matchesMonth && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val metrics: StateFlow<PortalMetrics> = combine(
        studentsState,
        billsState,
        paymentsState,
        currentMonth,
    ) { sState, bState, pState, month ->
        val students = (sState as? UiState.Success)?.data.orEmpty()
        val bills = (bState as? UiState.Success)?.data.orEmpty()
        val payments = (pState as? UiState.Success)?.data.orEmpty()

        val monthBills = bills.filter { it.billingMonth.equals(month, ignoreCase = true) }
        val billed = if (monthBills.isNotEmpty()) {
            monthBills.sumOf { it.totalAmountNpr }
        } else {
            students.sumOf { it.totalMonthlyFeeNpr }
        }
        val overdueBal = monthBills.sumOf { it.balanceDueNpr }
        val collected = payments
            .filter { it.billingMonth.equals(month, ignoreCase = true) }
            .sumOf { it.amountNpr }

        PortalMetrics(
            totalStudents = students.size,
            paidCount = students.count { it.feeStatus == "Paid" },
            partialCount = students.count { it.feeStatus == "Partial" },
            overdueCount = students.count { it.feeStatus == "Overdue" },
            totalMonthlyBilledNpr = billed,
            totalCollectedNpr = collected,
            overdueBalanceNpr = overdueBal,
            avgAttendancePercent = if (students.isEmpty()) 0.0 else students.map { it.attendancePercent }.average(),
            avgTermScore = if (students.isEmpty()) 0.0 else students.map { it.termAverage }.average(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PortalMetrics())

    init {
        ensureStarterRosterSeeded()
    }

    fun ensureStarterRosterSeeded() {
        if (seedAttempted) return
        seedAttempted = true
        viewModelScope.launch {
            repository.seedInitialRosterIfNeeded(currentUserId).onSuccess { seeded ->
                if (seeded) {
                    emitMessage("Starter St. Xavier Smart roster loaded for BS 2081 Mangsir.")
                }
            }.onFailure { err ->
                emitMessage("Could not initialize roster: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    fun setDestination(destination: PortalDestination) {
        _activeDestination.value = destination
        if (destination != PortalDestination.STUDENTS) {
            _compactDetailOpen.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setGradeFilter(grade: String) {
        _selectedGradeFilter.value = grade
    }

    fun setStatusFilter(status: String) {
        _selectedStatusFilter.value = status
    }

    fun setBillMonthFilter(month: String) {
        _selectedBillMonthFilter.value = month
    }

    fun setBillStatusFilter(status: String) {
        _selectedBillStatusFilter.value = status
    }

    fun selectStudent(studentId: String, openCompactDetail: Boolean = true) {
        _selectedStudentId.value = studentId
        if (openCompactDetail) {
            _compactDetailOpen.value = true
        }
    }

    fun closeCompactDetail() {
        _compactDetailOpen.value = false
    }

    fun switchRole(role: PortalRole) {
        viewModelScope.launch {
            val month = currentMonth.value
            val seeded = settingsState.value?.sampleSeeded ?: true
            repository.updatePortalSettings(currentUserId, role, month, seeded)
                .onSuccess { emitMessage("Switched portal view to ${role.label}") }
                .onFailure { emitMessage("Could not save portal role.") }
        }
    }

    fun switchActiveMonth(month: String) {
        _selectedBillMonthFilter.value = month
        viewModelScope.launch {
            val role = activeRole.value
            val seeded = settingsState.value?.sampleSeeded ?: true
            repository.updatePortalSettings(currentUserId, role, month, seeded)
        }
    }

    fun addStudent(student: Student, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addStudent(currentUserId, student)
                .onSuccess { newId ->
                    _selectedStudentId.value = newId
                    emitMessage("${student.fullName} enrolled successfully.")
                    onComplete()
                }
                .onFailure { err ->
                    emitMessage("Failed to enroll student: ${err.localizedMessage ?: "error"}")
                }
            _isBusy.value = false
        }
    }

    fun updateStudent(student: Student, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateStudent(currentUserId, student)
                .onSuccess {
                    emitMessage("Updated profile for ${student.fullName}.")
                    onComplete()
                }
                .onFailure { err ->
                    emitMessage("Failed to update student: ${err.localizedMessage ?: "error"}")
                }
            _isBusy.value = false
        }
    }

    fun deleteStudent(student: Student, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteStudent(currentUserId, student.id)
                .onSuccess {
                    if (_selectedStudentId.value == student.id) {
                        _selectedStudentId.value = null
                        _compactDetailOpen.value = false
                    }
                    emitMessage("Removed ${student.fullName} from directory.")
                    onComplete()
                }
                .onFailure { err ->
                    emitMessage("Failed to remove student: ${err.localizedMessage ?: "error"}")
                }
            _isBusy.value = false
        }
    }

    fun generateBillForStudent(
        student: Student,
        billingMonth: String,
        dueDateLabel: String,
        tuitionFeeNpr: Long,
        labFeeNpr: Long,
        busFeeNpr: Long,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createBill(
                uid = currentUserId,
                student = student,
                billingMonth = billingMonth,
                dueDateLabel = dueDateLabel,
                tuitionFeeNpr = tuitionFeeNpr,
                labFeeNpr = labFeeNpr,
                busFeeNpr = busFeeNpr,
            ).onSuccess {
                _selectedBillMonthFilter.value = billingMonth
                emitMessage("Generated $billingMonth bill for ${student.fullName}.")
                onComplete()
            }.onFailure { err ->
                emitMessage("Could not generate bill: ${err.localizedMessage ?: "error"}")
            }
            _isBusy.value = false
        }
    }

    fun generateAllMissingBills(billingMonth: String, dueDateLabel: String) {
        val students = (studentsState.value as? UiState.Success)?.data.orEmpty()
        val bills = (billsState.value as? UiState.Success)?.data.orEmpty()
        if (students.isEmpty()) {
            emitMessage("Add students before generating monthly bills.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.generateMissingBillsForMonth(
                uid = currentUserId,
                students = students,
                existingBills = bills,
                billingMonth = billingMonth,
                dueDateLabel = dueDateLabel,
            ).onSuccess { count ->
                _selectedBillMonthFilter.value = billingMonth
                if (count == 0) {
                    emitMessage("All enrolled students already have a $billingMonth bill.")
                } else {
                    emitMessage("Generated $count $billingMonth fee bills.")
                }
            }.onFailure { err ->
                emitMessage("Bulk billing failed: ${err.localizedMessage ?: "error"}")
            }
            _isBusy.value = false
        }
    }

    fun recordPayment(
        student: Student,
        bill: FeeBill?,
        billingMonth: String,
        amountNpr: Long,
        paymentMethod: String,
        paidDateLabel: String,
        referenceNote: String?,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.recordPayment(
                uid = currentUserId,
                student = student,
                bill = bill,
                billingMonth = billingMonth,
                amountNpr = amountNpr,
                paymentMethod = paymentMethod,
                paidDateLabel = paidDateLabel,
                referenceNote = referenceNote,
            ).onSuccess {
                emitMessage("Recorded NPR $amountNpr payment for ${student.fullName}.")
                onComplete()
            }.onFailure { err ->
                emitMessage("Failed to record payment: ${err.localizedMessage ?: "error"}")
            }
            _isBusy.value = false
        }
    }

    fun markBillOverdue(bill: FeeBill) {
        viewModelScope.launch {
            repository.updateBillStatus(currentUserId, bill.id, "Overdue")
                .onSuccess { emitMessage("Marked ${bill.billNumber} as Overdue.") }
                .onFailure { emitMessage("Could not update bill status.") }
        }
    }

    fun deleteBill(bill: FeeBill) {
        viewModelScope.launch {
            repository.deleteBill(currentUserId, bill.id)
                .onSuccess { emitMessage("Deleted bill ${bill.billNumber}.") }
                .onFailure { emitMessage("Could not delete bill.") }
        }
    }

    fun deletePayment(payment: PaymentReceipt) {
        viewModelScope.launch {
            repository.deletePayment(currentUserId, payment.id)
                .onSuccess { emitMessage("Deleted receipt ${payment.receiptNumber}.") }
                .onFailure { emitMessage("Could not delete receipt.") }
        }
    }

    fun restoreSampleRoster() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.restoreSampleRoster(currentUserId)
                .onSuccess { emitMessage("Sample St. Xavier Smart roster restored.") }
                .onFailure { emitMessage("Could not restore sample roster.") }
            _isBusy.value = false
        }
    }

    private fun emitMessage(message: String) {
        _snackbarMessages.tryEmit(message)
    }
}
