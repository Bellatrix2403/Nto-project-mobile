package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.util.Locale

/**
 * A1. Карточка владельца: ФИО, организация, срок действия, лимит проходов.
 * Подробности и теги — в README.md и в техническом задании.
 */
@Composable
fun PassHolderCard(
    pass: PassDetails,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = pass.visitor.fullName,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestIds.PASS_HOLDER)
            )

            val org = pass.visitor.organization
            if (!org.isNullOrBlank()){
                Text(
                    text = org,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestIds.PASS_ORGANIZATION)
                )
            }

            val from = pass.validFrom
            val to = pass.validTo
            val isSameDay = from.year == to.year && from.dayOfYear == to.dayOfYear

            val datePeriodText = if (isSameDay) {
                val dateStr = String.format(Locale.ROOT, "%02d.%02d.%04d", from.dayOfMonth, from.monthValue, from.year)
                val timeFromStr = String.format(Locale.ROOT, "%02d:%02d", from.hour, from.minute)
                val timeToStr = String.format(Locale.ROOT, "%02d:%02d", to.hour, to.minute)
                "Действует $dateStr, $timeFromStr\u2013$timeToStr"
            } else {
                val dateTimeFromStr = String.format(Locale.ROOT, "%02d.%02d.%04d %02d:%02d", from.dayOfMonth, from.monthValue, from.year, from.hour, from.minute)
                val dateTimeToStr = String.format(Locale.ROOT, "%02d.%02d.%04d %02d:%02d", to.dayOfMonth, to.monthValue, to.year, to.hour, to.minute)
                "Действует с $dateTimeFromStr по $dateTimeToStr"
            }

            Text(
                text = datePeriodText,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestIds.PASS_VALID_PERIOD)
            )
            Text(
                text = formatLimit(pass.maxEntries),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestIds.PASS_ENTRIES_LIMIT)
            )
        }
    }

}

private fun formatLimit(count: Int): String {
    if (count == 1) return "Разовый пропуск"
    val word = when {
        count % 100 in 11..14 -> "проходов"
        count % 10 == 1 -> "проход"
        count % 10 in 2..4 -> "прохода"
        else -> "проходов"
    }
    return "Лимит: $count $word"
}
