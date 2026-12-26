package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.signOutUser
import com.example.data.FeeBill
import com.example.data.PaymentReceipt
import com.example.data.PortalRole
import com.example.data.Student
import com.example.data.UiState
import com.example.data.computeInitials
import com.example.ui.components.AddEditStudentDialog
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GenerateBillDialog
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PortalRoleSelector
import com.example.ui.components.ReceiptDetailDialog
import com.example.ui.components.RecordPaymentDialog
import com.example.ui.components.SessionPillBadge
import com.example.ui.components.StXavierCrest
import com.example.ui.screens.FeesScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.OnRailMuted
import com.example.ui.theme.OnRailText
import com.example.ui.theme.RailAccentGold
import com.example.ui.theme.RailNavy
import com.example.ui.theme.RailNavyContainer
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@Composable
fun MainAppScaffold(
    user: FirebaseUser,
    viewModel: SchoolViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val destination by viewModel.activeDestination.collectAsStateWithLifecycle()
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val billsState by viewModel.billsState.collectAsStateWithLifecycle()
    val paymentsState by viewModel.paymentsState.collectAsStateWithLifecycle()
    val filteredStudents by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val filteredBills by viewModel.filteredBills.collectAsStateWithLifecycle()
    val availableGrades by viewModel.availableGrades.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedGrade by viewModel.selectedGradeFilter.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatusFilter.collectAsStateWithLifecycle()
    val selectedBillMonth by viewModel.selectedBillMonthFilter.collectAsStateWithLifecycle()
    val selectedBillStatus by viewModel.selectedBillStatusFilter.collectAsStateWithLifecycle()
    val selectedStudentId by viewModel.selectedStudentId.collectAsStateWithLifecycle()
    val compactDetailOpen by viewModel.compactDetailOpen.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val currentMonth by viewModel.currentMonth.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val allStudents = (studentsState as? UiState.Success)?.data.orEmpty()
    val allBills = (billsState as? UiState.Success)?.data.orEmpty()
    val allPayments = (paymentsState as? UiState.Success)?.data.orEmpty()
    val selectedStudent = remember(selectedStudentId, allStudents) {
        allStudents.firstOrNull { it.id == selectedStudentId } ?: allStudents.firstOrNull()
    }

    // Modal Dialog State
    var showAddEditStudent by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var deletingStudent by remember { mutableStateOf<Student?>(null) }
    var billDialogStudent by remember { mutableStateOf<Student?>(null) }
    var showGenerateBillDialog by remember { mutableStateOf(false) }
    var paymentDialogStudent by remember { mutableStateOf<Student?>(null) }
    var paymentDialogBill by remember { mutableStateOf<FeeBill?>(null) }
    var showRecordPaymentDialog by remember { mutableStateOf(false) }
    var activeReceipt by remember { mutableStateOf<PaymentReceipt?>(null) }
    var deletingBill by remember { mutableStateOf<FeeBill?>(null) }
    var deletingPayment by remember { mutableStateOf<PaymentReceipt?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val staffDisplayName = user.displayName?.takeIf(String::isNotBlank)
        ?: stringResource(R.string.default_staff_name)
    val staffInitials = remember(staffDisplayName) { computeInitials(staffDisplayName) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = if (isExpanded) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    ) {
                        PortalDestination.entries.forEach { dest ->
                            val selected = dest == destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.setDestination(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.fullLabel,
                                    )
                                },
                                label = { Text(dest.shortLabel, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    ExpandedNavRail(
                        activeDestination = destination,
                        activeRole = activeRole,
                        currentMonth = currentMonth,
                        staffName = staffDisplayName,
                        staffInitials = staffInitials,
                        onSelectDestination = viewModel::setDestination,
                        onSelectRole = viewModel::switchRole,
                        onSignOut = { scope.launch { signOutUser(context) } },
                    )
                    PortalContentArea(
                        destination = destination,
                        studentsState = studentsState,
                        allStudents = allStudents,
                        allBills = allBills,
                        allPayments = allPayments,
                        filteredStudents = filteredStudents,
                        filteredBills = filteredBills,
                        availableGrades = availableGrades,
                        searchQuery = searchQuery,
                        selectedGrade = selectedGrade,
                        selectedStatus = selectedStatus,
                        selectedBillMonth = selectedBillMonth,
                        selectedBillStatus = selectedBillStatus,
                        selectedStudent = selectedStudent,
                        compactDetailOpen = compactDetailOpen,
                        activeRole = activeRole,
                        currentMonth = currentMonth,
                        metrics = metrics,
                        viewModel = viewModel,
                        onAddStudent = {
                            editingStudent = null
                            showAddEditStudent = true
                        },
                        onEditStudent = { st ->
                            editingStudent = st
                            showAddEditStudent = true
                        },
                        onDeleteStudent = { st -> deletingStudent = st },
                        onGenerateBill = { st ->
                            billDialogStudent = st
                            showGenerateBillDialog = true
                        },
                        onRecordPayment = { st, bill ->
                            paymentDialogStudent = st
                            paymentDialogBill = bill
                            showRecordPaymentDialog = true
                        },
                        onReceiptClick = { activeReceipt = it },
                        onDeleteBill = { deletingBill = it },
                        onDeletePayment = { deletingPayment = it },
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                ) {
                    CompactNavyHeader(
                        activeRole = activeRole,
                        currentMonth = currentMonth,
                        staffInitials = staffInitials,
                        onRoleSelected = viewModel::switchRole,
                        onSignOut = { scope.launch { signOutUser(context) } },
                    )
                    PortalContentArea(
                        destination = destination,
                        studentsState = studentsState,
                        allStudents = allStudents,
                        allBills = allBills,
                        allPayments = allPayments,
                        filteredStudents = filteredStudents,
                        filteredBills = filteredBills,
                        availableGrades = availableGrades,
                        searchQuery = searchQuery,
                        selectedGrade = selectedGrade,
                        selectedStatus = selectedStatus,
                        selectedBillMonth = selectedBillMonth,
                        selectedBillStatus = selectedBillStatus,
                        selectedStudent = selectedStudent,
                        compactDetailOpen = compactDetailOpen,
                        activeRole = activeRole,
                        currentMonth = currentMonth,
                        metrics = metrics,
                        viewModel = viewModel,
                        onAddStudent = {
                            editingStudent = null
                            showAddEditStudent = true
                        },
                        onEditStudent = { st ->
                            editingStudent = st
                            showAddEditStudent = true
                        },
                        onDeleteStudent = { st -> deletingStudent = st },
                        onGenerateBill = { st ->
                            billDialogStudent = st
                            showGenerateBillDialog = true
                        },
                        onRecordPayment = { st, bill ->
                            paymentDialogStudent = st
                            paymentDialogBill = bill
                            showRecordPaymentDialog = true
                        },
                        onReceiptClick = { activeReceipt = it },
                        onDeleteBill = { deletingBill = it },
                        onDeletePayment = { deletingPayment = it },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    // Dialogs
    if (showAddEditStudent) {
        AddEditStudentDialog(
            initialStudent = editingStudent,
            isBusy = isBusy,
            onDismiss = { showAddEditStudent = false },
            onSave = { student ->
                if (editingStudent == null) {
                    viewModel.addStudent(student) { showAddEditStudent = false }
                } else {
                    viewModel.updateStudent(student) { showAddEditStudent = false }
                }
            },
        )
    }

    deletingStudent?.let { st ->
        DeleteConfirmDialog(
            title = "Remove Student?",
            message = "Remove ${st.fullName} (${st.rollId}) from the active student directory?",
            onDismiss = { deletingStudent = null },
            onConfirm = {
                viewModel.deleteStudent(st) { deletingStudent = null }
            },
        )
    }

    if (showGenerateBillDialog) {
        GenerateBillDialog(
            students = allStudents,
            preselectedStudent = billDialogStudent,
            defaultMonth = if (selectedBillMonth == "All") currentMonth else selectedBillMonth,
            isBusy = isBusy,
            onDismiss = { showGenerateBillDialog = false },
            onGenerate = { st, month, due, tuition, lab, bus ->
                viewModel.generateBillForStudent(st, month, due, tuition, lab, bus) {
                    showGenerateBillDialog = false
                }
            },
        )
    }

    if (showRecordPaymentDialog) {
        RecordPaymentDialog(
            students = allStudents,
            bills = allBills,
            preselectedStudent = paymentDialogStudent,
            preselectedBill = paymentDialogBill,
            defaultMonth = currentMonth,
            isBusy = isBusy,
            onDismiss = { showRecordPaymentDialog = false },
            onSubmit = { st, bill, month, amount, method, dateLabel, note ->
                viewModel.recordPayment(st, bill, month, amount, method, dateLabel, note) {
                    showRecordPaymentDialog = false
                }
            },
        )
    }

    activeReceipt?.let { rcp ->
        ReceiptDetailDialog(
            receipt = rcp,
            onDismiss = { activeReceipt = null },
        )
    }

    deletingBill?.let { bill ->
        DeleteConfirmDialog(
            title = "Delete Fee Bill?",
            message = "Delete invoice ${bill.billNumber} for ${bill.studentName}?",
            onDismiss = { deletingBill = null },
            onConfirm = {
                viewModel.deleteBill(bill)
                deletingBill = null
            },
        )
    }

    deletingPayment?.let { payment ->
        DeleteConfirmDialog(
            title = "Delete Receipt?",
            message = "Delete receipt ${payment.receiptNumber} for ${payment.studentName}?",
            onDismiss = { deletingPayment = null },
            onConfirm = {
                viewModel.deletePayment(payment)
                deletingPayment = null
            },
        )
    }
}

@Composable
private fun PortalContentArea(
    destination: PortalDestination,
    studentsState: UiState<List<Student>>,
    allStudents: List<Student>,
    allBills: List<FeeBill>,
    allPayments: List<PaymentReceipt>,
    filteredStudents: List<Student>,
    filteredBills: List<FeeBill>,
    availableGrades: List<String>,
    searchQuery: String,
    selectedGrade: String,
    selectedStatus: String,
    selectedBillMonth: String,
    selectedBillStatus: String,
    selectedStudent: Student?,
    compactDetailOpen: Boolean,
    activeRole: PortalRole,
    currentMonth: String,
    metrics: PortalMetrics,
    viewModel: SchoolViewModel,
    onAddStudent: () -> Unit,
    onEditStudent: (Student) -> Unit,
    onDeleteStudent: (Student) -> Unit,
    onGenerateBill: (Student?) -> Unit,
    onRecordPayment: (Student?, FeeBill?) -> Unit,
    onReceiptClick: (PaymentReceipt) -> Unit,
    onDeleteBill: (FeeBill) -> Unit,
    onDeletePayment: (PaymentReceipt) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (studentsState) {
        is UiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = RailNavy)
                    Text(
                        text = "Loading St. Xavier Smart records…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        is UiState.Error -> {
            Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    title = "Unable to Load Records",
                    subtitle = studentsState.message,
                    actionLabel = "Retry",
                    onActionClick = { viewModel.ensureStarterRosterSeeded() },
                )
            }
        }
        is UiState.Success -> {
            when (destination) {
                PortalDestination.OVERVIEW -> OverviewScreen(
                    metrics = metrics,
                    activeRole = activeRole,
                    currentMonth = currentMonth,
                    students = allStudents,
                    recentPayments = allPayments,
                    onAddStudentClick = onAddStudent,
                    onGenerateBillsClick = {
                        viewModel.generateAllMissingBills(currentMonth, "25 $currentMonth 2081")
                    },
                    onRecordPaymentClick = { onRecordPayment(selectedStudent, null) },
                    onNavigate = viewModel::setDestination,
                    onReceiptClick = onReceiptClick,
                    onStudentClick = { st ->
                        viewModel.selectStudent(st.id, openCompactDetail = true)
                        viewModel.setDestination(PortalDestination.STUDENTS)
                    },
                    onRestoreSampleRoster = viewModel::restoreSampleRoster,
                    modifier = modifier,
                )
                PortalDestination.STUDENTS -> StudentsScreen(
                    allStudentsCount = allStudents.size,
                    students = filteredStudents,
                    searchQuery = searchQuery,
                    selectedGrade = selectedGrade,
                    selectedStatus = selectedStatus,
                    availableGrades = availableGrades,
                    selectedStudent = selectedStudent,
                    compactDetailOpen = compactDetailOpen,
                    currentMonth = currentMonth,
                    onSearchChange = viewModel::setSearchQuery,
                    onGradeChange = viewModel::setGradeFilter,
                    onStatusChange = viewModel::setStatusFilter,
                    onSelectStudent = { st, openCompact ->
                        viewModel.selectStudent(st.id, openCompactDetail = openCompact)
                    },
                    onCloseCompactDetail = viewModel::closeCompactDetail,
                    onAddStudentClick = onAddStudent,
                    onEditStudentClick = onEditStudent,
                    onDeleteStudentClick = onDeleteStudent,
                    onGenerateBillClick = { onGenerateBill(it) },
                    onRecordPaymentClick = { onRecordPayment(it, null) },
                    onRestoreSampleRoster = viewModel::restoreSampleRoster,
                    modifier = modifier,
                )
                PortalDestination.FEES -> FeesScreen(
                    bills = filteredBills,
                    selectedMonth = selectedBillMonth,
                    selectedStatus = selectedBillStatus,
                    onMonthChange = viewModel::setBillMonthFilter,
                    onStatusChange = viewModel::setBillStatusFilter,
                    onGenerateSingleBillClick = { onGenerateBill(selectedStudent) },
                    onGenerateAllMissingClick = { month ->
                        viewModel.generateAllMissingBills(month, "25 $month 2081")
                    },
                    onRecordPaymentForBill = { bill ->
                        val student = allStudents.firstOrNull { it.id == bill.studentId }
                        onRecordPayment(student, bill)
                    },
                    onDeleteBill = onDeleteBill,
                    modifier = modifier,
                )
                PortalDestination.PAYMENTS -> PaymentsScreen(
                    payments = allPayments,
                    onRecordPaymentClick = { onRecordPayment(selectedStudent, null) },
                    onReceiptClick = onReceiptClick,
                    onDeletePayment = onDeletePayment,
                    modifier = modifier,
                )
            }
        }
    }
}

@Composable
private fun CompactNavyHeader(
    activeRole: PortalRole,
    currentMonth: String,
    staffInitials: String,
    onRoleSelected: (PortalRole) -> Unit,
    onSignOut: () -> Unit,
) {
    Surface(
        color = RailNavy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StXavierCrest(size = 40.dp, lightBackground = false)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = OnRailText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.school_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = RailAccentGold,
                        maxLines = 1,
                    )
                }
                SessionPillBadge(month = currentMonth, darkSurface = true)
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.sign_out),
                        tint = OnRailText,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PortalRoleSelector(
                    activeRole = activeRole,
                    onRoleSelected = onRoleSelected,
                    onDarkRail = true,
                    modifier = Modifier.weight(1f),
                )
                InitialsAvatar(
                    initials = staffInitials,
                    size = 40.dp,
                    containerColor = RailAccentGold,
                    contentColor = Color(0xFF261A00),
                )
            }
        }
    }
}

