package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.runtime.Composable
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipes_failed_connection
import com.prekogdevs.csuporka.mobile.resources.recipes_failed_other
import com.prekogdevs.csuporka.mobile.resources.recipes_retry
import org.jetbrains.compose.resources.stringResource

/**
 * The failed state of both recipe screens (Figma 2.6): the [title], the reason for the [error] and
 * the button that tries again. Only a missing connection or a timeout is blamed on the connection,
 * in the text and in the picture.
 */
@Composable
internal fun RecipeLoadFailed(title: String, error: DataError, onRetryClick: () -> Unit) {
    val isConnection = when (error) {
        DataError.NoConnection, DataError.Timeout -> true
        else -> false
    }
    AppEmptyState(
        illustration = if (isConnection) CsuporkaIcons.Illustration.offline else CsuporkaIcons.Illustration.pot,
        title = title,
        body = stringResource(
            if (isConnection) Res.string.recipes_failed_connection else Res.string.recipes_failed_other,
        ),
        actionText = stringResource(Res.string.recipes_retry),
        actionIcon = CsuporkaIcons.refresh,
        actionVariant = ButtonVariant.Primary,
        onActionClick = onRetryClick,
    )
}
