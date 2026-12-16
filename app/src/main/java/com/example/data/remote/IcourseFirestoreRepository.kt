package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.legal.LegalDocumentsContent
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class IcourseFirestoreRepository(context: Context) {

    private val databaseId: String = context.getString(R.string.firestore_database_id)
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    private inline fun <reified T> observeQuery(
        query: Query,
        path: String
    ): Flow<List<T>> = callbackFlow {
        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                FirestoreErrorHandler.logError(error, OperationType.LIST, path)
                if (FirestoreErrorHandler.isPermissionFailure(error)) {
                    trySend(emptyList())
                }
                return@addSnapshotListener
            }
            val items = snapshot?.documents?.mapNotNull { doc ->
                runCatching {
                    doc.toObject(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.getOrNull()
            }.orEmpty()
            trySend(items)
        }
        awaitClose { registration.remove() }
    }

    fun observeUserProfile(uid: String): Flow<Pair<Boolean, UserProfileDoc?>> = callbackFlow {
        val path = "users/$uid"
        val registration = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    FirestoreErrorHandler.logError(error, OperationType.GET, path)
                    trySend(true to null)
                    return@addSnapshotListener
                }
                val profile = if (snapshot != null && snapshot.exists()) {
                    runCatching {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }.getOrNull()
                } else {
                    null
                }
                trySend(true to profile)
            }
        awaitClose { registration.remove() }
    }

    fun observeChildren(uid: String): Flow<List<ChildProfileDoc>> =
        observeQuery(
            db.collection("users").document(uid).collection("children"),
            "users/$uid/children"
        )

    fun observeProgress(uid: String): Flow<List<ChapterProgressDoc>> =
        observeQuery(
            db.collection("users").document(uid).collection("progress"),
            "users/$uid/progress"
        )

    fun observeQuizAttempts(uid: String): Flow<List<QuizAttemptDoc>> =
        observeQuery(
            db.collection("users").document(uid).collection("quizAttempts"),
            "users/$uid/quizAttempts"
        )

    fun observeSubscriptions(uid: String): Flow<List<SubscriptionDoc>> =
        observeQuery(
            db.collection("users").document(uid).collection("subscriptions"),
            "users/$uid/subscriptions"
        )

    fun observeActiveEducationLevels(): Flow<List<EducationLevelDoc>> =
        observeQuery(
            db.collection("educationLevels").whereEqualTo("active", true),
            "educationLevels"
        )

    fun observeActiveGrades(): Flow<List<GradeDoc>> =
        observeQuery(
            db.collection("grades").whereEqualTo("active", true),
            "grades"
        )

    fun observeActiveSubjects(): Flow<List<SubjectDoc>> =
        observeQuery(
            db.collection("subjects").whereEqualTo("active", true),
            "subjects"
        )

    fun observePublishedChapters(): Flow<List<ChapterDoc>> =
        observeQuery(
            db.collection("chapters").whereEqualTo("published", true),
            "chapters"
        )

    fun observePublishedQuizQuestions(): Flow<List<QuizQuestionDoc>> =
        observeQuery(
            db.collection("quizQuestions").whereEqualTo("published", true),
            "quizQuestions"
        )

    fun observeVerifiedTeachers(): Flow<List<TeacherProfileDoc>> =
        observeQuery(
            db.collection("teachers").whereEqualTo("verificationStatus", "VERIFIED"),
            "teachers"
        )

    fun observeOpenClassSessions(): Flow<List<ClassSessionDoc>> =
        observeQuery(
            db.collection("classSessions").whereEqualTo("status", "OPEN"),
            "classSessions"
        )

    fun observeParentBookings(uid: String): Flow<List<BookingDoc>> =
        observeQuery(
            db.collection("bookings").whereEqualTo("parentId", uid),
            "bookings"
        )

    fun observeActiveVouchers(): Flow<List<VoucherDoc>> =
        observeQuery(
            db.collection("vouchers").whereEqualTo("active", true),
            "vouchers"
        )

    fun observeParentInvoices(uid: String): Flow<List<InvoiceDoc>> =
        observeQuery(
            db.collection("invoices").whereEqualTo("parentId", uid),
            "invoices"
        )

    fun observeParentRefundRequests(uid: String): Flow<List<RefundRequestDoc>> =
        observeQuery(
            db.collection("refundRequests").whereEqualTo("parentId", uid),
            "refundRequests"
        )

    fun observeActiveFaqs(): Flow<List<FaqItemDoc>> =
        observeQuery(
            db.collection("faqs").whereEqualTo("active", true),
            "faqs"
        )

    fun observeMySafetyReports(uid: String): Flow<List<SafetyReportDoc>> =
        observeQuery(
            db.collection("safetyReports").whereEqualTo("reporterUserId", uid),
            "safetyReports"
        )

    fun observeSupportContacts(): Flow<SupportContactsDoc> = callbackFlow {
        val path = "appSettings/supportContacts"
        val registration = db.collection("appSettings").document("supportContacts")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    FirestoreErrorHandler.logError(error, OperationType.GET, path)
                    trySend(SupportContactsDoc())
                    return@addSnapshotListener
                }
                val doc = if (snapshot != null && snapshot.exists()) {
                    runCatching {
                        snapshot.toObject(
                            SupportContactsDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }.getOrNull() ?: SupportContactsDoc()
                } else {
                    SupportContactsDoc()
                }
                trySend(doc)
            }
        awaitClose { registration.remove() }
    }

    fun observeCommunityPosts(): Flow<List<CommunityPostDoc>> =
        observeQuery(
            db.collection("communityPosts"),
            "communityPosts"
        )

    fun observePostComments(postId: String): Flow<List<CommunityCommentDoc>> =
        observeQuery(
            db.collection("communityPosts").document(postId).collection("comments"),
            "communityPosts/$postId/comments"
        )

    fun observeActiveAssignments(): Flow<List<AssignmentDoc>> =
        observeQuery(
            db.collection("assignments").whereEqualTo("active", true),
            "assignments"
        )

    fun observePublishedTryoutExams(): Flow<List<TryoutExamDoc>> =
        observeQuery(
            db.collection("tryoutExams").whereEqualTo("published", true),
            "tryoutExams"
        )

    fun observePublishedTryoutQuestions(): Flow<List<TryoutQuestionDoc>> =
        observeQuery(
            db.collection("tryoutQuestions").whereEqualTo("published", true),
            "tryoutQuestions"
        )

    fun observeTryoutAttempts(uid: String): Flow<List<TryoutAttemptDoc>> =
        observeQuery(
            db.collection("users").document(uid).collection("tryoutAttempts"),
            "users/$uid/tryoutAttempts"
        )

    // -------------------------------------------------------------------------
    // Parent Account & Onboarding
    // -------------------------------------------------------------------------
    suspend fun createParentProfile(
        uid: String,
        email: String,
        fullName: String,
        phone: String,
        timezone: String,
        parentPin: String,
        defaultPrivateRecordingConsent: Boolean
    ): Result<Unit> = runCatching {
        val path = "users/$uid"
        val payload = mapOf(
            "userId" to uid,
            "role" to "PARENT",
            "fullName" to fullName.trim(),
            "email" to email.trim(),
            "phone" to phone.trim(),
            "timezone" to timezone,
            "parentPin" to parentPin,
            "pdpAccepted" to true,
            "pdpAcceptedAt" to FieldValue.serverTimestamp(),
            "termsVersion" to LegalDocumentsContent.TERMS_VERSION,
            "privacyVersion" to LegalDocumentsContent.PRIVACY_VERSION,
            "defaultPrivateRecordingConsent" to defaultPrivateRecordingConsent,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        try {
            db.collection("users").document(uid).set(payload).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.CREATE, path)
            throw e
        }
    }

    suspend fun updateParentSettings(
        uid: String,
        fullName: String,
        phone: String,
        timezone: String,
        parentPin: String,
        defaultPrivateRecordingConsent: Boolean
    ): Result<Unit> = runCatching {
        val path = "users/$uid"
        val payload = mapOf(
            "fullName" to fullName.trim(),
            "phone" to phone.trim(),
            "timezone" to timezone,
            "parentPin" to parentPin,
            "defaultPrivateRecordingConsent" to defaultPrivateRecordingConsent,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            db.collection("users").document(uid).update(payload).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.UPDATE, path)
            throw e
        }
    }

    // -------------------------------------------------------------------------
    // Child Profile CRUD & Study Time Limit
    // -------------------------------------------------------------------------
    suspend fun createChildProfile(
        uid: String,
        nickname: String,
        gradeId: String,
        avatarKey: String,
        dailyLimitMinutes: Int,
        allowPrivateRecording: Boolean
    ): Result<String> = runCatching {
        val childId = "child_${UUID.randomUUID().toString().take(12)}"
        val path = "users/$uid/children/$childId"
        val payload = mapOf(
            "parentId" to uid,
            "nickname" to nickname.trim(),
            "gradeId" to gradeId,
            "avatarKey" to avatarKey,
            "dailyLimitMinutes" to dailyLimitMinutes.coerceIn(15, 180),
            "dailyUsedMinutes" to 0,
            "lastStudyDateIso" to todayDateIso(),
            "allowPrivateRecording" to allowPrivateRecording,
            "totalStars" to 0,
            "badgesCount" to 0,
            "active" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            db.collection("users").document(uid)
                .collection("children").document(childId)
                .set(payload)
                .await()
            childId
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.CREATE, path)
            throw e
        }
    }

    suspend fun updateChildProfile(
        uid: String,
        childId: String,
        nickname: String,
        gradeId: String,
        avatarKey: String,
        dailyLimitMinutes: Int,
        allowPrivateRecording: Boolean
    ): Result<Unit> = runCatching {
        val path = "users/$uid/children/$childId"
        val payload = mapOf(
            "nickname" to nickname.trim(),
            "gradeId" to gradeId,
            "avatarKey" to avatarKey,
            "dailyLimitMinutes" to dailyLimitMinutes.coerceIn(15, 180),
            "allowPrivateRecording" to allowPrivateRecording,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            db.collection("users").document(uid)
                .collection("children").document(childId)
                .update(payload)
                .await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.UPDATE, path)
            throw e
        }
    }

    suspend fun deleteChildProfile(uid: String, childId: String): Result<Unit> = runCatching {
        val path = "users/$uid/children/$childId"
        try {
            db.collection("users").document(uid)
                .collection("children").document(childId)
                .delete()
                .await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.DELETE, path)
            throw e
        }
    }

    suspend fun revokeAllPrivateRecordingConsents(uid: String, children: List<ChildProfileDoc>): Result<Unit> = runCatching {
        val batch = db.batch()
        batch.update(
            db.collection("users").document(uid),
            mapOf(
                "defaultPrivateRecordingConsent" to false,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        children.forEach { child ->
            if (child.allowPrivateRecording) {
                batch.update(
                    db.collection("users").document(uid).collection("children").document(child.id),
                    mapOf(
                        "allowPrivateRecording" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }
        try {
            batch.commit().await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.WRITE, "users/$uid")
            throw e
        }
    }

    suspend fun updateChildStudyUsage(
        uid: String,
        child: ChildProfileDoc,
        addMinutes: Int
    ): Result<Unit> = runCatching {
        val today = todayDateIso()
        val baseUsed = if (child.lastStudyDateIso == today) child.dailyUsedMinutes else 0
        val nextUsed = (baseUsed + addMinutes).coerceIn(0, 180)
        val path = "users/$uid/children/${child.id}"
        try {
            db.collection("users").document(uid)
                .collection("children").document(child.id)
                .update(
                    mapOf(
                        "dailyUsedMinutes" to nextUsed,
                        "lastStudyDateIso" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.UPDATE, path)
            throw e
        }
    }

    suspend fun resetChildDailyStudyUsage(uid: String, childId: String): Result<Unit> = runCatching {
        val path = "users/$uid/children/$childId"
        try {
            db.collection("users").document(uid)
                .collection("children").document(childId)
                .update(
                    mapOf(
                        "dailyUsedMinutes" to 0,
                        "lastStudyDateIso" to todayDateIso(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.UPDATE, path)
            throw e
        }
    }

    // -------------------------------------------------------------------------
    // Self-Paced Learning Progress & Quizzes
    // -------------------------------------------------------------------------
    suspend fun saveChapterProgressAndStars(
        uid: String,
        child: ChildProfileDoc,
        chapterId: String,
        existingProgress: ChapterProgressDoc?,
        allChildProgress: List<ChapterProgressDoc>,
        videoWatchedSec: Int? = null,
        markVideoCompleted: Boolean = false,
        markSummaryRead: Boolean = false,
        quizScorePercent: Int? = null,
        quizCorrectCount: Int? = null,
        quizTotalQuestions: Int? = null
    ): Result<Int> = runCatching {
        val progressId = "${child.id}_${chapterId}"
        val prevVideoDone = existingProgress?.videoCompleted ?: false
        val prevSummaryDone = existingProgress?.summaryRead ?: false
        val prevQuizDone = existingProgress?.quizCompleted ?: false
        val prevBestScore = existingProgress?.bestQuizScore ?: 0
        val prevStars = existingProgress?.starsEarned ?: 0

        val nextVideoSec = maxOf(existingProgress?.videoWatchedSec ?: 0, videoWatchedSec ?: 0)
        val nextVideoDone = prevVideoDone || markVideoCompleted
        val nextSummaryDone = prevSummaryDone || markSummaryRead
        val nextQuizDone = prevQuizDone || (quizScorePercent != null)
        val nextBestScore = maxOf(prevBestScore, quizScorePercent ?: 0)

        var addedStars = 0
        if (!prevVideoDone && nextVideoDone) addedStars += 20
        if (!prevSummaryDone && nextSummaryDone) addedStars += 15
        if (quizScorePercent != null) {
            val quizReward = when {
                quizScorePercent >= 100 -> 40
                quizScorePercent >= 80 -> 30
                quizScorePercent >= 60 -> 20
                else -> 10
            }
            if (!prevQuizDone) {
                addedStars += quizReward
            } else if (quizScorePercent > prevBestScore) {
                addedStars += 10
            }
        }

        val updatedProgress = ChapterProgressDoc(
            id = progressId,
            childId = child.id,
            chapterId = chapterId,
            videoWatchedSec = nextVideoSec,
            videoCompleted = nextVideoDone,
            summaryRead = nextSummaryDone,
            quizCompleted = nextQuizDone,
            bestQuizScore = nextBestScore,
            starsEarned = prevStars + addedStars
        )

        val mergedList = allChildProgress.filterNot { it.id == progressId } + updatedProgress
        val newTotalStars = (child.totalStars + addedStars).coerceAtMost(1_000_000)
        val unlockedBadges = IcourseDomainRules.evaluateBadges(mergedList, newTotalStars).count { it.unlocked }

        val batch = db.batch()
        val progressRef = db.collection("users").document(uid).collection("progress").document(progressId)
        batch.set(
            progressRef,
            mapOf(
                "childId" to child.id,
                "chapterId" to chapterId,
                "videoWatchedSec" to nextVideoSec,
                "videoCompleted" to nextVideoDone,
                "summaryRead" to nextSummaryDone,
                "quizCompleted" to nextQuizDone,
                "bestQuizScore" to nextBestScore,
                "starsEarned" to (prevStars + addedStars),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        if (quizScorePercent != null && quizCorrectCount != null && quizTotalQuestions != null && quizTotalQuestions >= 1) {
            val attemptId = "att_${UUID.randomUUID().toString().take(12)}"
            val attemptRef = db.collection("users").document(uid).collection("quizAttempts").document(attemptId)
            batch.set(
                attemptRef,
                mapOf(
                    "childId" to child.id,
                    "chapterId" to chapterId,
                    "scorePercent" to quizScorePercent.coerceIn(0, 100),
                    "correctCount" to quizCorrectCount.coerceIn(0, 100),
                    "totalQuestions" to quizTotalQuestions.coerceIn(1, 100),
                    "starsEarned" to addedStars.coerceIn(0, 1000),
                    "completedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        val childRef = db.collection("users").document(uid).collection("children").document(child.id)
        batch.update(
            childRef,
            mapOf(
                "totalStars" to newTotalStars,
                "badgesCount" to unlockedBadges,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        try {
            batch.commit().await()
            addedStars
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.WRITE, "users/$uid/progress/$progressId")
            throw e
        }
    }

    // -------------------------------------------------------------------------
    // Subscriptions & Invoices
    // -------------------------------------------------------------------------
    suspend fun purchaseSubscription(
        uid: String,
        child: ChildProfileDoc,
        plan: SubscriptionPlanOption,
        voucher: VoucherDoc?
    ): Result<String> = runCatching {
        val now = System.currentTimeMillis()
        val endMs = now + plan.durationDays.toLong() * 24L * 60L * 60L * 1000L
        val discount = IcourseDomainRules.calculateVoucherDiscount(plan.priceIdr, voucher)
        val total = (plan.priceIdr - discount).coerceAtLeast(0)
        val subId = "sub_${UUID.randomUUID().toString().take(12)}"
        val invoiceId = "inv_${UUID.randomUUID().toString().take(12)}"
        val invoiceNumber = "INV-SUB-${(now / 1000L).toString().takeLast(6)}"

        val batch = db.batch()
        val subRef = db.collection("users").document(uid).collection("subscriptions").document(subId)
        batch.set(
            subRef,
            mapOf(
                "parentId" to uid,
                "childId" to child.id,
                "planId" to plan.planId,
                "planName" to plan.planName,
                "status" to "ACTIVE",
                "priceIdr" to total,
                "paymentChannel" to "PLAY_BILLING",
                "startEpochMs" to now,
                "endEpochMs" to endMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        val invoiceRef = db.collection("invoices").document(invoiceId)
        batch.set(
            invoiceRef,
            mapOf(
                "invoiceNumber" to invoiceNumber,
                "parentId" to uid,
                "referenceType" to "SUBSCRIPTION",
                "referenceId" to subId,
                "itemTitle" to "${plan.planName} (${child.nickname})",
                "paymentGateway" to "PLAY_BILLING",
                "subtotalIdr" to plan.priceIdr,
                "voucherCode" to voucher?.code,
                "discountIdr" to discount,
                "totalIdr" to total,
                "status" to "PAID",
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
        )

        try {
            batch.commit().await()
            invoiceNumber
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.WRITE, "users/$uid/subscriptions/$subId")
            throw e
        }
    }

    suspend fun cancelSubscription(uid: String, subId: String): Result<Unit> = runCatching {
        val path = "users/$uid/subscriptions/$subId"
        try {
            db.collection("users").document(uid)
                .collection("subscriptions").document(subId)
                .update(
                    mapOf(
                        "status" to "CANCELLED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.UPDATE, path)
            throw e
        }
    }

    // -------------------------------------------------------------------------
    // Live Class Booking (15-min Hold, Conflict Guard, Payment, Cancel/Review)
    // -------------------------------------------------------------------------
    suspend fun holdLiveClassSlot(
        uid: String,
        child: ChildProfileDoc,
        session: ClassSessionDoc,
        recordingConsent: Boolean
    ): Result<String> = runCatching {
        val bookingId = "bk_${UUID.randomUUID().toString().take(12)}"
        val sessionRef = db.collection("classSessions").document(session.id)
        val bookingRef = db.collection("bookings").document(bookingId)
        val holdExpiresAt = System.currentTimeMillis() + IcourseDomainRules.HOLD_DURATION_MS

        try {
            db.runTransaction { tx ->
                val snap = tx.get(sessionRef)
                val status = snap.getString("status") ?: "CANCELLED"
                val maxQuota = (snap.getLong("maxQuota") ?: 1L).toInt()
                val bookedCount = (snap.getLong("bookedCount") ?: 0L).toInt()
                if (status != "OPEN" || bookedCount >= maxQuota) {
                    throw IllegalStateException("Kuota kelas ini baru saja penuh. Silakan pilih jadwal lain.")
                }
                val nextBooked = bookedCount + 1
                val nextStatus = if (nextBooked >= maxQuota) "FULL" else "OPEN"
                tx.update(sessionRef, mapOf("bookedCount" to nextBooked, "status" to nextStatus))

                tx.set(
                    bookingRef,
                    mapOf(
                        "sessionId" to session.id,
                        "sessionTitle" to session.title,
                        "parentId" to uid,
                        "childId" to child.id,
                        "childNickname" to child.nickname,
                        "teacherId" to session.teacherId,
                        "teacherName" to session.teacherName,
                        "startEpochMs" to session.startEpochMs,
                        "priceIdr" to session.priceIdr,
                        "deliveryMode" to session.deliveryMode.ifBlank { "ONLINE" },
                        "locationName" to session.locationName,
                        "locationAddress" to session.locationAddress,
                        "mapUrl" to session.mapUrl,
                        "meetingProvider" to session.meetingProvider,
                        "meetingUrl" to session.meetingUrl,
                        "status" to "HELD",
                        "holdExpiresAtMs" to holdExpiresAt,
                        "recordingConsent" to recordingConsent,
                        "reminderH1Scheduled" to true,
                        "reminder1hScheduled" to true,
                        "attendanceStatus" to "PENDING",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            bookingId
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.WRITE, "bookings/$bookingId")
            throw e
        }
    }

    suspend fun confirmHeldBookingPayment(
        uid: String,
        booking: BookingDoc,
        paymentGateway: String,
        voucher: VoucherDoc?
    ): Result<String> = runCatching {
        val now = System.currentTimeMillis()
        if (booking.holdExpiresAtMs != null && now > booking.holdExpiresAtMs) {
            releaseOrCancelBooking(uid, booking, requestRefund = false)
            throw IllegalStateException("Waktu tahan slot 15 menit telah habis. Silakan pilih slot kelas lagi.")
        }

        val discount = IcourseDomainRules.calculateVoucherDiscount(booking.priceIdr, voucher)
        val total = (booking.priceIdr - discount).coerceAtLeast(0)
        val invoiceId = "inv_${UUID.randomUUID().toString().take(12)}"
        val invoiceNumber = "INV-CLS-${(now / 1000L).toString().takeLast(6)}"

        val batch = db.batch()
        batch.update(
            db.collection("bookings").document(booking.id),
            mapOf(
                "status" to "CONFIRMED",
                "holdExpiresAtMs" to null,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("invoices").document(invoiceId),
            mapOf(
                "invoiceNumber" to invoiceNumber,
                "parentId" to uid,
                "referenceType" to "BOOKING",
                "referenceId" to booking.id,
                "itemTitle" to "${booking.sessionTitle} (${booking.childNickname})",
                "paymentGateway" to paymentGateway,
                "subtotalIdr" to booking.priceIdr,
                "voucherCode" to voucher?.code,
                "discountIdr" to discount,
                "totalIdr" to total,
                "status" to "PAID",
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
        )

        try {
            batch.commit().await()
            invoiceNumber
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.WRITE, "bookings/${booking.id}")
            throw e
        }
    }

    suspend fun releaseOrCancelBooking(
        uid: String,
        booking: BookingDoc,
        requestRefund: Boolean,
        matchingInvoiceId: String? = null,
        refundReasonDetail: String = "Pembatalan kelas oleh orang tua sesuai ketentuan H-24 jam."
    ): Result<Unit> = runCatching {
        val sessionRef = db.collection("classSessions").document(booking.sessionId)
        val bookingRef = db.collection("bookings").document(booking.id)
        try {
            db.runTransaction { tx ->
                val sessionSnap = tx.get(sessionRef)
                if (sessionSnap.exists()) {
                    val bookedCount = (sessionSnap.getLong("bookedCount") ?: 0L).toInt()
                    val status = sessionSnap.getString("status") ?: "OPEN"
                    if (bookedCount > 0 && status in listOf("OPEN", "FULL")) {
                        tx.update(
                            sessionRef,
                            mapOf(
                                "bookedCount" to (bookedCount - 1),
                                "status" to "OPEN"
                            )
                        )
                    }
                }
                tx.update(
                    bookingRef,
                    mapOf(
                        "status" to "CANCELLED",
                        "holdExpiresAtMs" to null,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            if (requestRefund && !matchingInvoiceId.isNullOrBlank()) {
                val refundId = "ref_${UUID.randomUUID().toString().take(12)}"
                val reasonType = if (booking.attendanceStatus == "GURU_BERHALANGAN") {
                    "GURU_TIDAK_HADIR"
                } else {
                    "BATAL_H24"
                }
                db.collection("refundRequests").document(refundId).set(
                    mapOf(
                        "invoiceId" to matchingInvoiceId,
                        "parentId" to uid,
                        "reasonType" to reasonType,
                        "reasonDetail" to refundReasonDetail.trim(),
                        "refundAmountIdr" to booking.priceIdr,
                        "status" to "MENUNGGU",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.WRITE, "bookings/${booking.id}")
            throw e
        }
    }

    suspend fun updateBookingReminders(
        bookingId: String,
        reminderH1: Boolean,
        reminder1h: Boolean
    ): Result<Unit> = runCatching {
        val path = "bookings/$bookingId"
        try {
            db.collection("bookings").document(bookingId)
                .update(
                    mapOf(
                        "reminderH1Scheduled" to reminderH1,
                        "reminder1hScheduled" to reminder1h,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.UPDATE, path)
            throw e
        }
    }

    suspend fun submitTeacherRating(
        bookingId: String,
        rating: Int,
        review: String
    ): Result<Unit> = runCatching {
        val path = "bookings/$bookingId"
        try {
            db.collection("bookings").document(bookingId)
                .update(
                    mapOf(
                        "parentRating" to rating.coerceIn(1, 5),
                        "parentReview" to review.trim().take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.UPDATE, path)
            throw e
        }
    }

    // -------------------------------------------------------------------------
    // Safety Reports
    // -------------------------------------------------------------------------
    suspend fun submitSafetyReport(
        uid: String,
        reporterEmail: String,
        category: String,
        description: String
    ): Result<String> = runCatching {
        val reportId = "rep_${UUID.randomUUID().toString().take(12)}"
        val path = "safetyReports/$reportId"
        try {
            db.collection("safetyReports").document(reportId).set(
                mapOf(
                    "reporterUserId" to uid,
                    "reporterEmail" to reporterEmail,
                    "category" to category,
                    "description" to description.trim(),
                    "status" to "BARU",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            reportId
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.CREATE, path)
            throw e
        }
    }

    // -------------------------------------------------------------------------
    // Komunitas iCourse (Forum Orang Tua & Pengumuman)
    // -------------------------------------------------------------------------
    private suspend fun resolveCommunityAuthorRole(uid: String): String {
        val isAdmin = runCatching {
            db.collection("admins").document(uid).get().await().exists()
        }.getOrDefault(false)
        if (isAdmin) return "ADMIN"

        val isTeacher = runCatching {
            db.collection("teachers").document(uid).get().await()
                .getString("verificationStatus") == "VERIFIED"
        }.getOrDefault(false)
        return if (isTeacher) "TEACHER" else "PARENT"
    }

    suspend fun createCommunityPost(
        uid: String,
        authorName: String,
        category: String,
        title: String,
        content: String
    ): Result<String> = runCatching {
        val postId = "post_${UUID.randomUUID().toString().take(12)}"
        val path = "communityPosts/$postId"
        val resolvedRole = resolveCommunityAuthorRole(uid)
        val safeCategory = if (resolvedRole == "PARENT") "DISKUSI" else category
        try {
            db.collection("communityPosts").document(postId).set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Orang Tua iCourse" },
                    "authorRole" to resolvedRole,
                    "category" to safeCategory,
                    "title" to title.trim(),
                    "content" to content.trim(),
                    "pinned" to false,
                    "likesCount" to 0,
                    "commentsCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            postId
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.CREATE, path)
            throw e
        }
    }

    suspend fun addCommunityComment(
        postId: String,
        uid: String,
        authorName: String,
        body: String
    ): Result<Unit> = runCatching {
        val commentId = "cmt_${UUID.randomUUID().toString().take(12)}"
        val path = "communityPosts/$postId/comments/$commentId"
        val resolvedRole = resolveCommunityAuthorRole(uid)
        val batch = db.batch()
        val commentRef = db.collection("communityPosts").document(postId)
            .collection("comments").document(commentId)
        val postRef = db.collection("communityPosts").document(postId)

        batch.set(
            commentRef,
            mapOf(
                "postId" to postId,
                "authorId" to uid,
                "authorName" to authorName.trim().ifBlank { "Orang Tua iCourse" },
                "authorRole" to resolvedRole,
                "body" to body.trim(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            postRef,
            mapOf(
                "commentsCount" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        try {
            batch.commit().await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.WRITE, path)
            throw e
        }
    }

    suspend fun likeCommunityPost(postId: String): Result<Unit> = runCatching {
        val path = "communityPosts/$postId"
        try {
            db.collection("communityPosts").document(postId)
                .update(
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.UPDATE, path)
            throw e
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> = runCatching {
        val path = "communityPosts/$postId"
        try {
            db.collection("communityPosts").document(postId).delete().await()
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.DELETE, path)
            throw e
        }
    }

    // -------------------------------------------------------------------------
    // Tryout Ujian Sekolah
    // -------------------------------------------------------------------------
    suspend fun submitTryoutAttempt(
        uid: String,
        child: ChildProfileDoc,
        exam: TryoutExamDoc,
        correctCount: Int,
        totalQuestions: Int,
        allChildProgress: List<ChapterProgressDoc>
    ): Result<TryoutAttemptDoc> = runCatching {
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val safeCorrect = correctCount.coerceIn(0, safeTotal)
        val scorePercent = ((safeCorrect * 100) / safeTotal).coerceIn(0, 100)
        val passed = scorePercent >= exam.passingScore
        val addedStars = when {
            scorePercent >= 90 -> 50
            passed -> 35
            else -> 15
        }
        val attemptId = "try_${UUID.randomUUID().toString().take(12)}"
        val path = "users/$uid/tryoutAttempts/$attemptId"
        val newTotalStars = (child.totalStars + addedStars).coerceAtMost(1_000_000)
        val unlockedBadges = IcourseDomainRules.evaluateBadges(allChildProgress, newTotalStars).count { it.unlocked }

        val batch = db.batch()
        val attemptRef = db.collection("users").document(uid).collection("tryoutAttempts").document(attemptId)
        batch.set(
            attemptRef,
            mapOf(
                "childId" to child.id,
                "examId" to exam.id,
                "examTitle" to exam.title,
                "scorePercent" to scorePercent,
                "correctCount" to safeCorrect,
                "totalQuestions" to safeTotal,
                "passed" to passed,
                "starsEarned" to addedStars,
                "completedAt" to FieldValue.serverTimestamp()
            )
        )
        val childRef = db.collection("users").document(uid).collection("children").document(child.id)
        batch.update(
            childRef,
            mapOf(
                "totalStars" to newTotalStars,
                "badgesCount" to unlockedBadges,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        try {
            batch.commit().await()
            TryoutAttemptDoc(
                id = attemptId,
                childId = child.id,
                examId = exam.id,
                examTitle = exam.title,
                scorePercent = scorePercent,
                correctCount = safeCorrect,
                totalQuestions = safeTotal,
                passed = passed,
                starsEarned = addedStars
            )
        } catch (e: Exception) {
            FirestoreErrorHandler.logError(e, OperationType.WRITE, path)
            throw e
        }
    }
}
