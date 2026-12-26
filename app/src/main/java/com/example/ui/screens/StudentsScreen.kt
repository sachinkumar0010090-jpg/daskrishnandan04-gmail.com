package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FEE_STATUSES
import com.example.data.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.NprAmountText
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RailNavy
import com.example.ui.theme.StXavierThemeExtras
import com.example.ui.theme.TabularNumberStyle
import java.util.Locale

@Composable
fun StudentsScreen(
    allStudentsCount: Int,
    students: List<Student>,
    searchQuery: String,
    selectedGrade: String,
    selectedStatus: String,
    availableGrades: List<String>,
    selectedStudent: Student?,
    compactDetailOpen: Boolean,
    currentMonth: String,
    onSearchChange: (String) -> Unit,
    onGradeChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSelectStudent: (Student, Boolean) -> Unit,
    onCloseCompactDetail: () -> Unit,
    onAddStudentClick: () -> Unit,
    onEditStudentClick: (Student) -> Unit,
    onDeleteStudentClick: (Student) -> Unit,
    onGenerateBillClick: (Student) -> Unit,
    onRecordPaymentClick: (Student) -> Unit,
    onRestoreSampleRoster: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpandedMasterDetail = maxWidth >= 800.dp

        if (isExpandedMasterDetail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 7/12 Roster Column
                StudentRosterPane(
                    allStudentsCount = allStudentsCount,
                    students = students,
                    searchQuery = searchQuery,
                    selectedGrade = selectedGrade,
                    selectedStatus = selectedStatus,
                    availableGrades = availableGrades,
                    selectedStudentId = selectedStudent?.id,
                    onSearchChange = onSearchChange,
                    onGradeChange = onGradeChange,
                    onStatusChange = onStatusChange,
                    onSelectStudent = { st -> onSelectStudent(st, false) },
                    onAddStudentClick = onAddStudentClick,
                    onRestoreSampleRoster = onRestoreSampleRoster,
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                )

                // 5/12 Profile Detail Card
                Box(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (selectedStudent != null) {
                        StudentProfileCard(
                            student = selectedStudent,
                            currentMonth = currentMonth,
                            showBackButton = false,
                            onBack = {},
                            onEdit = { onEditStudentClick(selectedStudent) },
                            onDelete = { onDeleteStudentClick(selectedStudent) },
                            onGenerateBill = { onGenerateBillClick(selectedStudent) },
                            onRecordPayment = { onRecordPaymentClick(selectedStudent) },
                        )
                    } else {
                        EmptyStateCard(
                            title = "Select a Student",
                            subtitle = "Pick a student from the roster to view guardian contacts, attendance, term score, and monthly fee structure.",
                            icon = Icons.Outlined.School,
                        )
                    }
                }
            }
        } else {
            // Compact: list OR full-screen detail with BackHandler
            if (compactDetailOpen && selectedStudent != null) {
                BackHandler { onCloseCompactDetail() }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    StudentProfileCard(
                        student = selectedStudent,
                        currentMonth = currentMonth,
                        showBackButton = true,
                        onBack = onCloseCompactDetail,
                        onEdit = { onEditStudentClick(selectedStudent) },
                        onDelete = { onDeleteStudentClick(selectedStudent) },
                        onGenerateBill = { onGenerateBillClick(selectedStudent) },
                        onRecordPayment = { onRecordPaymentClick(selectedStudent) },
                    )
                }
            } else {
                StudentRosterPane(
                    allStudentsCount = allStudentsCount,
                    students = students,
                    searchQuery = searchQuery,
                    selectedGrade = selectedGrade,
                    selectedStatus = selectedStatus,
                    availableGrades = availableGrades,
                    selectedStudentId = selectedStudent?.id,
                    onSearchChange = onSearchChange,
                    onGradeChange = onGradeChange,
                    onStatusChange = onStatusChange,
                    onSelectStudent = { st -> onSelectStudent(st, true) },
                    onAddStudentClick = onAddStudentClick,
                    onRestoreSampleRoster = onRestoreSampleRoster,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun StudentRosterPane(
    allStudentsCount: Int,
    students: List<Student>,
    searchQuery: String,
    selectedGrade: String,
    selectedStatus: String,
    availableGrades: List<String>,
    selectedStudentId: String?,
    onSearchChange: (String) -> Unit,
    onGradeChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSelectStudent: (Student) -> Unit,
    onAddStudentClick: () -> Unit,
    onRestoreSampleRoster: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Students & Profiles",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${students.size} of $allStudentsCount enrolled • BS 2081",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onAddStudentClick,
                colors = ButtonDefaults.buttonColors(containerColor = RailNavy, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("add_student_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Student")
            }
        }

        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search name, roll ID, guardian, route…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("student_search_input"),
        )

        // Status & Grade Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            (listOf("All") + FEE_STATUSES).forEach { status ->
                FilterChip(
                    selected = selectedStatus == status,
                    onClick = { onStatusChange(status) },
                    label = { Text(if (status == "All") "All Status" else status) },
                    modifier = Modifier.testTag("filter_status_${status.lowercase()}"),
                )
            }
            if (availableGrades.size > 1) {
                Spacer(modifier = Modifier.width(4.dp))
                availableGrades.drop(1).forEach { grade ->
                    FilterChip(
                        selected = selectedGrade == grade,
                        onClick = { onGradeChange(if (selectedGrade == grade) "All" else grade) },
                        label = { Text(grade) },
                        modifier = Modifier.testTag("filter_grade_${grade.lowercase().replace(" ", "_")}"),
                    )
                }
            }
        }

        // Roster List
        if (allStudentsCount == 0) {
            EmptyStateCard(
                title = "Your Directory Is Empty",
                subtitle = "Add your first student or load the 5-student St. Xavier Smart starter roster.",
                icon = Icons.Outlined.School,
                actionLabel = "Load Sample Roster",
                onActionClick = onRestoreSampleRoster,
                actionTestTag = "restore_sample_roster_button",
            )
        } else if (students.isEmpty()) {
            EmptyStateCard(
                title = "No Matching Students",
                subtitle = "Try clearing your search or choosing a different grade/fee filter.",
                icon = Icons.Filled.Search,
                actionLabel = "Clear Filters",
                onActionClick = {
                    onSearchChange("")
                    onGradeChange("All")
                    onStatusChange("All")
                },
                actionTestTag = "clear_filters_button",
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(students, key = { it.id }) { student ->
                    StudentListRow(
                        student = student,
                        selected = student.id == selectedStudentId,
                        onClick = { onSelectStudent(student) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentListRow(
    student: Student,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_card_${student.rollId}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InitialsAvatar(
                initials = student.initials,
                containerColor = if (selected) RailNavy else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = student.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${student.rollId} • ${student.gradeSection}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Guardian: ${student.guardianName} • ${student.busRoute}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatusBadge(status = student.feeStatus)
                NprAmountText(
                    amountNpr = student.totalMonthlyFeeNpr,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
fun StudentProfileCard(
    student: Student,
    currentMonth: String,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onGenerateBill: () -> Unit,
    onRecordPayment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = StXavierThemeExtras.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Navy Header Band
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RailNavy)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showBackButton) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("student_detail_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to roster",
                                    tint = Color.White,
                                )
                            }
                        } else {
                            StatusBadge(status = student.feeStatus)
                        }
                        Row {
                            IconButton(
                                onClick = onEdit,
                                modifier = Modifier.testTag("edit_student_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit student",
                                    tint = Color.White,
                                )
                            }
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.testTag("delete_student_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete student",
                                    tint = Color(0xFFFFB3AE),
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        InitialsAvatar(
                            initials = student.initials,
                            size = 54.dp,
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                            )
                            Text(
                                text = "${student.rollId} • ${student.gradeSection}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDBE1FF),
                            )
                            if (showBackButton) {
                                Spacer(modifier = Modifier.height(6.dp))
                                StatusBadge(status = student.feeStatus)
                            }
                        }
                    }
                }
            }

            // Profile Details Body
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Guardian & Transport Rows
                ProfileMetaRow(
                    icon = Icons.Filled.Person,
                    label = "Guardian",
                    value = student.guardianName,
                )
                ProfileMetaRow(
                    icon = Icons.Filled.Phone,
                    label = "Contact Phone",
                    value = student.guardianPhone.ifBlank { "Not provided" },
                )
                ProfileMetaRow(
                    icon = Icons.Filled.DirectionsBus,
                    label = "Transport Route",
                    value = student.busRoute.ifBlank { "Self / Walk" },
                )

                // Attendance & 1st Term Average Metrics
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Attendance (BS 2081)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${student.attendancePercent}%",
                                style = TabularNumberStyle.copy(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (student.attendancePercent >= 90) extras.success else extras.warning,
                                ),
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "1st Term Average",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${String.format(Locale.US, "%.1f", student.termAverage)}%",
                                style = TabularNumberStyle.copy(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        }
                    }
                }

                // Monthly Fee Structure Table
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Monthly Fee Structure ($currentMonth)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        FeeBreakdownRow("Tuition Fee", student.tuitionFeeNpr)
                        FeeBreakdownRow("Computer & Lab", student.labFeeNpr)
                        FeeBreakdownRow("School Bus", student.busFeeNpr)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Total Monthly",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            NprAmountText(
                                amountNpr = student.totalMonthlyFeeNpr,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Primary Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onGenerateBill,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_generate_bill_button"),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Bill", maxLines = 1)
                    }
                    Button(
                        onClick = onRecordPayment,
                        colors = ButtonDefaults.buttonColors(containerColor = RailNavy, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_record_payment_button"),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Record Pay", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetaRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun FeeBreakdownRow(label: String, amountNpr: Long) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        NprAmountText(
            amountNpr = amountNpr,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
