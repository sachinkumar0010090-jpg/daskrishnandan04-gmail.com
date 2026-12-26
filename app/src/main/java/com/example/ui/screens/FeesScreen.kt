package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BILL_STATUSES
import com.example.data.BS_MONTHS
import com.example.data.FeeBill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NprAmountText
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RailNavy
import com.example.ui.theme.StXavierThemeExtras

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeesScreen(
    bills: List<FeeBill>,
    selectedMonth: String,
    selectedStatus: String,
    onMonthChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onGenerateSingleBillClick: () -> Unit,
    onGenerateAllMissingClick: (String) -> Unit,
    onRecordPaymentForBill: (FeeBill) -> Unit,
    onDeleteBill: (FeeBill) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalBilled = bills.sumOf { it.totalAmountNpr }
    val totalCollected = bills.sumOf { it.paidAmountNpr }
    val totalBalance = bills.sumOf { it.balanceDueNpr }
    val extras = StXavierThemeExtras.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header + Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Monthly Fees & Bills", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${bills.size} invoices • ${if (selectedMonth == "All") "All BS 2081 Months" else "$selectedMonth BS 2081"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onGenerateSingleBillClick,
                colors = ButtonDefaults.buttonColors(containerColor = RailNavy, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("generate_bill_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Bill")
            }
        }

        // Compact Summary Row
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FeeSummaryCol("Billed", totalBilled, MaterialTheme.colorScheme.primary)
                FeeSummaryCol("Collected", totalCollected, extras.success)
                FeeSummaryCol("Due", totalBalance, MaterialTheme.colorScheme.error)
            }
        }

        // Month selector chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedMonth == "All",
                onClick = { onMonthChange("All") },
                label = { Text("All Months") },
            )
            BS_MONTHS.forEach { month ->
                FilterChip(
                    selected = selectedMonth == month,
                    onClick = { onMonthChange(month) },
                    label = { Text(month) },
                    modifier = Modifier.testTag("bill_month_${month.lowercase()}"),
                )
            }
        }

        // Status chips + Bulk bill action
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            (listOf("All") + BILL_STATUSES).forEach { st ->
                FilterChip(
                    selected = selectedStatus == st,
                    onClick = { onStatusChange(st) },
                    label = { Text(if (st == "All") "All Status" else st) },
                )
            }
            if (selectedMonth != "All") {
                OutlinedButton(
                    onClick = { onGenerateAllMissingClick(selectedMonth) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("bulk_generate_bills_button"),
                ) {
                    Icon(Icons.Filled.RequestQuote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bill Missing Students")
                }
            }
        }

        if (bills.isEmpty()) {
            EmptyStateCard(
                title = "No Bills Found",
                subtitle = if (selectedMonth == "All") {
                    "Issue itemized monthly fee bills for your enrolled students."
                } else {
                    "No invoices issued for $selectedMonth BS 2081 matching this filter."
                },
                icon = Icons.Filled.RequestQuote,
                actionLabel = if (selectedMonth == "All") "Generate Bill" else "Generate $selectedMonth Bills",
                onActionClick = {
                    if (selectedMonth == "All") onGenerateSingleBillClick()
                    else onGenerateAllMissingClick(selectedMonth)
                },
                actionTestTag = "empty_fees_generate_button",
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(bills, key = { it.id }) { bill ->
                    FeeBillCard(
                        bill = bill,
                        onRecordPayment = { onRecordPaymentForBill(bill) },
                        onDelete = { onDeleteBill(bill) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FeeSummaryCol(label: String, amount: Long, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(2.dp))
        NprAmountText(amountNpr = amount, color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FeeBillCard(
    bill: FeeBill,
    onRecordPayment: () -> Unit,
    onDelete: () -> Unit,
) {
    val extras = StXavierThemeExtras.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bill_card_${bill.billNumber}"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bill.studentName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${bill.billNumber} • ${bill.gradeSection} • ${bill.billingMonth}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Due: ${bill.dueDateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(status = bill.status)
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete bill",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniFeeChip("Tuition", bill.tuitionFeeNpr, Modifier.weight(1f))
                MiniFeeChip("Lab", bill.labFeeNpr, Modifier.weight(1f))
                MiniFeeChip("Bus", bill.busFeeNpr, Modifier.weight(1f))
            }

            LinearProgressIndicator(
                progress = { bill.paidFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (bill.balanceDueNpr == 0L) extras.success else MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Paid / Total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        NprAmountText(bill.paidAmountNpr, color = extras.success, fontSize = 14.sp, includePrefix = false)
                        Text("/", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        NprAmountText(bill.totalAmountNpr, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    }
                }
                if (bill.balanceDueNpr > 0L) {
                    Button(
                        onClick = onRecordPayment,
                        colors = ButtonDefaults.buttonColors(containerColor = RailNavy, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("pay_bill_${bill.billNumber}"),
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pay Balance")
                    }
                } else {
                    Text(
                        text = "Settled in Full",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.success,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniFeeChip(label: String, amount: Long, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(8.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            NprAmountText(amountNpr = amount, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, includePrefix = false)
        }
    }
}
