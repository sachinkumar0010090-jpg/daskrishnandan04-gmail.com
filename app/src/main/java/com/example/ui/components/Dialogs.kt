package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BS_MONTHS
import com.example.data.FEE_STATUSES
import com.example.data.FeeBill
import com.example.data.PAYMENT_METHODS
import com.example.data.PaymentReceipt
import com.example.data.Student
import com.example.data.formatNpr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditStudentDialog(
    initialStudent: Student?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit,
) {
    val isEdit = initialStudent != null
    var rollId by remember { mutableStateOf(initialStudent?.rollId ?: "SX-2081-") }
    var fullName by remember { mutableStateOf(initialStudent?.fullName ?: "") }
    var gradeSection by remember { mutableStateOf(initialStudent?.gradeSection ?: "Grade 8-A") }
    var guardianName by remember { mutableStateOf(initialStudent?.guardianName ?: "") }
    var guardianPhone by remember { mutableStateOf(initialStudent?.guardianPhone ?: "") }
    var busRoute by remember { mutableStateOf(initialStudent?.busRoute ?: "Self / Walk") }
    var attendanceText by remember { mutableStateOf((initialStudent?.attendancePercent ?: 95L).toString()) }
    var termAvgText by remember { mutableStateOf((initialStudent?.termAverage ?: 80.0).toString()) }
    var tuitionText by remember { mutableStateOf((initialStudent?.tuitionFeeNpr ?: 2400L).toString()) }
    var labText by remember { mutableStateOf((initialStudent?.labFeeNpr ?: 350L).toString()) }
    var busFeeText by remember { mutableStateOf((initialStudent?.busFeeNpr ?: 0L).toString()) }
    var feeStatus by remember { mutableStateOf(initialStudent?.feeStatus ?: "Paid") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Text(
                text = if (isEdit) "Edit Student Profile" else "Enroll New Student",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; validationError = null },
                    label = { Text("Student Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("student_name_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rollId,
                        onValueChange = { rollId = it; validationError = null },
                        label = { Text("Roll ID *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("student_roll_input"),
                    )
                    OutlinedTextField(
                        value = gradeSection,
                        onValueChange = { gradeSection = it; validationError = null },
                        label = { Text("Grade / Sec *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("student_grade_input"),
                    )
                }
                OutlinedTextField(
                    value = guardianName,
                    onValueChange = { guardianName = it; validationError = null },
                    label = { Text("Guardian Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("student_guardian_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = guardianPhone,
                        onValueChange = { guardianPhone = it },
                        label = { Text("Phone") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = busRoute,
                        onValueChange = { busRoute = it },
                        label = { Text("Bus Route") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = attendanceText,
                        onValueChange = { attendanceText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Attend %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = termAvgText,
                        onValueChange = { termAvgText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        label = { Text("Term Avg %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = "Monthly Fee Structure (NPR)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tuitionText,
                        onValueChange = { tuitionText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Tuition") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = labText,
                        onValueChange = { labText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Lab") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = busFeeText,
                        onValueChange = { busFeeText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Bus") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = "Current Fee Status",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FEE_STATUSES.forEach { status ->
                        FilterChip(
                            selected = feeStatus == status,
                            onClick = { feeStatus = status },
                            label = { Text(status) },
                            modifier = Modifier.testTag("status_chip_${status.lowercase()}"),
                        )
                    }
                }
                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                modifier = Modifier.testTag("save_student_button"),
                onClick = {
                    val trimmedName = fullName.trim()
                    val trimmedRoll = rollId.trim()
                    val trimmedGrade = gradeSection.trim()
                    val trimmedGuardian = guardianName.trim()
                    if (trimmedName.isEmpty() || trimmedRoll.isEmpty() || trimmedGrade.isEmpty() || trimmedGuardian.isEmpty()) {
                        validationError = "Please fill name, roll ID, grade, and guardian name."
                        return@Button
                    }
                    val student = Student(
                        id = initialStudent?.id.orEmpty(),
                        rollId = trimmedRoll,
                        fullName = trimmedName,
                        gradeSection = trimmedGrade,
                        guardianName = trimmedGuardian,
                        guardianPhone = guardianPhone.trim(),
                        busRoute = busRoute.trim().ifBlank { "Self / Walk" },
                        attendancePercent = (attendanceText.toLongOrNull() ?: 90L).coerceIn(0L, 100L),
                        termAverage = (termAvgText.toDoubleOrNull() ?: 75.0).coerceIn(0.0, 100.0),
                        tuitionFeeNpr = (tuitionText.toLongOrNull() ?: 0L).coerceIn(0L, 1_000_000L),
                        labFeeNpr = (labText.toLongOrNull() ?: 0L).coerceIn(0L, 1_000_000L),
                        busFeeNpr = (busFeeText.toLongOrNull() ?: 0L).coerceIn(0L, 1_000_000L),
                        feeStatus = feeStatus,
                    )
                    onSave(student)
                },
            ) {
                Text(if (isEdit) "Save Changes" else "Enroll Student")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateBillDialog(
    students: List<Student>,
    preselectedStudent: Student?,
    defaultMonth: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onGenerate: (Student, String, String, Long, Long, Long) -> Unit,
) {
    var selectedStudent by remember { mutableStateOf(preselectedStudent ?: students.firstOrNull()) }
    var studentMenuExpanded by remember { mutableStateOf(false) }
    var billingMonth by remember { mutableStateOf(defaultMonth) }
    var monthMenuExpanded by remember { mutableStateOf(false) }
    var dueDateLabel by remember { mutableStateOf("25 $defaultMonth 2081") }
    var tuitionText by remember(selectedStudent) { mutableStateOf((selectedStudent?.tuitionFeeNpr ?: 2400L).toString()) }
    var labText by remember(selectedStudent) { mutableStateOf((selectedStudent?.labFeeNpr ?: 350L).toString()) }
    var busText by remember(selectedStudent) { mutableStateOf((selectedStudent?.busFeeNpr ?: 0L).toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val total = (tuitionText.toLongOrNull() ?: 0L) +
        (labText.toLongOrNull() ?: 0L) +
        (busText.toLongOrNull() ?: 0L)

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Text("Generate Monthly Bill", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ExposedDropdownMenuBox(
                    expanded = studentMenuExpanded,
                    onExpandedChange = { studentMenuExpanded = !studentMenuExpanded },
                ) {
                    OutlinedTextField(
                        value = selectedStudent?.let { "${it.fullName} (${it.gradeSection})" } ?: "Select student",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Student") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studentMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = studentMenuExpanded,
                        onDismissRequest = { studentMenuExpanded = false },
                    ) {
                        students.forEach { st ->
                            DropdownMenuItem(
                                text = { Text("${st.fullName} • ${st.rollId}") },
                                onClick = {
                                    selectedStudent = st
                                    studentMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = monthMenuExpanded,
                    onExpandedChange = { monthMenuExpanded = !monthMenuExpanded },
                ) {
                    OutlinedTextField(
                        value = billingMonth,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("BS Month") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = monthMenuExpanded,
                        onDismissRequest = { monthMenuExpanded = false },
                    ) {
                        BS_MONTHS.forEach { month ->
                            DropdownMenuItem(
                                text = { Text("$month 2081") },
                                onClick = {
                                    billingMonth = month
                                    dueDateLabel = "25 $month 2081"
                                    monthMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dueDateLabel,
                    onValueChange = { dueDateLabel = it.take(40) },
                    label = { Text("Due Date Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tuitionText,
                        onValueChange = { tuitionText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Tuition") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = labText,
                        onValueChange = { labText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Lab") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = busText,
                        onValueChange = { busText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Bus") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Total Billable",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        NprAmountText(
                            amountNpr = total,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                    }
                }

                if (errorText != null) {
                    Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy && selectedStudent != null,
                modifier = Modifier.testTag("confirm_generate_bill_button"),
                onClick = {
                    val student = selectedStudent ?: run {
                        errorText = "Please select a student."
                        return@Button
                    }
                    onGenerate(
                        student,
                        billingMonth,
                        dueDateLabel.trim().ifBlank { "25 $billingMonth 2081" },
                        tuitionText.toLongOrNull() ?: 0L,
                        labText.toLongOrNull() ?: 0L,
                        busText.toLongOrNull() ?: 0L,
                    )
                },
            ) {
                Text("Issue Bill")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordPaymentDialog(
    students: List<Student>,
    bills: List<FeeBill>,
    preselectedStudent: Student?,
    preselectedBill: FeeBill?,
    defaultMonth: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Student, FeeBill?, String, Long, String, String, String?) -> Unit,
) {
    var selectedStudent by remember {
        mutableStateOf(
            preselectedStudent
                ?: preselectedBill?.let { bill -> students.firstOrNull { it.id == bill.studentId } }
                ?: students.firstOrNull()
        )
    }
    var studentMenuExpanded by remember { mutableStateOf(false) }

    val matchingOpenBills = remember(selectedStudent, bills) {
        bills.filter { it.studentId == selectedStudent?.id && it.balanceDueNpr > 0L }
    }
    var linkedBill by remember(selectedStudent, preselectedBill) {
        mutableStateOf(
            preselectedBill?.takeIf { it.studentId == selectedStudent?.id }
                ?: matchingOpenBills.firstOrNull()
        )
    }
    var billingMonth by remember(linkedBill) {
        mutableStateOf(linkedBill?.billingMonth ?: defaultMonth)
    }
    var amountText by remember(linkedBill, selectedStudent) {
        val suggested = linkedBill?.balanceDueNpr ?: selectedStudent?.totalMonthlyFeeNpr ?: 2400L
        mutableStateOf(suggested.coerceAtLeast(1L).toString())
    }
    var method by remember { mutableStateOf(PAYMENT_METHODS.first()) }
    var paidDateLabel by remember(billingMonth) { mutableStateOf("18 $billingMonth 2081") }
    var note by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = { Text("Record Fee Payment", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ExposedDropdownMenuBox(
                    expanded = studentMenuExpanded,
                    onExpandedChange = { studentMenuExpanded = !studentMenuExpanded },
                ) {
                    OutlinedTextField(
                        value = selectedStudent?.let { "${it.fullName} (${it.gradeSection})" } ?: "Select student",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Student") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studentMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = studentMenuExpanded,
                        onDismissRequest = { studentMenuExpanded = false },
                    ) {
                        students.forEach { st ->
                            DropdownMenuItem(
                                text = { Text("${st.fullName} • ${st.rollId}") },
                                onClick = {
                                    selectedStudent = st
                                    linkedBill = bills.firstOrNull { it.studentId == st.id && it.balanceDueNpr > 0L }
                                    studentMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                if (linkedBill != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Linked Bill: ${linkedBill!!.billNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "Balance due for ${linkedBill!!.billingMonth}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            NprAmountText(
                                amountNpr = linkedBill!!.balanceDueNpr,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit).take(7); errorText = null },
                        label = { Text("Amount (NPR) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("payment_amount_input"),
                    )
                    OutlinedTextField(
                        value = paidDateLabel,
                        onValueChange = { paidDateLabel = it.take(40) },
                        label = { Text("BS Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Text(
                    text = "Payment Channel",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PAYMENT_METHODS.forEach { ch ->
                        FilterChip(
                            selected = method == ch,
                            onClick = { method = ch },
                            label = { Text(ch) },
                            modifier = Modifier.testTag("payment_method_${ch.lowercase().replace(" ", "_")}"),
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(200) },
                    label = { Text("Reference / Voucher Note (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("payment_note_input"),
                )

                if (errorText != null) {
                    Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy && selectedStudent != null,
                modifier = Modifier.testTag("confirm_record_payment_button"),
                onClick = {
                    val student = selectedStudent ?: return@Button
                    val amount = amountText.toLongOrNull() ?: 0L
                    if (amount <= 0L) {
                        errorText = "Enter a payment amount greater than 0 NPR."
                        return@Button
                    }
                    onSubmit(
                        student,
                        linkedBill,
                        billingMonth,
                        amount,
                        method,
                        paidDateLabel.trim().ifBlank { "18 $billingMonth 2081" },
                        note.trim().ifBlank { null },
                    )
                },
            ) {
                Text("Confirm Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun ReceiptDetailDialog(
    receipt: PaymentReceipt,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val shareBody = buildString {
        appendLine("ST. XAVIER SMART — PAYMENT RECEIPT")
        appendLine("Estd 2080 • Rautahat")
        appendLine("------------------------------")
        appendLine("Receipt No: ${receipt.receiptNumber}")
        appendLine("Date: ${receipt.paidDateLabel}")
        appendLine("Student: ${receipt.studentName}")
        appendLine("Roll ID: ${receipt.rollId} • ${receipt.gradeSection}")
        appendLine("Month: ${receipt.billingMonth} BS 2081")
        appendLine("Amount Paid: ${formatNpr(receipt.amountNpr)}")
        appendLine("Method: ${receipt.paymentMethod}")
        receipt.referenceNote?.takeIf(String::isNotBlank)?.let {
            appendLine("Note: $it")
        }
        appendLine("------------------------------")
        append("Thank you for your payment.")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StXavierCrest(size = 36.dp, lightBackground = true)
                Column {
                    Text("Payment Receipt", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = receipt.receiptNumber,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        text = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReceiptRow("Student", receipt.studentName)
                    ReceiptRow("Roll / Grade", "${receipt.rollId} • ${receipt.gradeSection}")
                    ReceiptRow("Billing Month", "${receipt.billingMonth} BS 2081")
                    ReceiptRow("Payment Date", receipt.paidDateLabel)
                    ReceiptRow("Channel", receipt.paymentMethod)
                    receipt.referenceNote?.takeIf(String::isNotBlank)?.let {
                        ReceiptRow("Reference", it)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Amount Received",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        NprAmountText(
                            amountNpr = receipt.amountNpr,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "St. Xavier Smart Receipt ${receipt.receiptNumber}")
                        putExtra(Intent.EXTRA_TEXT, shareBody)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Receipt"))
                },
                modifier = Modifier.testTag("share_receipt_button"),
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Receipt")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun DeleteConfirmDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag("confirm_delete_button"),
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
