package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentReceipt
import com.example.data.PortalRole
import com.example.data.Student
import com.example.data.formatNpr
import com.example.ui.PortalDestination
import com.example.ui.PortalMetrics
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NprAmountText
import com.example.ui.components.SessionPillBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RailAccentGold
import com.example.ui.theme.RailNavy
import com.example.ui.theme.StXavierThemeExtras
import com.example.ui.theme.TabularNumberStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OverviewScreen(
    metrics: PortalMetrics,
    activeRole: PortalRole,
    currentMonth: String,
    students: List<Student>,
    recentPayments: List<PaymentReceipt>,
    onAddStudentClick: () -> Unit,
    onGenerateBillsClick: () -> Unit,
    onRecordPaymentClick: () -> Unit,
    onNavigate: (PortalDestination) -> Unit,
    onReceiptClick: (PaymentReceipt) -> Unit,
    onStudentClick: (Student) -> Unit,
    onRestoreSampleRoster: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = StXavierThemeExtras.colors

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Role Context Hero Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = RailNavy,
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeRole.label,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                            )
                            Text(
                                text = activeRole.bannerSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.82f),
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        SessionPillBadge(month = currentMonth, darkSurface = true)
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onAddStudentClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RailAccentGold,
                                contentColor = Color(0xFF261A00),
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("overview_add_student_button"),
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enroll Student")
                        }
                        FilledTonalButton(
                            onClick = onRecordPaymentClick,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("overview_record_payment_button"),
                        ) {
                            Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Record Payment")
                        }
                        OutlinedButton(
                            onClick = onGenerateBillsClick,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("overview_generate_bills_button"),
                        ) {
                            Icon(Icons.Filled.RequestQuote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate $currentMonth Bills")
                        }
                    }
                }
            }
        }

        // KPI Grid
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth < 680.dp
                if (twoColumns) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiMetricCard(
                                title = "Enrolled Students",
                                valueText = metrics.totalStudents.toString(),
                                subtitle = "${metrics.paidCount} paid this month",
                                icon = Icons.Filled.Groups,
                                accentColor = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(PortalDestination.STUDENTS) },
                            )
                            KpiMetricCard(
                                title = "Collected ($currentMonth)",
                                valueText = formatNpr(metrics.totalCollectedNpr),
                                subtitle = "of ${formatNpr(metrics.totalMonthlyBilledNpr)}",
                                icon = Icons.Filled.AccountBalanceWallet,
                                accentColor = extras.success,
                                containerColor = extras.successContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(PortalDestination.PAYMENTS) },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiMetricCard(
                                title = "Balance Due",
                                valueText = formatNpr(metrics.overdueBalanceNpr),
                                subtitle = "${metrics.overdueCount} overdue • ${metrics.partialCount} partial",
                                icon = Icons.Filled.WarningAmber,
                                accentColor = MaterialTheme.colorScheme.error,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(PortalDestination.FEES) },
                            )
                            KpiMetricCard(
                                title = "Avg Attendance",
                                valueText = "${String.format(Locale.US, "%.1f", metrics.avgAttendancePercent)}%",
                                subtitle = "Term avg ${String.format(Locale.US, "%.1f", metrics.avgTermScore)}%",
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                accentColor = extras.gold,
                                containerColor = extras.goldContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(PortalDestination.STUDENTS) },
                            )
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiMetricCard(
                            title = "Enrolled Students",
                            valueText = metrics.totalStudents.toString(),
                            subtitle = "${metrics.paidCount} paid this month",
                            icon = Icons.Filled.Groups,
                            accentColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(PortalDestination.STUDENTS) },
                        )
                        KpiMetricCard(
                            title = "Collected ($currentMonth)",
                            valueText = formatNpr(metrics.totalCollectedNpr),
                            subtitle = "of ${formatNpr(metrics.totalMonthlyBilledNpr)}",
                            icon = Icons.Filled.AccountBalanceWallet,
                            accentColor = extras.success,
                            containerColor = extras.successContainer,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(PortalDestination.PAYMENTS) },
                        )
                        KpiMetricCard(
                            title = "Balance Due",
                            valueText = formatNpr(metrics.overdueBalanceNpr),
                            subtitle = "${metrics.overdueCount} overdue • ${metrics.partialCount} partial",
                            icon = Icons.Filled.WarningAmber,
                            accentColor = MaterialTheme.colorScheme.error,
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(PortalDestination.FEES) },
                        )
                        KpiMetricCard(
                            title = "Avg Attendance",
                            valueText = "${String.format(Locale.US, "%.1f", metrics.avgAttendancePercent)}%",
                            subtitle = "Term avg ${String.format(Locale.US, "%.1f", metrics.avgTermScore)}%",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            accentColor = extras.gold,
                            containerColor = extras.goldContainer,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(PortalDestination.STUDENTS) },
                        )
                    }
                }
            }
        }

        if (students.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Student Records Yet",
                    subtitle = "Enroll students manually or load the sample St. Xavier Smart roster to explore billing and analytics.",
                    icon = Icons.Filled.School,
                    actionLabel = "Load Sample Roster",
                    onActionClick = onRestoreSampleRoster,
                    actionTestTag = "overview_restore_roster_button",
                )
            }
        } else {
            // Fee Status Distribution Bar Chart (Canvas)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Fee Collection Status",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                Text(
                                    text = "$currentMonth BS 2081 • ${metrics.totalStudents} students",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "${if (metrics.totalMonthlyBilledNpr > 0) ((metrics.totalCollectedNpr * 100) / metrics.totalMonthlyBilledNpr).coerceIn(0, 100) else 0}% collected",
                                style = MaterialTheme.typography.labelLarge,
                                color = extras.success,
                            )
                        }

                        val total = metrics.totalStudents.coerceAtLeast(1).toFloat()
                        val paidColor = extras.success
                        val partialColor = extras.warning
                        val overdueColor = MaterialTheme.colorScheme.error
                        val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            val w = size.width
                            val h = size.height
                            drawRoundRect(color = trackColor, cornerRadius = CornerRadius(h / 2f, h / 2f))
                            var x = 0f
                            val paidW = (metrics.paidCount / total) * w
                            val partialW = (metrics.partialCount / total) * w
                            val overdueW = (metrics.overdueCount / total) * w

                            if (paidW > 0f) {
                                drawRect(color = paidColor, topLeft = Offset(x, 0f), size = Size(paidW, h))
                                x += paidW
                            }
                            if (partialW > 0f) {
                                drawRect(color = partialColor, topLeft = Offset(x, 0f), size = Size(partialW, h))
                                x += partialW
                            }
                            if (overdueW > 0f) {
                                drawRect(color = overdueColor, topLeft = Offset(x, 0f), size = Size(overdueW, h))
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ChartLegendItem("Paid", metrics.paidCount, paidColor)
                            ChartLegendItem("Partial", metrics.partialCount, partialColor)
                            ChartLegendItem("Overdue", metrics.overdueCount, overdueColor)
                        }
                    }
                }
            }

            // Recent Payments & Attention Needed
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val sideBySide = maxWidth >= 720.dp
                    val overdueStudents = students.filter { it.feeStatus != "Paid" }

                    if (sideBySide) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            RecentPaymentsCard(
                                payments = recentPayments.take(4),
                                onSeeAll = { onNavigate(PortalDestination.PAYMENTS) },
                                onReceiptClick = onReceiptClick,
                                modifier = Modifier.weight(1f),
                            )
                            AttentionRosterCard(
                                students = overdueStudents,
                                onSeeAll = { onNavigate(PortalDestination.STUDENTS) },
                                onStudentClick = onStudentClick,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            AttentionRosterCard(
                                students = overdueStudents,
                                onSeeAll = { onNavigate(PortalDestination.STUDENTS) },
                                onStudentClick = onStudentClick,
                            )
                            RecentPaymentsCard(
                                payments = recentPayments.take(4),
                                onSeeAll = { onNavigate(PortalDestination.PAYMENTS) },
                                onReceiptClick = onReceiptClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiMetricCard(
    title: String,
    valueText: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = valueText,
                style = TabularNumberStyle.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChartLegendItem(label: String, count: Int, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label ($count)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun RecentPaymentsCard(
    payments: List<PaymentReceipt>,
    onSeeAll: () -> Unit,
    onReceiptClick: (PaymentReceipt) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = StXavierThemeExtras.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Recent Receipts", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onSeeAll)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            if (payments.isEmpty()) {
                Text(
                    text = "No payments recorded yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            } else {
                payments.forEach { receipt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .clickable { onReceiptClick(receipt) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = receipt.studentName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${receipt.paymentMethod} • ${receipt.paidDateLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        NprAmountText(
                            amountNpr = receipt.amountNpr,
                            color = extras.success,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttentionRosterCard(
    students: List<Student>,
    onSeeAll: () -> Unit,
    onStudentClick: (Student) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = StXavierThemeExtras.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Fee Follow-up Needed", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Open Roster",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onSeeAll)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            if (students.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extras.success)
                    Text(
                        text = "All students are up to date for this month!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                students.forEach { student ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .clickable { onStudentClick(student) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${student.rollId} • ${student.gradeSection} • ${student.guardianPhone}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(status = student.feeStatus)
                    }
                }
            }
        }
    }
}
