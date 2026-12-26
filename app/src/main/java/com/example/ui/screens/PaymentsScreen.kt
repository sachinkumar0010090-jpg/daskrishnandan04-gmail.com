package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.data.PaymentReceipt
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NprAmountText
import com.example.ui.theme.RailNavy
import com.example.ui.theme.StXavierThemeExtras

@Composable
fun PaymentsScreen(
    payments: List<PaymentReceipt>,
    onRecordPaymentClick: () -> Unit,
    onReceiptClick: (PaymentReceipt) -> Unit,
    onDeletePayment: (PaymentReceipt) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = StXavierThemeExtras.colors
    val totalCollected = payments.sumOf { it.amountNpr }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Payments & Receipts", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${payments.size} receipts recorded",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onRecordPaymentClick,
                colors = ButtonDefaults.buttonColors(containerColor = RailNavy, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("record_payment_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Record Pay")
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = extras.successContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, extras.success.copy(alpha = 0.25f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Total Ledger Collection",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.onSuccessContainer,
                    )
                    Text(
                        text = "Tap any receipt to view or share",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.onSuccessContainer.copy(alpha = 0.78f),
                    )
                }
                NprAmountText(
                    amountNpr = totalCollected,
                    color = extras.onSuccessContainer,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        if (payments.isEmpty()) {
            EmptyStateCard(
                title = "No Payment Receipts Yet",
                subtitle = "Record Cash, eSewa, Khalti, or Bank Transfer payments to generate shareable receipts.",
                icon = Icons.Filled.ReceiptLong,
                actionLabel = "Record Payment",
                onActionClick = onRecordPaymentClick,
                actionTestTag = "empty_record_payment_button",
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(payments, key = { it.id }) { receipt ->
                    PaymentReceiptCard(
                        receipt = receipt,
                        onClick = { onReceiptClick(receipt) },
                        onDelete = { onDeletePayment(receipt) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentReceiptCard(
    receipt: PaymentReceipt,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val extras = StXavierThemeExtras.colors
    val icon: ImageVector = when (receipt.paymentMethod) {
        "eSewa", "Khalti" -> Icons.Filled.PhoneAndroid
        "Bank Transfer" -> Icons.Filled.AccountBalance
        else -> Icons.Filled.Payments
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("receipt_card_${receipt.receiptNumber}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = receipt.paymentMethod,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = receipt.studentName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${receipt.receiptNumber} • ${receipt.paymentMethod} • ${receipt.billingMonth}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = receipt.paidDateLabel + (receipt.referenceNote?.let { " • $it" } ?: ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                NprAmountText(
                    amountNpr = receipt.amountNpr,
                    color = extras.success,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete receipt",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
