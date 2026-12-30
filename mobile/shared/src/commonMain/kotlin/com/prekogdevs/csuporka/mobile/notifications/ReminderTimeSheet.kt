package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheet
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheetHeader
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.notifications_time_save
import com.prekogdevs.csuporka.mobile.resources.notifications_time_title
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/** Asks for the time of the reminder (Figma 7.3). The time counts only after "Mentés". */
@Composable
internal fun ReminderTimeSheet(time: LocalTime, onSave: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val spacing = CsuporkaTheme.spacing
    var hour by rememberSaveable { mutableIntStateOf(time.hour) }
    var minute by rememberSaveable { mutableIntStateOf(time.minute - time.minute % MINUTE_STEP) }
    AppSheet(onDismissRequest = onDismiss) {
        AppSheetHeader(title = stringResource(Res.string.notifications_time_title))
        Column(Modifier.verticalScroll(rememberScrollState())) {
            TimeWheel(
                hour = hour,
                minute = minute,
                onHourChange = { hour = it },
                onMinuteChange = { minute = it },
                modifier = Modifier.padding(vertical = spacing.space10),
            )
            AppButton(
                text = stringResource(Res.string.notifications_time_save),
                onClick = { onSave(LocalTime(hour, minute)) },
                modifier = Modifier.fillMaxWidth()
                    .padding(start = spacing.space22, end = spacing.space22, bottom = spacing.space24),
            )
        }
    }
}
