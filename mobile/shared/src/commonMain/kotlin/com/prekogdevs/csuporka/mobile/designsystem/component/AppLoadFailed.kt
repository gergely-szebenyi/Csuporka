package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_failed_connection
import com.prekogdevs.csuporka.mobile.resources.designsystem_failed_other
import com.prekogdevs.csuporka.mobile.resources.designsystem_retry
import org.jetbrains.compose.resources.stringResource

/**
 * The state of a screen that could not load (Figma 2.6): the [title], the reason for the [error] and
 * the button that tries again. Only a missing connection or a timeout is blamed on the connection,
 * in the text and in the picture.
 */
@Composable
internal fun AppLoadFailed(
    title: String,
    error: DataError,
    onRetryClick: () -> Unit,
    startInset: Dp = CsuporkaTheme.layout.contentInset,
) {
    val isConnection = when (error) {
        DataError.NoConnection, DataError.Timeout -> true
        else -> false
    }
    AppEmptyState(
        illustration = if (isConnection) CsuporkaIcons.Illustration.offline else CsuporkaIcons.Illustration.pot,
        title = title,
        body = stringResource(
            if (isConnection) Res.string.designsystem_failed_connection else Res.string.designsystem_failed_other,
        ),
        actionText = stringResource(Res.string.designsystem_retry),
        actionIcon = CsuporkaIcons.refresh,
        actionVariant = ButtonVariant.Primary,
        onActionClick = onRetryClick,
        startInset = startInset,
    )
}