@Composable
private fun ExpandedNavRail(
    activeDestination: PortalDestination,
    activeRole: PortalRole,
    currentMonth: String,
    staffName: String,
    staffInitials: String,
    onSelectDestination: (PortalDestination) -> Unit,
    onSelectRole: (PortalRole) -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(256.dp)
            .fillMaxHeight()
            .background(RailNavy)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StXavierCrest(size = 44.dp, lightBackground = false)
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = OnRailText,
                )
                Text(
                    text = stringResource(R.string.school_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = RailAccentGold,
                )
            }
        }

        SessionPillBadge(month = currentMonth, darkSurface = true)

        PortalRoleSelector(
            activeRole = activeRole,
            onRoleSelected = onSelectRole,
            onDarkRail = true,
        )

        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PortalDestination.entries.forEach { dest ->
                val selected = dest == activeDestination
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rail_nav_${dest.route}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectDestination(dest) },
                    color = if (selected) RailNavyContainer else Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = destinationIcon(dest, selected),
                            contentDescription = null,
                            tint = if (selected) RailAccentGold else OnRailMuted,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = dest.fullLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) OnRailText else OnRailMuted,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InitialsAvatar(
                initials = staffInitials,
                size = 38.dp,
                containerColor = RailAccentGold,
                contentColor = Color(0xFF261A00),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = staffName,
                    style = MaterialTheme.typography.labelLarge,
                    color = OnRailText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activeRole.staffTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnRailMuted,
                    maxLines = 1,
                )
            }
            IconButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("sign_out_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = stringResource(R.string.sign_out),
                    tint = OnRailMuted,
                )
            }
        }
    }
}

private fun destinationIcon(destination: PortalDestination, selected: Boolean): ImageVector = when (destination) {
    PortalDestination.OVERVIEW -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
    PortalDestination.STUDENTS -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
    PortalDestination.FEES -> if (selected) Icons.Filled.RequestQuote else Icons.Outlined.RequestQuote
    PortalDestination.PAYMENTS -> if (selected) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong
}
