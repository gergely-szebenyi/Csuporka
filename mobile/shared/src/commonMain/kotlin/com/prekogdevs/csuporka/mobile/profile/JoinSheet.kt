package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheet
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheetHeader
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdMember
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.household.InvitedHousehold
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.join_cancel
import com.prekogdevs.csuporka.mobile.resources.join_confirm
import com.prekogdevs.csuporka.mobile.resources.join_failed
import com.prekogdevs.csuporka.mobile.resources.join_label
import com.prekogdevs.csuporka.mobile.resources.join_merge_no_recipes
import com.prekogdevs.csuporka.mobile.resources.join_merge_recipes
import com.prekogdevs.csuporka.mobile.resources.join_no_leaving
import com.prekogdevs.csuporka.mobile.resources.join_title
import org.jetbrains.compose.resources.stringResource

/** Asks whether to join the scanned household, and says what that means (Figma 6.6). */
@Composable
internal fun JoinSheet(invitation: Invitation, recipeCount: Int, onJoin: () -> Unit, onDismiss: () -> Unit) {
    AppSheet(onDismissRequest = onDismiss) {
        JoinContent(invitation, recipeCount, onJoin, onDismiss)
    }
}

/** @param recipeCount the user's own recipes, which move into the joined household. */
@Composable
internal fun JoinContent(invitation: Invitation, recipeCount: Int, onJoin: () -> Unit, onDismiss: () -> Unit) {
    val spacing = CsuporkaTheme.spacing
    val inset = Modifier.fillMaxWidth().padding(horizontal = spacing.space22)
    val household = invitation.household
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = spacing.space22),
        verticalArrangement = Arrangement.spacedBy(spacing.space12),
    ) {
        AppSheetHeader(
            title = stringResource(Res.string.join_title, household.name),
            date = stringResource(Res.string.join_label),
        )
        Members(household.members, inset)
        AppNote(
            text = if (recipeCount == 0) {
                stringResource(Res.string.join_merge_no_recipes, household.name)
            } else {
                stringResource(Res.string.join_merge_recipes, recipeCount, household.name)
            },
            modifier = inset,
        )
        AppNote(text = stringResource(Res.string.join_no_leaving), modifier = inset, tone = NoteTone.Rust)
        if (invitation.error != null) {
            AppNote(text = stringResource(Res.string.join_failed), modifier = inset, tone = NoteTone.Rust)
        }
        AppButton(
            text = stringResource(Res.string.join_confirm),
            onClick = onJoin,
            modifier = inset.padding(top = spacing.space6),
            variant = ButtonVariant.Honey,
            enabled = !invitation.isJoining,
        )
        AppButton(
            text = stringResource(Res.string.join_cancel),
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            variant = ButtonVariant.Text,
            enabled = !invitation.isJoining,
        )
    }
}

private val previewInvitation = Invitation(
    code = InviteCode("abc123"),
    household = InvitedHousehold("Teszt család", listOf(HouseholdMember("Teszt Anna"), HouseholdMember("Teszt Márk"))),
)

@Preview(name = "Join, light", widthDp = 393)
@Composable
private fun JoinLightPreview() {
    CsuporkaPreview(darkTheme = false) { JoinContent(previewInvitation, recipeCount = 14, onJoin = {}, onDismiss = {}) }
}

@Preview(name = "Join, failed, dark", widthDp = 393)
@Composable
private fun JoinDarkPreview() {
    CsuporkaPreview(darkTheme = true) {
        JoinContent(previewInvitation.copy(error = DataError.Timeout), recipeCount = 0, onJoin = {}, onDismiss = {})
    }
}
