package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdMember
import com.prekogdevs.csuporka.mobile.domain.user.Profile
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.household_member_no_name
import com.prekogdevs.csuporka.mobile.resources.profile_no_name
import com.prekogdevs.csuporka.mobile.resources.profile_provider_apple
import com.prekogdevs.csuporka.mobile.resources.profile_provider_google
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma "Avatar", "Member" and "Profile Card": sizes without a token. */
private val AvatarSize = 46.dp
private val AvatarBigSize = 62.dp
private val AvatarPadding = 6.dp
private val AvatarMinFontSize = 8.sp
private val MemberMaxWidth = 72.dp
private val ProviderIconSize = 13.dp
private val ProviderGap = 5.dp
private val ProviderTop = 3.dp
private val DashLength = 5.dp

/** A circle with a member's [initials] in the hand-drawn ring (Figma "Avatar"); honey for the user. */
@Composable
private fun Avatar(initials: String, isHoney: Boolean, size: Dp, style: TextStyle) {
    val colors = CsuporkaTheme.colors
    Box(
        modifier = Modifier
            .size(size)
            .background(if (isHoney) colors.honeyContainer else colors.background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(CsuporkaIcons.Decor.avatarRing),
            contentDescription = null,
            tint = colors.onSurface,
            modifier = Modifier.fillMaxSize(),
        )
        // The circle does not grow with the text, so large letters shrink to fit.
        Text(
            text = initials,
            modifier = Modifier.padding(AvatarPadding),
            color = colors.onSurface,
            style = style,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = AvatarMinFontSize, maxFontSize = style.fontSize),
        )
    }
}

/** The household's members, the user in honey (Figma "Member"). Screen readers hear the whole names. */
@Composable
internal fun Members(members: List<HouseholdMember>, modifier: Modifier = Modifier) {
    val spacing = CsuporkaTheme.spacing
    val noName = stringResource(Res.string.household_member_no_name)
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing.space10),
        verticalArrangement = Arrangement.spacedBy(spacing.space10),
    ) {
        members.forEach { member ->
            Column(
                modifier = Modifier
                    .widthIn(max = MemberMaxWidth)
                    .clearAndSetSemantics { contentDescription = member.name ?: noName },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.space4),
            ) {
                Avatar(initials(member.name), member.isCurrentUser, AvatarSize, CsuporkaTheme.typography.displaySection)
                Text(
                    text = shortName(member.name) ?: noName,
                    color = CsuporkaTheme.colors.onSurfaceVariant,
                    style = CsuporkaTheme.typography.labelMicro,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Who is signed in, and with what (Figma "Profile Card"). */
@Composable
internal fun ProfileCard(profile: Profile, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val typography = CsuporkaTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = CsuporkaTheme.layout.pageEdge, top = spacing.space22, end = CsuporkaTheme.layout.pageEdge),
        horizontalArrangement = Arrangement.spacedBy(spacing.space14),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.clearAndSetSemantics {}) {
            Avatar(initials(profile.name, profile.email), isHoney = true, AvatarBigSize, typography.displayNote)
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = profile.name ?: stringResource(Res.string.profile_no_name),
                modifier = Modifier.semantics { heading() },
                color = colors.onSurface,
                style = typography.displayNote,
            )
            if (profile.email != null) {
                Text(profile.email, color = colors.onSurfaceVariant, style = typography.bodySmall)
            }
            Row(
                modifier = Modifier.padding(top = ProviderTop),
                horizontalArrangement = Arrangement.spacedBy(ProviderGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (profile.provider) {
                    SignInProvider.GOOGLE -> Image(
                        painter = painterResource(CsuporkaIcons.google),
                        contentDescription = null,
                        modifier = Modifier.size(ProviderIconSize),
                    )
                    SignInProvider.APPLE -> Icon(
                        painter = painterResource(CsuporkaIcons.apple),
                        contentDescription = null,
                        tint = colors.onSurface,
                        modifier = Modifier.size(ProviderIconSize),
                    )
                }
                Text(
                    text = stringResource(
                        when (profile.provider) {
                            SignInProvider.GOOGLE -> Res.string.profile_provider_google
                            SignInProvider.APPLE -> Res.string.profile_provider_apple
                        },
                    ),
                    color = colors.onSurfaceVariant,
                    style = typography.labelMicro,
                )
            }
        }
    }
}

/** A dashed box with a hint and the [actions] that follow from it (Figma "Dashed Box"). */
@Composable
internal fun DashedBox(text: String, modifier: Modifier = Modifier, actions: @Composable ColumnScope.() -> Unit) {
    val spacing = CsuporkaTheme.spacing
    val radius = CsuporkaTheme.radius
    val shape = RoundedCornerShape(topStart = radius.md, topEnd = radius.lg, bottomEnd = radius.md, bottomStart = radius.lgAlt)
    val line = CsuporkaTheme.colors.outline
    val lineWidth = CsuporkaTheme.strokes.default
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val dash = DashLength.toPx()
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    color = line,
                    style = Stroke(lineWidth.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
                )
            }
            .padding(spacing.space14),
        verticalArrangement = Arrangement.spacedBy(spacing.space12),
    ) {
        Text(text, color = CsuporkaTheme.colors.onSurfaceVariant, style = CsuporkaTheme.typography.bodySmall)
        actions()
    }
}

@Composable
private fun PartSamples() {
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space16)) {
        ProfileCard(Profile("Teszt Elek", "teszt.elek@example.com", SignInProvider.GOOGLE))
        ProfileCard(Profile(null, null, SignInProvider.APPLE))
        Members(listOf(HouseholdMember("Teszt Elek", isCurrentUser = true), HouseholdMember("Teszt Anna"), HouseholdMember(null)))
        DashedBox("Most egyedül használod.") {}
    }
}

@Preview(name = "Profile parts, light", widthDp = 393)
@Composable
private fun PartsLightPreview() {
    CsuporkaPreview(darkTheme = false) { PartSamples() }
}

@Preview(name = "Profile parts, dark", widthDp = 393)
@Composable
private fun PartsDarkPreview() {
    CsuporkaPreview(darkTheme = true) { PartSamples() }
}
