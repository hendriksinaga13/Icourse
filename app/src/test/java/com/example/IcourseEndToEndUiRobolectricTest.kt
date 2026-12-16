package com.example

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.IcourseDatabase
import com.example.data.repository.IcourseRepository
import com.example.ui.IcourseApp
import com.example.ui.IcourseViewModel
import com.example.ui.theme.IcourseTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "h915dp")
class IcourseEndToEndUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: IcourseDatabase
    private lateinit var repository: IcourseRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = IcourseDatabase.createInMemory(context)
        repository = IcourseRepository(database)
        runBlocking { repository.ensureSeeded() }
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun waitUntilCondition(timeoutMs: Long = 10_000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMs) {
            ShadowLooper.idleMainLooper()
            condition()
        }
        ShadowLooper.idleMainLooper()
        composeRule.waitForIdle()
    }

    private fun launchApp(): IcourseViewModel {
        val viewModel = IcourseViewModel(repository)
        composeRule.setContent {
            IcourseTheme {
                IcourseApp(viewModel = viewModel)
            }
        }
        waitUntilCondition { !viewModel.uiState.value.isLoading }
        return viewModel
    }

    private fun verticalScrollerMatcher(): SemanticsMatcher = SemanticsMatcher("VerticalScroller") {
        it.config.contains(SemanticsProperties.VerticalScrollAxisRange)
    }

    @Test
    fun `onboarding blocks entry until UU PDP checkbox is checked and opens full legal reader`() {
        launchApp()

        composeRule.onNodeWithTag("onboarding_accept_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("open_legal_doc_button").performScrollTo().performClick()
        ShadowLooper.idleMainLooper()

        composeRule.onNodeWithTag("legal_tab_terms").assertIsDisplayed()
        composeRule.onNodeWithTag("legal_tab_privacy").assertIsDisplayed().performClick()
        ShadowLooper.idleMainLooper()
        composeRule.onNodeWithText("Pasal 1 — Identitas Pengendali Data & Kontak PPDP (DPO)").assertIsDisplayed()
        composeRule.onNodeWithTag("close_legal_dialog_button").performClick()
        ShadowLooper.idleMainLooper()

        composeRule.onNodeWithTag("pdp_consent_checkbox").performScrollTo().performClick()
        ShadowLooper.idleMainLooper()
        composeRule.onNodeWithTag("onboarding_accept_button").assertIsEnabled().performScrollTo().performClick()

        waitUntilCondition {
            composeRule.onAllNodesWithTag("nav_tab_home").fetchSemanticsNodes().isNotEmpty()
        }
        val scroller = verticalScrollerMatcher() and hasScrollToNodeAction()
        composeRule.onNode(scroller).performScrollToNode(hasTestTag("enter_student_mode_button"))
        composeRule.onNodeWithTag("enter_student_mode_button").assertExists()
    }

    @Test
    fun `parent help center searches FAQ, submits emergency report, and previews UU PDP data export`() {
        runBlocking { repository.acceptParentConsent(defaultRecordingConsent = true) }
        val viewModel = launchApp()

        waitUntilCondition {
            composeRule.onAllNodesWithTag("nav_tab_safety").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_tab_safety").performClick()
        waitUntilCondition {
            composeRule.onAllNodesWithTag("open_report_dialog_button").fetchSemanticsNodes().isNotEmpty()
        }

        val scroller = verticalScrollerMatcher() and hasScrollToNodeAction()
        composeRule.onNode(scroller).performScrollToNode(hasTestTag("faq_search_input"))
        composeRule.onNodeWithTag("faq_search_input").performTextInput("refund")
        ShadowLooper.idleMainLooper()
        composeRule.waitForIdle()
        composeRule.onNode(scroller).performScrollToNode(hasTestTag("faq_item_faq_10"))
        composeRule.onNodeWithTag("faq_item_faq_10").performClick()
        waitUntilCondition {
            composeRule.onAllNodesWithText("100%", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Kirim laporan darurat
        composeRule.onNode(scroller).performScrollToNode(hasTestTag("open_report_dialog_button"))
        composeRule.onNodeWithTag("open_report_dialog_button").performClick()
        ShadowLooper.idleMainLooper()
        waitUntilCondition {
            composeRule.onAllNodesWithTag("safety_report_description_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("safety_report_description_input")
            .performScrollTo()
            .performTextInput("Mohon tindak lanjut keamanan anak di sesi kelas live sekarang.")
        composeRule.onNodeWithTag("submit_safety_report_button").performClick()

        waitUntilCondition {
            runBlocking { repository.observeSafetyReports().first().any { it.priority == "DARURAT" } }
        }

        // Pratinjau Ekspor Data UU PDP
        composeRule.onNode(scroller).performScrollToNode(hasTestTag("pdp_export_data_button"))
        composeRule.onNodeWithTag("pdp_export_data_button").performClick()
        waitUntilCondition { viewModel.uiState.value.exportedPdpSummary != null }
        composeRule.onNodeWithTag("pdp_export_summary_text").assertIsDisplayed()
    }

    @Test
    fun `student mode keeps child-safe UI with zero payment or WhatsApp actions and enforces parent PIN on exit`() {
        runBlocking { repository.acceptParentConsent(defaultRecordingConsent = true) }
        launchApp()

        waitUntilCondition {
            composeRule.onAllNodesWithTag("nav_tab_home").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_child_chip_child_raka").performClick()
        ShadowLooper.idleMainLooper()

        val scroller = verticalScrollerMatcher() and hasScrollToNodeAction()
        composeRule.onNode(scroller).performScrollToNode(hasTestTag("enter_student_mode_button"))
        composeRule.onNodeWithTag("enter_student_mode_button").performClick()

        waitUntilCondition {
            composeRule.onAllNodesWithText("Halo, Raka!", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(composeRule.onAllNodesWithTag("cs_whatsapp_button").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("home_open_subscription_button").fetchSemanticsNodes().isEmpty())

        composeRule.onNode(scroller).performScrollToNode(hasTestTag("student_exit_pin_button"))
        composeRule.onNodeWithTag("student_exit_pin_button").performClick()
        waitUntilCondition {
            composeRule.onAllNodesWithTag("parent_pin_input").fetchSemanticsNodes().isNotEmpty()
        }

        // PIN salah ditolak
        composeRule.onNodeWithTag("parent_pin_input").performTextInput("0000")
        composeRule.onNodeWithTag("parent_pin_confirm_button").performClick()
        waitUntilCondition {
            composeRule.onAllNodesWithText("PIN Orang Tua salah", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // PIN benar diterima
        composeRule.onNodeWithTag("parent_pin_input").performTextReplacement("1234")
        composeRule.onNodeWithTag("parent_pin_confirm_button").performClick()
        waitUntilCondition {
            composeRule.onAllNodesWithTag("nav_tab_home").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun `role switcher navigates smoothly across Parent, Teacher, and Admin Bantuan & PDP tabs`() {
        runBlocking { repository.acceptParentConsent(defaultRecordingConsent = true) }
        launchApp()

        waitUntilCondition {
            composeRule.onAllNodesWithTag("role_switcher_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("role_switcher_button").performClick()
        ShadowLooper.idleMainLooper()
        composeRule.onNodeWithTag("select_role_teacher").performScrollTo().performClick()
        waitUntilCondition {
            composeRule.onAllNodesWithTag("teacher_tab_schedule").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("teacher_tab_honor").assertIsDisplayed()

        composeRule.onNodeWithTag("role_switcher_button").performClick()
        ShadowLooper.idleMainLooper()
        composeRule.onNodeWithTag("select_role_admin").performScrollTo().performClick()
        waitUntilCondition {
            composeRule.onAllNodesWithTag("admin_tab_support").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("admin_tab_support").performClick()
        waitUntilCondition {
            composeRule.onAllNodesWithTag("admin_respond_report_rep_demo_1").fetchSemanticsNodes().isNotEmpty()
        }
        val scroller = verticalScrollerMatcher() and hasScrollToNodeAction()
        composeRule.onNode(scroller).performScrollToNode(hasTestTag("admin_add_faq_button"))
        composeRule.onNodeWithTag("admin_add_faq_button").assertIsDisplayed()
    }
}
