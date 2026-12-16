package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.legal.LegalDocumentsContent
import com.example.data.legal.SupportContactHelper
import com.example.data.local.IcourseDatabase
import com.example.data.local.SampleDataSeeder
import com.example.data.local.UserRole
import com.example.data.repository.IcourseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.URLDecoder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IcourseStage5RobolectricTest {

    private lateinit var context: Context
    private lateinit var database: IcourseDatabase
    private lateinit var repository: IcourseRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = IcourseDatabase.createInMemory(context)
        repository = IcourseRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `seed populates 12 comprehensive FAQs across categories and admin FAQ CMS works`() = runTest {
        repository.ensureSeeded()

        val faqs = repository.observeFaqItems().first()
        assertEquals(12, faqs.size)
        val categories = faqs.map { it.category }.toSet()
        assertTrue(categories.containsAll(listOf("Privasi & UU PDP", "Keamanan Anak", "Belajar Mandiri", "Kelas Live & Jadwal")))

        val invalid = repository.saveFaqItem(null, "Teknis", "Pend", "Terlalu pendek")
        assertTrue(invalid.isFailure)

        val created = repository.saveFaqItem(
            existingId = null,
            category = "Teknis",
            question = "Bagaimana mengganti kata kunci zona waktu di akun?",
            answer = "Buka tab Akun Orang Tua lalu pilih chip WIB, WITA, atau WIT dan tekan Simpan Data Akun."
        ).getOrThrow()

        assertEquals(13, repository.observeFaqItems().first().size)
        repository.deleteFaqItem(created.id)
        assertEquals(12, repository.observeFaqItems().first().size)
    }

    @Test
    fun `WhatsApp support URI encodes topic, user context, timezone, and ticket code cleanly`() {
        val topic = LegalDocumentsContent.supportTopics.first()
        val uri = SupportContactHelper.buildWhatsAppSupportUri(
            topic = topic,
            userName = "Ibu Nadia Pratama",
            userRole = UserRole.PARENT,
            timezone = "WITA",
            referenceCode = "ICR-2026-AB12"
        )

        assertTrue(uri.startsWith("https://wa.me/${LegalDocumentsContent.CS_WHATSAPP_NUMBER}?text="))
        val encodedQuery = uri.substringAfter("?text=")
        assertFalse(encodedQuery.contains(" "))
        assertFalse(encodedQuery.contains("+"))

        val decoded = URLDecoder.decode(encodedQuery, "UTF-8")
        assertTrue(decoded.contains(topic.label))
        assertTrue(decoded.contains("Ibu Nadia Pratama"))
        assertTrue(decoded.contains("WITA"))
        assertTrue(decoded.contains("ICR-2026-AB12"))
    }

    @Test
    fun `safety report assigns ticket code, auto-priority, teacher reporter identity, and persists admin response note`() = runTest {
        repository.ensureSeeded()

        val parentEmergency = repository.submitSafetyReport(
            reporterRole = UserRole.PARENT,
            category = "KEAMANAN_ANAK",
            description = "Mohon pengecekan segera terkait tautan pertemuan kelas yang tidak biasa.",
            targetReference = "Sesi sess_4"
        ).getOrThrow()
        assertTrue(parentEmergency.ticketCode.startsWith("ICR-2026-"))
        assertEquals("DARURAT", parentEmergency.priority)
        assertEquals(SampleDataSeeder.DEMO_PARENT_ID, parentEmergency.reporterUserId)

        val teacherReport = repository.submitSafetyReport(
            reporterRole = UserRole.TEACHER,
            category = "TEKNIS",
            description = "Audio ruang pertemuan sempat terputus pada menit ke-10 saat mengajar.",
            targetReference = "Sesi sess_1",
            reporterUserId = "user_teacher_dimas"
        ).getOrThrow()
        assertEquals(UserRole.TEACHER.name, teacherReport.reporterRole)
        assertEquals("user_teacher_dimas", teacherReport.reporterUserId)
        assertEquals("NORMAL", teacherReport.priority)
        assertEquals("Sesi sess_1", teacherReport.targetReference)

        val responded = repository.updateSafetyReportStatus(
            reportId = parentEmergency.id,
            newStatus = "SELESAI",
            adminResponseNote = "Tim keamanan telah menindaklanjuti dan memverifikasi tautan aman."
        ).getOrThrow()
        assertEquals("SELESAI", responded.status)
        assertEquals("Tim keamanan telah menindaklanjuti dan memverifikasi tautan aman.", responded.adminResponseNote)
    }

    @Test
    fun `legal documents cover full Terms and UU PDP articles and consent version upgrade preserves recording preference`() = runTest {
        repository.ensureSeeded()

        assertEquals(9, LegalDocumentsContent.termsOfServiceArticles.size)
        assertEquals(10, LegalDocumentsContent.privacyPolicyPdpArticles.size)
        assertTrue(LegalDocumentsContent.childDataMinimizationMatrix.any { it.collected })
        assertTrue(LegalDocumentsContent.childDataMinimizationMatrix.any { !it.collected })

        val privacyFullText = LegalDocumentsContent.privacyPolicyPdpArticles.joinToString("\n") {
            "${it.title}\n${it.summary}\n${it.paragraphs.joinToString("\n")}"
        }
        assertTrue(privacyFullText.contains("27 Tahun 2022"))
        assertTrue(privacyFullText.contains(LegalDocumentsContent.DPO_EMAIL))
        assertTrue(privacyFullText.contains("3×24 jam"))
        assertTrue(privacyFullText.contains("Pasal 25"))
        assertTrue(privacyFullText.contains("Pasal 5"))

        repository.updateDefaultRecordingConsent(false)
        val afterToggle = repository.observeParentConsent().first()
        assertEquals("v1.0-2026", afterToggle?.termsVersion)
        assertFalse(afterToggle?.defaultPrivateRecordingConsent ?: true)

        val upgraded = repository.acknowledgeLatestLegalVersion().getOrThrow()
        assertEquals(LegalDocumentsContent.TERMS_VERSION, upgraded.termsVersion)
        assertEquals(LegalDocumentsContent.PRIVACY_VERSION, upgraded.privacyVersion)
        assertFalse(upgraded.defaultPrivateRecordingConsent)
    }

    @Test
    fun `UU PDP data subject rights export minimal child data, immediately revoke private recording, and support admin child deletion`() = runTest {
        repository.ensureSeeded()

        val exportText = repository.buildParentDataExportSummary()
        assertTrue(exportText.contains("Raka"))
        assertTrue(exportText.contains("Alya"))
        assertTrue(exportText.contains(LegalDocumentsContent.DPO_EMAIL))
        assertTrue(exportText.contains("Minimasi Data"))

        val revokeReq = repository.submitDataPrivacyRequest(
            requestType = "CABUT_PERSETUJUAN_REKAMAN",
            targetChildId = "child_raka",
            notes = "Mohon cabut izin rekaman kelas privat untuk Raka."
        ).getOrThrow()
        assertEquals("SELESAI", revokeReq.status)
        val rakaAfterRevoke = repository.observeChildren().first().first { it.id == "child_raka" }
        assertFalse(rakaAfterRevoke.allowPrivateRecording)

        val deleteReq = repository.submitDataPrivacyRequest(
            requestType = "HAPUS_DATA_ANAK",
            targetChildId = "child_alya",
            notes = "Mohon nonaktifkan dan hapus profil Alya sesuai UU PDP."
        ).getOrThrow()
        assertEquals("DIAJUKAN", deleteReq.status)
        assertTrue(repository.observeChildren().first().any { it.id == "child_alya" })

        val processed = repository.processDataPrivacyRequestByAdmin(
            requestId = deleteReq.id,
            newStatus = "SELESAI",
            responseNote = "Profil Alya telah dinonaktifkan oleh PPDP."
        ).getOrThrow()
        assertEquals("SELESAI", processed.status)
        assertFalse(repository.observeChildren().first().any { it.id == "child_alya" })
    }

    @Test
    fun `chained Room migration from version 1 to version 5 preserves all user, child, booking, and report data`() {
        val dbName = "test_icourse_mig_v1_v5.db"
        context.deleteDatabase(dbName)

        try {
            // Create a version-1 SQLite database manually and populate v1 rows
            val config = SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(
                    object : SupportSQLiteOpenHelper.Callback(1) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            db.execSQL("CREATE TABLE IF NOT EXISTS `users` (`id` TEXT NOT NULL, `role` TEXT NOT NULL, `fullName` TEXT NOT NULL, `email` TEXT NOT NULL, `phone` TEXT NOT NULL, `parentPin` TEXT NOT NULL, `timezone` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `parent_consents` (`parentId` TEXT NOT NULL, `pdpAccepted` INTEGER NOT NULL, `pdpAcceptedAt` INTEGER, `termsVersion` TEXT NOT NULL, `privacyVersion` TEXT NOT NULL, `defaultPrivateRecordingConsent` INTEGER NOT NULL, PRIMARY KEY(`parentId`), FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_parent_consents_parentId` ON `parent_consents` (`parentId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `education_levels` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `grades` (`id` TEXT NOT NULL, `levelId` TEXT NOT NULL, `name` TEXT NOT NULL, `gradeNumber` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`levelId`) REFERENCES `education_levels`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_grades_levelId` ON `grades` (`levelId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `subjects` (`id` TEXT NOT NULL, `levelId` TEXT NOT NULL, `name` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `colorHex` TEXT NOT NULL, `isActive` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`levelId`) REFERENCES `education_levels`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_subjects_levelId` ON `subjects` (`levelId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `child_profiles` (`id` TEXT NOT NULL, `parentId` TEXT NOT NULL, `nickname` TEXT NOT NULL, `gradeId` TEXT NOT NULL, `avatarKey` TEXT NOT NULL, `dailyLimitMinutes` INTEGER NOT NULL, `dailyUsedMinutes` INTEGER NOT NULL, `lastStudyDateIso` TEXT NOT NULL, `allowPrivateRecording` INTEGER NOT NULL, `totalStars` INTEGER NOT NULL, `badgesCount` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`gradeId`) REFERENCES `grades`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_child_profiles_parentId` ON `child_profiles` (`parentId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_child_profiles_gradeId` ON `child_profiles` (`gradeId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `chapters` (`id` TEXT NOT NULL, `gradeId` TEXT NOT NULL, `subjectId` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `videoStreamId` TEXT NOT NULL, `videoDurationSec` INTEGER NOT NULL, `summaryContent` TEXT NOT NULL, `isPublished` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`gradeId`) REFERENCES `grades`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_chapters_gradeId` ON `chapters` (`gradeId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_chapters_subjectId` ON `chapters` (`subjectId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `quiz_questions` (`id` TEXT NOT NULL, `chapterId` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, `questionText` TEXT NOT NULL, `optionA` TEXT NOT NULL, `optionB` TEXT NOT NULL, `optionC` TEXT NOT NULL, `optionD` TEXT NOT NULL, `correctIndex` INTEGER NOT NULL, `explanationText` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`chapterId`) REFERENCES `chapters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_questions_chapterId` ON `quiz_questions` (`chapterId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `teacher_profiles` (`id` TEXT NOT NULL, `userId` TEXT NOT NULL, `displayName` TEXT NOT NULL, `verificationStatus` TEXT NOT NULL, `idCardVerified` INTEGER NOT NULL, `backgroundCheckVerified` INTEGER NOT NULL, `educationSummary` TEXT NOT NULL, `bio` TEXT NOT NULL, `specialtySubjects` TEXT NOT NULL, `hourlyRateIdr` INTEGER NOT NULL, `ratingAvg` REAL NOT NULL, `ratingCount` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`userId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_teacher_profiles_userId` ON `teacher_profiles` (`userId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `class_types` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `maxStudents` INTEGER NOT NULL, `durationMinutes` INTEGER NOT NULL, `basePriceIdr` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `class_sessions` (`id` TEXT NOT NULL, `classTypeId` TEXT NOT NULL, `gradeId` TEXT NOT NULL, `subjectId` TEXT NOT NULL, `teacherId` TEXT NOT NULL, `title` TEXT NOT NULL, `startEpochMs` INTEGER NOT NULL, `endEpochMs` INTEGER NOT NULL, `maxQuota` INTEGER NOT NULL, `bookedCount` INTEGER NOT NULL, `priceIdr` INTEGER NOT NULL, `meetingProvider` TEXT NOT NULL, `meetingUrl` TEXT NOT NULL, `status` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`classTypeId`) REFERENCES `class_types`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`gradeId`) REFERENCES `grades`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`teacherId`) REFERENCES `teacher_profiles`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_class_sessions_classTypeId` ON `class_sessions` (`classTypeId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_class_sessions_gradeId` ON `class_sessions` (`gradeId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_class_sessions_subjectId` ON `class_sessions` (`subjectId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_class_sessions_teacherId` ON `class_sessions` (`teacherId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `bookings` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `childId` TEXT NOT NULL, `parentId` TEXT NOT NULL, `status` TEXT NOT NULL, `holdExpiresAtMs` INTEGER, `recordingConsent` INTEGER NOT NULL, `reminderH1Scheduled` INTEGER NOT NULL, `reminder1hScheduled` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `class_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`childId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_bookings_sessionId_childId` ON `bookings` (`sessionId`, `childId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_bookings_childId` ON `bookings` (`childId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_bookings_parentId` ON `bookings` (`parentId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `subscription_plans` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `durationDays` INTEGER NOT NULL, `priceIdr` INTEGER NOT NULL, `storeProductId` TEXT NOT NULL, PRIMARY KEY(`id`))")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `subscriptions` (`id` TEXT NOT NULL, `parentId` TEXT NOT NULL, `childId` TEXT NOT NULL, `planId` TEXT NOT NULL, `status` TEXT NOT NULL, `startEpochMs` INTEGER NOT NULL, `endEpochMs` INTEGER NOT NULL, `paymentChannel` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`childId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`planId`) REFERENCES `subscription_plans`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_subscriptions_parentId` ON `subscriptions` (`parentId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_subscriptions_childId` ON `subscriptions` (`childId`)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS `index_subscriptions_planId` ON `subscriptions` (`planId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `vouchers` (`code` TEXT NOT NULL, `discountType` TEXT NOT NULL, `discountValue` INTEGER NOT NULL, `minTransactionIdr` INTEGER NOT NULL, `quota` INTEGER NOT NULL, `usedCount` INTEGER NOT NULL, `validUntilMs` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, PRIMARY KEY(`code`))")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `faq_items` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `question` TEXT NOT NULL, `answer` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `safety_reports` (`id` TEXT NOT NULL, `reporterUserId` TEXT NOT NULL, `reporterRole` TEXT NOT NULL, `category` TEXT NOT NULL, `description` TEXT NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")

                            // Insert representative v1 sample data
                            db.execSQL("INSERT INTO users VALUES ('user_parent_nadia', 'PARENT', 'Ibu Nadia', 'nadia@contoh.id', '08123456789', '1234', 'WIB', 1000)")
                            db.execSQL("INSERT INTO users VALUES ('user_teacher_dimas', 'TEACHER', 'Kak Dimas', 'dimas@icourse.id', '08120000111', '1234', 'WIB', 1000)")
                            db.execSQL("INSERT INTO parent_consents VALUES ('user_parent_nadia', 1, 1500, 'v1.0-2026', 'UU-PDP-v1.0', 1)")
                            db.execSQL("INSERT INTO education_levels VALUES ('SD', 'SD', 2, 1)")
                            db.execSQL("INSERT INTO grades VALUES ('SD_5', 'SD', 'SD Kelas 5', 5, 1)")
                            db.execSQL("INSERT INTO subjects VALUES ('SUBJ_SD_MTK', 'SD', 'Matematika', 'math', '#1E78FF', 1)")
                            db.execSQL("INSERT INTO child_profiles VALUES ('child_raka', 'user_parent_nadia', 'Raka', 'SD_5', 'roket', 60, 10, '2026-12-15', 1, 50, 1, 1)")
                            db.execSQL("INSERT INTO chapters VALUES ('ch_v1_1', 'SD_5', 'SUBJ_SD_MTK', 1, 'Bab 1 V1', 'Desc', 'vid_1', 300, 'Summary', 1)")
                            db.execSQL("INSERT INTO teacher_profiles VALUES ('teacher_dimas', 'user_teacher_dimas', 'Kak Dimas', 'VERIFIED', 1, 1, 'S1', 'Bio', 'MTK', 95000, 4.9, 10)")
                            db.execSQL("INSERT INTO class_types VALUES ('PRIVAT', 'Privat', 1, 60, 120000)")
                            db.execSQL("INSERT INTO class_sessions VALUES ('sess_v1', 'PRIVAT', 'SD_5', 'SUBJ_SD_MTK', 'teacher_dimas', 'Sesi V1', 2000, 3000, 1, 1, 120000, 'ZOOM', 'https://zoom.us/v1', 'OPEN')")
                            db.execSQL("INSERT INTO bookings VALUES ('book_v1', 'sess_v1', 'child_raka', 'user_parent_nadia', 'CONFIRMED', NULL, 1, 1, 1, 1600)")
                            db.execSQL("INSERT INTO safety_reports VALUES ('rep_demo_1', 'user_parent_nadia', 'PARENT', 'MATERI', 'Laporan v1 tetap terjaga', 'DITINJAU', 1700)")
                        }

                        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    }
                )
                .build()

            val helper = FrameworkSQLiteOpenHelperFactory().create(config)
            helper.writableDatabase.close()
            helper.close()

            val migratedDb = Room.databaseBuilder(context, IcourseDatabase::class.java, dbName)
                .addMigrations(
                    IcourseDatabase.MIGRATION_1_2,
                    IcourseDatabase.MIGRATION_2_3,
                    IcourseDatabase.MIGRATION_3_4,
                    IcourseDatabase.MIGRATION_4_5
                )
                .allowMainThreadQueries()
                .build()

            try {
                kotlinx.coroutines.runBlocking {
                    val user = migratedDb.userAndConsentDao().getUserById("user_parent_nadia")
                    assertNotNull(user)
                    assertEquals("Ibu Nadia", user?.fullName)

                    val child = migratedDb.childProfileDao().getChildById("child_raka")
                    assertEquals("Raka", child?.nickname)

                    val chapter = migratedDb.curriculumDao().getChapterById("ch_v1_1")
                    assertNotNull(chapter)
                    assertFalse(chapter!!.isFreePreview)

                    val booking = migratedDb.scheduleAndBillingDao().getBookingById("book_v1")
                    assertEquals("NONE", booking?.refundStatus)

                    val migratedReport = migratedDb.supportDao().getSafetyReportById("rep_demo_1")
                    assertNotNull(migratedReport)
                    assertEquals("NORMAL", migratedReport?.priority)

                    SampleDataSeeder.seedStage5IfNeeded(migratedDb)
                    val backfilledReport = migratedDb.supportDao().getSafetyReportById("rep_demo_1")
                    assertEquals("ICR-2026-0001", backfilledReport?.ticketCode)
                    assertTrue(migratedDb.supportDao().countFaqItems() >= 7)
                }
            } finally {
                migratedDb.close()
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }
}
