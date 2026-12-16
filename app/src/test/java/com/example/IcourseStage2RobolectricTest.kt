package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.IcourseDatabase
import com.example.data.repository.IcourseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IcourseStage2RobolectricTest {

    private lateinit var database: IcourseDatabase
    private lateinit var repository: IcourseRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = IcourseDatabase.createInMemory(context)
        repository = IcourseRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `stage 2 seed populates 18 chapters, 54 quiz questions, and 6 badges`() = runTest {
        repository.ensureSeeded()

        val chapters = repository.observePublishedChapters().first()
        val questions = repository.observeAllQuizQuestions().first()
        val badges = repository.observeBadgeDefinitions().first()

        assertEquals(18, chapters.size)
        assertEquals(9, chapters.count { it.isFreePreview })
        assertEquals(9, chapters.count { !it.isFreePreview })
        assertEquals(54, questions.size)
        assertEquals(6, badges.size)
    }

    @Test
    fun `video completion and summary reading award stars once and unlock badges`() = runTest {
        repository.ensureSeeded()

        val child = repository.saveChildProfile(
            existingId = null,
            nickname = "Dika",
            gradeId = "SD_5",
            avatarKey = "roket",
            dailyLimitMinutes = 60,
            allowPrivateRecording = true
        ).getOrThrow()

        // Complete video first time -> +15 stars, +5 min, unlocks badge_first_video
        val videoOutcome1 = repository.recordVideoProgress(child.id, "ch_sd5_mtk_1", 510, completed = true)
        assertEquals(15, videoOutcome1.starsAwarded)
        assertEquals(5, videoOutcome1.minutesLogged)
        assertTrue(videoOutcome1.newlyUnlockedBadges.any { it.id == "badge_first_video" })

        // Re-watching completed video should not duplicate stars
        val videoOutcome2 = repository.recordVideoProgress(child.id, "ch_sd5_mtk_1", 510, completed = true)
        assertEquals(0, videoOutcome2.starsAwarded)

        // Mark summary read -> +10 stars, +3 min, unlocks badge_first_summary
        val summaryOutcome1 = repository.markSummaryRead(child.id, "ch_sd5_mtk_1")
        assertEquals(10, summaryOutcome1.starsAwarded)
        assertTrue(summaryOutcome1.newlyUnlockedBadges.any { it.id == "badge_first_summary" })

        val updatedChild = repository.observeChildren().first().first { it.id == child.id }
        assertEquals(25, updatedChild.totalStars)
        assertEquals(8, updatedChild.dailyUsedMinutes)
        assertEquals(2, updatedChild.badgesCount)
    }

    @Test
    fun `quiz submission calculates score, saves attempt, retains best score, and unlocks perfect badge`() = runTest {
        repository.ensureSeeded()

        val child = repository.saveChildProfile(
            existingId = null,
            nickname = "Nisa",
            gradeId = "SD_4",
            avatarKey = "bintang",
            dailyLimitMinutes = 60,
            allowPrivateRecording = true
        ).getOrThrow()

        val chapterQuestions = repository.observeAllQuizQuestions().first()
            .filter { it.chapterId == "ch_sd4_mtk_1" }
            .sortedBy { it.orderIndex }
        assertEquals(3, chapterQuestions.size)

        // Attempt 1: 2 of 3 correct (66%)
        val partialAnswers = mapOf(
            chapterQuestions[0].id to chapterQuestions[0].correctIndex,
            chapterQuestions[1].id to chapterQuestions[1].correctIndex,
            chapterQuestions[2].id to ((chapterQuestions[2].correctIndex + 1) % 4)
        )
        val outcome1 = repository.submitQuizAttempt(child.id, "ch_sd4_mtk_1", partialAnswers).getOrThrow()
        assertEquals(2, outcome1.attempt.correctCount)
        assertEquals(66, outcome1.attempt.scorePercent)
        assertEquals(20, outcome1.attempt.starsEarned) // 10 + (2 * 5)
        assertTrue(outcome1.newlyUnlockedBadges.any { it.id == "badge_first_quiz" })
        assertFalse(outcome1.newlyUnlockedBadges.any { it.id == "badge_perfect_score" })

        // Attempt 2: 3 of 3 correct (100%) -> new best score bonus +5 stars + unlocks perfect badge
        val perfectAnswers = chapterQuestions.associate { it.id to it.correctIndex }
        val outcome2 = repository.submitQuizAttempt(child.id, "ch_sd4_mtk_1", perfectAnswers).getOrThrow()
        assertEquals(3, outcome2.attempt.correctCount)
        assertEquals(100, outcome2.attempt.scorePercent)
        assertEquals(5, outcome2.attempt.starsEarned)
        assertTrue(outcome2.isNewBestScore)
        assertTrue(outcome2.newlyUnlockedBadges.any { it.id == "badge_perfect_score" })

        val progress = repository.observeAllChapterProgress().first()
            .first { it.childId == child.id && it.chapterId == "ch_sd4_mtk_1" }
        assertTrue(progress.quizCompleted)
        assertEquals(100, progress.bestQuizScore)
        assertEquals(2, progress.quizAttemptsCount)
    }

    @Test
    fun `voucher validation, subscription purchase, upgrade, and cancellation work accurately`() = runTest {
        repository.ensureSeeded()

        // Validate percentage voucher BELAJAR20 on BULANAN (79000 -> 20% = 15800)
        val pctValidation = repository.validateVoucher("belajar20", 79000).getOrThrow()
        assertEquals(15800, pctValidation.discountIdr)
        assertEquals(63200, pctValidation.finalPriceIdr)

        // HEMAT25K requires minTransactionIdr 100000 -> fails on BULANAN (79000)
        val fixedTooLow = repository.validateVoucher("HEMAT25K", 79000)
        assertTrue(fixedTooLow.isFailure)

        // HEMAT25K succeeds on SEMESTER (399000 -> 374000)
        val fixedValid = repository.validateVoucher("HEMAT25K", 399000).getOrThrow()
        assertEquals(25000, fixedValid.discountIdr)
        assertEquals(374000, fixedValid.finalPriceIdr)

        // Alya initially has no active subscription
        val subsBefore = repository.observeParentSubscriptions().first()
            .filter { it.childId == "child_alya" && it.status == "ACTIVE" }
        assertTrue(subsBefore.isEmpty())

        // Purchase BULANAN for Alya with BELAJAR20
        val monthlySub = repository.activateSubscription("child_alya", "BULANAN", "BELAJAR20").getOrThrow()
        assertEquals("ACTIVE", monthlySub.status)
        assertEquals("BULANAN", monthlySub.planId)
        assertEquals("PLAY_BILLING", monthlySub.paymentChannel)

        // Upgrade Alya to SEMESTER -> previous BULANAN should become CANCELLED
        val semesterSub = repository.activateSubscription("child_alya", "SEMESTER", null).getOrThrow()
        assertEquals("ACTIVE", semesterSub.status)
        assertEquals("SEMESTER", semesterSub.planId)

        val alyaSubs = repository.observeParentSubscriptions().first().filter { it.childId == "child_alya" }
        assertEquals(1, alyaSubs.count { it.status == "ACTIVE" })
        assertEquals(1, alyaSubs.count { it.status == "CANCELLED" })

        // Cancel active SEMESTER subscription
        repository.cancelSubscription(semesterSub.id)
        val activeAfterCancel = repository.observeParentSubscriptions().first()
            .filter { it.childId == "child_alya" && it.status == "ACTIVE" }
        assertTrue(activeAfterCancel.isEmpty())
    }
}
