package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class SchoolRepository(
    private val firestore: FirebaseFirestore,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    )

    private fun studentsRef(uid: String) =
        firestore.collection("users").document(uid).collection("students")

    private fun billsRef(uid: String) =
        firestore.collection("users").document(uid).collection("bills")

    private fun paymentsRef(uid: String) =
        firestore.collection("users").document(uid).collection("payments")

    private fun settingsDoc(uid: String) =
        firestore.collection("users").document(uid).collection("settings").document("portal")

    fun observeStudents(uid: String): Flow<List<Student>> = callbackFlow {
        val registration = studentsRef(uid)
            .orderBy("rollId", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(Student::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observeBills(uid: String): Flow<List<FeeBill>> = callbackFlow {
        val registration = billsRef(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(FeeBill::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observePayments(uid: String): Flow<List<PaymentReceipt>> = callbackFlow {
        val registration = paymentsRef(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(PaymentReceipt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observePortalSettings(uid: String): Flow<PortalSettings?> = callbackFlow {
        val registration = settingsDoc(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val settings = snapshot?.takeIf { it.exists() }
                    ?.toObject(PortalSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                trySend(settings)
            }
        awaitClose { registration.remove() }
    }

    suspend fun seedInitialRosterIfNeeded(uid: String): Result<Boolean> = runMutation(
        op = OperationType.WRITE,
        path = "users/$uid/settings/portal",
    ) {
        val settingsSnap = settingsDoc(uid).get().await()
        if (settingsSnap.exists()) {
            return@runMutation false
        }
        writeStarterRosterBatch(uid, markSettings = true)
        true
    }

    suspend fun restoreSampleRoster(uid: String): Result<Unit> = runMutation(
        op = OperationType.WRITE,
        path = "users/$uid/students",
    ) {
        writeStarterRosterBatch(uid, markSettings = false)
    }

    private suspend fun writeStarterRosterBatch(uid: String, markSettings: Boolean) {
        val batch = firestore.batch()
        val starters = starterStudents()

        starters.forEach { seed ->
            val studentDoc = studentsRef(uid).document(seed.docId)
            val studentPayload = mapOf<String, Any>(
                "rollId" to seed.rollId,
                "fullName" to seed.fullName,
                "gradeSection" to seed.gradeSection,
                "guardianName" to seed.guardianName,
                "guardianPhone" to seed.guardianPhone,
                "busRoute" to seed.busRoute,
                "attendancePercent" to seed.attendancePercent,
                "termAverage" to seed.termAverage,
                "tuitionFeeNpr" to seed.tuitionFeeNpr,
                "labFeeNpr" to seed.labFeeNpr,
                "busFeeNpr" to seed.busFeeNpr,
                "feeStatus" to seed.feeStatus,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(studentDoc, studentPayload)

            val total = seed.tuitionFeeNpr + seed.labFeeNpr + seed.busFeeNpr
            val billDoc = billsRef(uid).document("bill-${seed.docId}-mg")
            val billStatus = when (seed.feeStatus) {
                "Paid" -> "Paid"
                "Partial" -> "Partial"
                else -> "Overdue"
            }
            val paidAmount = when (seed.feeStatus) {
                "Paid" -> total
                "Partial" -> seed.paidSeedNpr
                else -> 0L
            }
            val billPayload = mapOf<String, Any>(
                "billNumber" to "BILL-2081-${seed.rollSuffix}-MG",
                "studentId" to seed.docId,
                "studentName" to seed.fullName,
                "rollId" to seed.rollId,
                "gradeSection" to seed.gradeSection,
                "billingMonth" to "Mangsir",
                "tuitionFeeNpr" to seed.tuitionFeeNpr,
                "labFeeNpr" to seed.labFeeNpr,
                "busFeeNpr" to seed.busFeeNpr,
                "totalAmountNpr" to total,
                "paidAmountNpr" to paidAmount,
                "status" to billStatus,
                "dueDateLabel" to "25 Mangsir 2081",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(billDoc, billPayload)

            if (paidAmount > 0L) {
                val receiptDoc = paymentsRef(uid).document("rcp-${seed.docId}-mg")
                val paymentPayload = mutableMapOf<String, Any>(
                    "receiptNumber" to "RCP-2081-1${seed.rollSuffix}",
                    "studentId" to seed.docId,
                    "studentName" to seed.fullName,
                    "rollId" to seed.rollId,
                    "gradeSection" to seed.gradeSection,
                    "billId" to "bill-${seed.docId}-mg",
                    "billingMonth" to "Mangsir",
                    "amountNpr" to paidAmount,
                    "paymentMethod" to seed.paymentMethod,
                    "paidDateLabel" to seed.paidDateLabel,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                seed.referenceNote?.let { paymentPayload["referenceNote"] = it }
                batch.set(receiptDoc, paymentPayload)
            }
        }

        if (markSettings) {
            batch.set(
                settingsDoc(uid),
                mapOf(
                    "activeRole" to PortalRole.ADMIN.wireValue,
                    "currentMonth" to "Mangsir",
                    "sampleSeeded" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        batch.commit().await()
    }

    suspend fun addStudent(uid: String, student: Student): Result<String> = runMutation(
        op = OperationType.CREATE,
        path = "users/$uid/students",
    ) {
        val docRef = studentsRef(uid).document()
        val payload = mapOf<String, Any>(
            "rollId" to student.rollId.trim().take(40),
            "fullName" to student.fullName.trim().take(120),
            "gradeSection" to student.gradeSection.trim().take(40),
            "guardianName" to student.guardianName.trim().take(120),
            "guardianPhone" to student.guardianPhone.trim().take(40),
            "busRoute" to student.busRoute.trim().take(80),
            "attendancePercent" to student.attendancePercent.coerceIn(0L, 100L),
            "termAverage" to student.termAverage.coerceIn(0.0, 100.0),
            "tuitionFeeNpr" to student.tuitionFeeNpr.coerceIn(0L, 1_000_000L),
            "labFeeNpr" to student.labFeeNpr.coerceIn(0L, 1_000_000L),
            "busFeeNpr" to student.busFeeNpr.coerceIn(0L, 1_000_000L),
            "feeStatus" to sanitizeFeeStatus(student.feeStatus),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
        docRef.id
    }

    suspend fun updateStudent(uid: String, student: Student): Result<Unit> = runMutation(
        op = OperationType.UPDATE,
        path = "users/$uid/students/${student.id}",
    ) {
        val payload = mapOf<String, Any>(
            "rollId" to student.rollId.trim().take(40),
            "fullName" to student.fullName.trim().take(120),
            "gradeSection" to student.gradeSection.trim().take(40),
            "guardianName" to student.guardianName.trim().take(120),
            "guardianPhone" to student.guardianPhone.trim().take(40),
            "busRoute" to student.busRoute.trim().take(80),
            "attendancePercent" to student.attendancePercent.coerceIn(0L, 100L),
            "termAverage" to student.termAverage.coerceIn(0.0, 100.0),
            "tuitionFeeNpr" to student.tuitionFeeNpr.coerceIn(0L, 1_000_000L),
            "labFeeNpr" to student.labFeeNpr.coerceIn(0L, 1_000_000L),
            "busFeeNpr" to student.busFeeNpr.coerceIn(0L, 1_000_000L),
            "feeStatus" to sanitizeFeeStatus(student.feeStatus),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        studentsRef(uid).document(student.id).update(payload).await()
    }

    suspend fun deleteStudent(uid: String, studentId: String): Result<Unit> = runMutation(
        op = OperationType.DELETE,
        path = "users/$uid/students/$studentId",
    ) {
        studentsRef(uid).document(studentId).delete().await()
    }

    suspend fun createBill(
        uid: String,
        student: Student,
        billingMonth: String,
        dueDateLabel: String,
        tuitionFeeNpr: Long = student.tuitionFeeNpr,
        labFeeNpr: Long = student.labFeeNpr,
        busFeeNpr: Long = student.busFeeNpr,
        initialStatus: String = "Pending",
    ): Result<String> = runMutation(
        op = OperationType.CREATE,
        path = "users/$uid/bills",
    ) {
        val code = monthCode(billingMonth)
        val rollSuffix = student.rollId.takeLast(3).ifBlank { Random.nextInt(100, 999).toString() }
        val docRef = billsRef(uid).document()
        val safeTuition = tuitionFeeNpr.coerceIn(0L, 1_000_000L)
        val safeLab = labFeeNpr.coerceIn(0L, 1_000_000L)
        val safeBus = busFeeNpr.coerceIn(0L, 1_000_000L)
        val total = safeTuition + safeLab + safeBus
        val payload = mapOf<String, Any>(
            "billNumber" to "BILL-2081-$rollSuffix-$code".take(40),
            "studentId" to student.id,
            "studentName" to student.fullName.trim().take(120),
            "rollId" to student.rollId.trim().take(40),
            "gradeSection" to student.gradeSection.trim().take(40),
            "billingMonth" to billingMonth.trim().take(40),
            "tuitionFeeNpr" to safeTuition,
            "labFeeNpr" to safeLab,
            "busFeeNpr" to safeBus,
            "totalAmountNpr" to total,
            "paidAmountNpr" to 0L,
            "status" to sanitizeBillStatus(initialStatus),
            "dueDateLabel" to dueDateLabel.trim().take(40),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
        docRef.id
    }

    suspend fun generateMissingBillsForMonth(
        uid: String,
        students: List<Student>,
        existingBills: List<FeeBill>,
        billingMonth: String,
        dueDateLabel: String,
    ): Result<Int> = runMutation(
        op = OperationType.CREATE,
        path = "users/$uid/bills",
    ) {
        val alreadyBilledStudentIds = existingBills
            .filter { it.billingMonth.equals(billingMonth, ignoreCase = true) }
            .map { it.studentId }
            .toSet()
        val missing = students.filter { it.id !in alreadyBilledStudentIds }
        if (missing.isEmpty()) return@runMutation 0

        val code = monthCode(billingMonth)
        val batch = firestore.batch()
        missing.forEach { student ->
            val docRef = billsRef(uid).document()
            val rollSuffix = student.rollId.takeLast(3).ifBlank { Random.nextInt(100, 999).toString() }
            val safeTuition = student.tuitionFeeNpr.coerceIn(0L, 1_000_000L)
            val safeLab = student.labFeeNpr.coerceIn(0L, 1_000_000L)
            val safeBus = student.busFeeNpr.coerceIn(0L, 1_000_000L)
            val total = safeTuition + safeLab + safeBus
            val payload = mapOf<String, Any>(
                "billNumber" to "BILL-2081-$rollSuffix-$code".take(40),
                "studentId" to student.id,
                "studentName" to student.fullName.trim().take(120),
                "rollId" to student.rollId.trim().take(40),
                "gradeSection" to student.gradeSection.trim().take(40),
                "billingMonth" to billingMonth.trim().take(40),
                "tuitionFeeNpr" to safeTuition,
                "labFeeNpr" to safeLab,
                "busFeeNpr" to safeBus,
                "totalAmountNpr" to total,
                "paidAmountNpr" to 0L,
                "status" to "Pending",
                "dueDateLabel" to dueDateLabel.trim().take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(docRef, payload)
        }
        batch.commit().await()
        missing.size
    }

    suspend fun recordPayment(
        uid: String,
        student: Student,
        bill: FeeBill?,
        billingMonth: String,
        amountNpr: Long,
        paymentMethod: String,
        paidDateLabel: String,
        referenceNote: String?,
    ): Result<String> = runMutation(
        op = OperationType.CREATE,
        path = "users/$uid/payments",
    ) {
        val safeAmount = amountNpr.coerceIn(1L, 3_000_000L)
        val receiptNum = "RCP-2081-${Random.nextInt(2000, 9999)}"
        val receiptRef = paymentsRef(uid).document()
        val batch = firestore.batch()

        val paymentPayload = mutableMapOf<String, Any>(
            "receiptNumber" to receiptNum,
            "studentId" to student.id,
            "studentName" to student.fullName.trim().take(120),
            "rollId" to student.rollId.trim().take(40),
            "gradeSection" to student.gradeSection.trim().take(40),
            "billingMonth" to billingMonth.trim().take(40),
            "amountNpr" to safeAmount,
            "paymentMethod" to sanitizePaymentMethod(paymentMethod),
            "paidDateLabel" to paidDateLabel.trim().ifBlank { "18 Mangsir 2081" }.take(40),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (!bill?.id.isNullOrBlank()) {
            paymentPayload["billId"] = bill!!.id
        }
        val trimmedNote = referenceNote?.trim().orEmpty()
        if (trimmedNote.isNotEmpty()) {
            paymentPayload["referenceNote"] = trimmedNote.take(200)
        }
        batch.set(receiptRef, paymentPayload)

        val newStudentStatus: String = if (bill != null) {
            val newPaid = (bill.paidAmountNpr + safeAmount).coerceAtMost(3_000_000L)
            val billStatus = when {
                newPaid >= bill.totalAmountNpr -> "Paid"
                newPaid > 0L -> "Partial"
                else -> "Pending"
            }
            batch.update(
                billsRef(uid).document(bill.id),
                mapOf(
                    "paidAmountNpr" to newPaid,
                    "status" to billStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (billStatus == "Paid") "Paid" else "Partial"
        } else {
            if (safeAmount >= student.totalMonthlyFeeNpr && student.totalMonthlyFeeNpr > 0L) "Paid" else "Partial"
        }

        batch.update(
            studentsRef(uid).document(student.id),
            mapOf(
                "feeStatus" to newStudentStatus,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        batch.commit().await()
        receiptRef.id
    }

    suspend fun deleteBill(uid: String, billId: String): Result<Unit> = runMutation(
        op = OperationType.DELETE,
        path = "users/$uid/bills/$billId",
    ) {
        billsRef(uid).document(billId).delete().await()
    }

    suspend fun deletePayment(uid: String, paymentId: String): Result<Unit> = runMutation(
        op = OperationType.DELETE,
        path = "users/$uid/payments/$paymentId",
    ) {
        paymentsRef(uid).document(paymentId).delete().await()
    }

    suspend fun updateBillStatus(uid: String, billId: String, status: String): Result<Unit> = runMutation(
        op = OperationType.UPDATE,
        path = "users/$uid/bills/$billId",
    ) {
        billsRef(uid).document(billId).update(
            mapOf(
                "status" to sanitizeBillStatus(status),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun updatePortalSettings(
        uid: String,
        activeRole: PortalRole,
        currentMonth: String,
        sampleSeeded: Boolean,
    ): Result<Unit> = runMutation(
        op = OperationType.UPDATE,
        path = "users/$uid/settings/portal",
    ) {
        val docRef = settingsDoc(uid)
        val snap = docRef.get().await()
        if (snap.exists()) {
            docRef.update(
                mapOf(
                    "activeRole" to activeRole.wireValue,
                    "currentMonth" to currentMonth.trim().take(40),
                    "sampleSeeded" to sampleSeeded,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "activeRole" to activeRole.wireValue,
                    "currentMonth" to currentMonth.trim().take(40),
                    "sampleSeeded" to sampleSeeded,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    private suspend fun <T> runMutation(
        op: OperationType,
        path: String,
        block: suspend () -> T,
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, op, path)
            Result.failure(e)
        }
    }

    private fun sanitizeFeeStatus(status: String): String =
        if (status in FEE_STATUSES) status else "Paid"

    private fun sanitizeBillStatus(status: String): String =
        if (status in BILL_STATUSES) status else "Pending"

    private fun sanitizePaymentMethod(method: String): String =
        if (method in PAYMENT_METHODS) method else "Cash"

    private data class StarterStudent(
        val docId: String,
        val rollId: String,
        val rollSuffix: String,
        val fullName: String,
        val gradeSection: String,
        val guardianName: String,
        val guardianPhone: String,
        val busRoute: String,
        val attendancePercent: Long,
        val termAverage: Double,
        val tuitionFeeNpr: Long,
        val labFeeNpr: Long,
        val busFeeNpr: Long,
        val feeStatus: String,
        val paidSeedNpr: Long,
        val paymentMethod: String,
        val paidDateLabel: String,
        val referenceNote: String?,
    )

    private fun starterStudents() = listOf(
        StarterStudent(
            docId = "sx-2081-042",
            rollId = "SX-2081-042",
            rollSuffix = "042",
            fullName = "Aarav Kumar Sah",
            gradeSection = "Grade 8-A",
            guardianName = "Ram Babu Sah",
            guardianPhone = "98440-12890",
            busRoute = "Badaharwa-05",
            attendancePercent = 96L,
            termAverage = 88.4,
            tuitionFeeNpr = 2400L,
            labFeeNpr = 350L,
            busFeeNpr = 650L,
            feeStatus = "Paid",
            paidSeedNpr = 3400L,
            paymentMethod = "eSewa",
            paidDateLabel = "10 Mangsir 2081",
            referenceNote = "Full Mangsir fee settled via eSewa",
        ),
        StarterStudent(
            docId = "sx-2081-019",
            rollId = "SX-2081-019",
            rollSuffix = "019",
            fullName = "Priya Kumari Patel",
            gradeSection = "Grade 9-A",
            guardianName = "Suresh Patel",
            guardianPhone = "98158-44210",
            busRoute = "Gaur Road",
            attendancePercent = 91L,
            termAverage = 84.0,
            tuitionFeeNpr = 2700L,
            labFeeNpr = 400L,
            busFeeNpr = 700L,
            feeStatus = "Overdue",
            paidSeedNpr = 0L,
            paymentMethod = "Cash",
            paidDateLabel = "12 Mangsir 2081",
            referenceNote = null,
        ),
        StarterStudent(
            docId = "sx-2081-078",
            rollId = "SX-2081-078",
            rollSuffix = "078",
            fullName = "Rohan Thakur",
            gradeSection = "Grade 8-A",
            guardianName = "Mahesh Thakur",
            guardianPhone = "98042-77120",
            busRoute = "Self / Walk",
            attendancePercent = 94L,
            termAverage = 79.5,
            tuitionFeeNpr = 2400L,
            labFeeNpr = 350L,
            busFeeNpr = 0L,
            feeStatus = "Partial",
            paidSeedNpr = 1500L,
            paymentMethod = "Khalti",
            paidDateLabel = "14 Mangsir 2081",
            referenceNote = "Advance installment; balance due by 25 Mangsir",
        ),
        StarterStudent(
            docId = "sx-2081-005",
            rollId = "SX-2081-005",
            rollSuffix = "005",
            fullName = "Sita Kumari Yadav",
            gradeSection = "Grade 10-A",
            guardianName = "Hari Narayan Yadav",
            guardianPhone = "98441-90344",
            busRoute = "Matsari-02",
            attendancePercent = 98L,
            termAverage = 92.1,
            tuitionFeeNpr = 2950L,
            labFeeNpr = 450L,
            busFeeNpr = 650L,
            feeStatus = "Paid",
            paidSeedNpr = 4050L,
            paymentMethod = "Bank Transfer",
            paidDateLabel = "08 Mangsir 2081",
            referenceNote = "Nabil Bank voucher #NB-4418",
        ),
        StarterStudent(
            docId = "sx-2081-112",
            rollId = "SX-2081-112",
            rollSuffix = "112",
            fullName = "Bibek Kumar Mandal",
            gradeSection = "Grade 7-B",
            guardianName = "Dipendra Mandal",
            guardianPhone = "98550-31892",
            busRoute = "Badaharwa-05",
            attendancePercent = 89L,
            termAverage = 76.0,
            tuitionFeeNpr = 2150L,
            labFeeNpr = 300L,
            busFeeNpr = 650L,
            feeStatus = "Paid",
            paidSeedNpr = 3100L,
            paymentMethod = "Cash",
            paidDateLabel = "11 Mangsir 2081",
            referenceNote = "Paid at school bursar counter",
        ),
    )
}
