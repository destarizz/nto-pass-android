package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.TestIds
import ru.nto.guestmanagement.mobile.ui.statusColor

/** A2. Метка статуса и QR-код (или заглушка «QR-код недоступен»). */
@NonSkippableComposable
@Composable
fun PassAccessPanel(data: PassData, timeProvider: TimeProvider, modifier: Modifier = Modifier) {
    val status = calculatePassStatus(data.pass, data.scans, timeProvider.now())
    val color = colorResource(statusColorRes(status))

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(statusTextRes(status)),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .testTag(TestIds.PASS_STATUS)
                .statusColor(color)
                .background(color, RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 6.dp),
        )

        if (status == PassStatus.ACTIVE) {
            PassQr(content = data.pass.qrCode)
        } else {
            Text(
                text = stringResource(R.string.qr_unavailable),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag(TestIds.PASS_QR_HIDDEN),
            )
        }
    }
}

private fun statusTextRes(status: PassStatus): Int = when (status) {
    PassStatus.ACTIVE -> R.string.pass_status_active
    PassStatus.NOT_STARTED -> R.string.pass_status_not_started
    PassStatus.EXPIRED -> R.string.pass_status_expired
    PassStatus.EXHAUSTED -> R.string.pass_status_exhausted
    PassStatus.BLOCKED -> R.string.pass_status_blocked
}

private fun statusColorRes(status: PassStatus): Int = when (status) {
    PassStatus.ACTIVE -> R.color.status_active
    PassStatus.NOT_STARTED -> R.color.status_not_started
    PassStatus.EXPIRED -> R.color.status_expired
    PassStatus.EXHAUSTED -> R.color.status_exhausted
    PassStatus.BLOCKED -> R.color.status_blocked
}
