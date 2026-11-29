package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
private val dateTimeFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

/**
 * A1. Карточка владельца: ФИО, организация, срок действия, лимит проходов.
 * Подробности и теги — в README.md и в техническом задании.
 */
@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val organization = pass.visitor.organization?.takeIf { it.isNotBlank() }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = pass.visitor.fullName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag(TestIds.PASS_HOLDER),
            )
            if (organization != null) {
                Text(
                    text = organization,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION),
                )
            }
            Text(
                text = validPeriodText(pass.validFrom, pass.validTo),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD),
            )
            Text(
                text = entriesLimitText(pass.maxEntries),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT),
            )
        }
    }
}

@Composable
private fun validPeriodText(from: LocalDateTime, to: LocalDateTime): String =
    if (from.toLocalDate() == to.toLocalDate()) {
        stringResource(
            R.string.pass_valid_same_day,
            from.format(dateFormat),
            from.format(timeFormat),
            to.format(timeFormat),
        )
    } else {
        stringResource(R.string.pass_valid_range, from.format(dateTimeFormat), to.format(dateTimeFormat))
    }

@Composable
private fun entriesLimitText(maxEntries: Int): String =
    if (maxEntries == 1) {
        stringResource(R.string.pass_single_entry)
    } else {
        stringResource(entriesLimitRes(maxEntries), maxEntries)
    }

private fun entriesLimitRes(count: Int): Int {
    val lastTwo = count % 100
    val last = count % 10
    return when {
        last == 1 && lastTwo != 11 -> R.string.pass_entries_limit_one
        last in 2..4 && lastTwo !in 12..14 -> R.string.pass_entries_limit_few
        else -> R.string.pass_entries_limit_many
    }
}
