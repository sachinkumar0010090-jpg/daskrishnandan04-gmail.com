package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

val BS_MONTHS = listOf(
    "Baisakh", "Jestha", "Asar", "Shrawan", "Bhadra", "Ashwin",
    "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra",
)

val FEE_STATUSES = listOf("Paid", "Partial", "Overdue")
val BILL_STATUSES = listOf("Paid", "Partial", "Pending", "Overdue")
val PAYMENT_METHODS = listOf("Cash", "eSewa", "Khalti", "Bank Transfer")

enum class PortalRole(
    val wireValue: String,
    val label: String,
    val staffTitle: String,
    val bannerSummary: String,
) {
    ADMIN(
        wireValue = "admin",
        label = "Admin & Finance",
        staffTitle = "School Bursar",
        bannerSummary = "Full ledger, billing, receipts, and student enrollment controls enabled.",
    ),
    PRINCIPAL(
        wireValue = "principal",
        label = "Principal & Academic",
        staffTitle = "Principal Office",
        bannerSummary = "Monitoring term averages, attendance benchmarks, and school-wide fee health.",
    ),
    TEACHER(
        wireValue = "teacher",
        label = "Teacher & Class",
        staffTitle = "Class Teacher",
        bannerSummary = "Quick access to student profiles, guardian contacts, and class attendance.",
    ),
    PARENT(
        wireValue = "parent",
        label = "Parent & Student",
        staffTitle = "Guardian View",
        bannerSummary = "Viewing monthly fee breakdown, transport routes, and payment receipts.",
    );

    companion object {
        fun fromWire(value: String?): PortalRole =
            entries.firstOrNull { it.wireValue == value } ?: ADMIN
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val permissionDenied: Boolean = false) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class Student(
    @DocumentId val id: String = "",
    val rollId: String = "",
    val fullName: String = "",
    val gradeSection: String = "",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val busRoute: String = "",
    val attendancePercent: Long = 0L,
    val termAverage: Double = 0.0,
    val tuitionFeeNpr: Long = 0L,
    val labFeeNpr: Long = 0L,
    val busFeeNpr: Long = 0L,
    val feeStatus: String = "Paid",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val totalMonthlyFeeNpr: Long
        get() = tuitionFeeNpr + labFeeNpr + busFeeNpr

    val initials: String
        get() = computeInitials(fullName)
}

@Keep
@IgnoreExtraProperties
data class FeeBill(
    @DocumentId val id: String = "",
    val billNumber: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val rollId: String = "",
    val gradeSection: String = "",
    val billingMonth: String = "Mangsir",
    val tuitionFeeNpr: Long = 0L,
    val labFeeNpr: Long = 0L,
    val busFeeNpr: Long = 0L,
    val totalAmountNpr: Long = 0L,
    val paidAmountNpr: Long = 0L,
    val status: String = "Pending",
    val dueDateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val balanceDueNpr: Long
        get() = (totalAmountNpr - paidAmountNpr).coerceAtLeast(0L)

    val paidFraction: Float
        get() = if (totalAmountNpr <= 0L) 0f else (paidAmountNpr.toFloat() / totalAmountNpr.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class PaymentReceipt(
    @DocumentId val id: String = "",
    val receiptNumber: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val rollId: String = "",
    val gradeSection: String = "",
    val billId: String? = null,
    val billingMonth: String = "Mangsir",
    val amountNpr: Long = 0L,
    val paymentMethod: String = "Cash",
    val referenceNote: String? = null,
    val paidDateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PortalSettings(
    @DocumentId val id: String = "",
    val activeRole: String = PortalRole.ADMIN.wireValue,
    val currentMonth: String = "Mangsir",
    val sampleSeeded: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

fun computeInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "SX"
        parts.size == 1 -> parts.first().take(2).uppercase(Locale.getDefault())
        else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.getDefault())
    }
}

fun formatNpr(amount: Long, includePrefix: Boolean = true): String {
    val formatted = NumberFormat.getIntegerInstance(Locale.US).format(amount)
    return if (includePrefix) "NPR $formatted" else formatted
}

fun monthCode(month: String): String = when (month.lowercase(Locale.US)) {
    "baisakh" -> "BA"
    "jestha" -> "JE"
    "asar" -> "AS"
    "shrawan" -> "SH"
    "bhadra" -> "BH"
    "ashwin" -> "AW"
    "kartik" -> "KA"
    "mangsir" -> "MG"
    "poush" -> "PO"
    "magh" -> "MA"
    "falgun" -> "FA"
    "chaitra" -> "CH"
    else -> month.take(2).uppercase(Locale.US).ifBlank { "MS" }
}
