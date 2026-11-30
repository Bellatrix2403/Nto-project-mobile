package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.model.Visitor
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.LocalDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PassHolderCardTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun sameCalendarDayUsesDateAndTimeRange() {
        show(
            from = LocalDateTime.of(2026, 10, 14, 9, 0),
            to = LocalDateTime.of(2026, 10, 14, 18, 0),
        )
        rule.onNodeWithTag(TestIds.PASS_VALID_PERIOD)
            .assertTextEquals("Действует 14.10.2026, 09:00\u201318:00")
    }

    @Test
    fun midnightCrossoverUsesSeparateDatetimesWithoutComma() {
        show(
            from = LocalDateTime.of(2026, 10, 14, 22, 0),
            to = LocalDateTime.of(2026, 10, 15, 0, 0),
        )
        rule.onNodeWithTag(TestIds.PASS_VALID_PERIOD)
            .assertTextEquals("Действует с 14.10.2026 22:00 по 15.10.2026 00:00")
    }

    @Test
    fun organizationKeepsOriginalTextAndHidesBlankValues() {
        val organization = mutableStateOf<String?>("  ООО «Ромашка»  ")
        val fullName = mutableStateOf("Иванов Иван Иванович")
        rule.setContent {
            PassHolderCard(
                pass(
                    organization = organization.value,
                    fullName = fullName.value,
                )
            )
        }

        rule.onNodeWithTag(TestIds.PASS_HOLDER).assertTextEquals("Иванов Иван Иванович")
        rule.onNodeWithTag(TestIds.PASS_ORGANIZATION).assertTextEquals("  ООО «Ромашка»  ")

        fullName.value = "Петрова Анна Сергеевна"
        organization.value = "   "
        rule.onNodeWithTag(TestIds.PASS_HOLDER).assertTextEquals("Петрова Анна Сергеевна")
        rule.onAllNodesWithTag(TestIds.PASS_ORGANIZATION).assertCountEquals(0)

        organization.value = null
        rule.onAllNodesWithTag(TestIds.PASS_ORGANIZATION).assertCountEquals(0)

        organization.value = ""
        rule.onAllNodesWithTag(TestIds.PASS_ORGANIZATION).assertCountEquals(0)
    }

    @Test
    fun longHolderNameWrapsWithoutEllipsis() {
        val name = "Александра ".repeat(12).trim()
        rule.setContent {
            Box(Modifier.width(120.dp)) {
                PassHolderCard(pass(fullName = name, organization = name))
            }
        }

        val holderLayout = textLayout(TestIds.PASS_HOLDER, name)
        val organizationLayout = textLayout(TestIds.PASS_ORGANIZATION, name)
        assertFalse(holderLayout.hasEllipsis())
        assertFalse(organizationLayout.hasEllipsis())
    }

    private fun textLayout(tag: String, expected: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        rule.onNodeWithTag(tag)
            .assertTextEquals(expected)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        return layouts.single()
    }

    private fun TextLayoutResult.hasEllipsis(): Boolean =
        (0 until lineCount).any { isLineEllipsized(it) }

    private fun show(from: LocalDateTime, to: LocalDateTime) {
        rule.setContent {
            PassHolderCard(pass(validFrom = from, validTo = to))
        }
    }

    private fun pass(
        validFrom: LocalDateTime = LocalDateTime.of(2026, 10, 14, 9, 0),
        validTo: LocalDateTime = LocalDateTime.of(2026, 10, 14, 18, 0),
        organization: String? = "Организация",
        fullName: String = "Иванов Иван Иванович",
    ) = PassDetails(
        id = 1,
        qrCode = "QR",
        validFrom = validFrom,
        validTo = validTo,
        maxEntries = 2,
        revokedAt = null,
        visitor = Visitor(id = 7, fullName = fullName, organization = organization),
    )
}
