package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBackTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppTextField
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.component.PageTitleSize
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.household_create_body
import com.prekogdevs.csuporka.mobile.resources.household_create_confirm
import com.prekogdevs.csuporka.mobile.resources.household_create_failed
import com.prekogdevs.csuporka.mobile.resources.household_create_title
import com.prekogdevs.csuporka.mobile.resources.household_name_hint
import com.prekogdevs.csuporka.mobile.resources.household_name_label
import com.prekogdevs.csuporka.mobile.resources.household_name_too_long
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun CreateHouseholdRoot(onClose: () -> Unit, viewModel: CreateHouseholdViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    EventEffect(viewModel.events) { event ->
        when (event) {
            CreateHouseholdEvent.Created -> onClose()
        }
    }
    CreateHouseholdScreen(state, viewModel::onAction, onBackClick = onClose)
}

/** Asks for the new household's name (Figma 6.3). */
@Composable
internal fun CreateHouseholdScreen(
    state: CreateHouseholdState,
    onAction: (CreateHouseholdAction) -> Unit,
    onBackClick: () -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    val field = rememberTextFieldState()
    val name = field.text.trim()
    val isTooLong = name.length > HOUSEHOLD_NAME_MAX_LENGTH
    AppPage(topBar = { AppBackTopBar(onBackClick = onBackClick) }) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
            AppPageTitle(
                title = stringResource(Res.string.household_create_title),
                size = PageTitleSize.Title,
                subtitle = stringResource(Res.string.household_create_body),
            )
            Column(
                modifier = Modifier.padding(
                    start = CsuporkaTheme.layout.contentInset,
                    top = spacing.space16,
                    end = CsuporkaTheme.layout.screenEdge,
                    bottom = spacing.space24,
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.space22),
            ) {
                AppTextField(
                    state = field,
                    label = stringResource(Res.string.household_name_label),
                    hint = stringResource(Res.string.household_name_hint),
                    isError = isTooLong,
                    errorMessage = stringResource(Res.string.household_name_too_long),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                if (state.error != null) {
                    AppNote(
                        text = stringResource(Res.string.household_create_failed),
                        modifier = Modifier.fillMaxWidth(),
                        tone = NoteTone.Rust,
                    )
                }
                AppButton(
                    text = stringResource(Res.string.household_create_confirm),
                    onClick = { onAction(CreateHouseholdAction.OnCreateClick(name.toString())) },
                    modifier = Modifier.fillMaxWidth(),
                    variant = ButtonVariant.Honey,
                    enabled = name.isNotEmpty() && !isTooLong && !state.isCreating,
                )
            }
        }
    }
}

@Composable
private fun CreateHouseholdPreview(state: CreateHouseholdState, darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(500.dp)) { CreateHouseholdScreen(state, onAction = {}, onBackClick = {}) }
    }
}

@Preview(name = "New household, light")
@Composable
private fun CreateLightPreview() = CreateHouseholdPreview(CreateHouseholdState(), darkTheme = false)

@Preview(name = "New household, failed, dark")
@Composable
private fun CreateDarkPreview() = CreateHouseholdPreview(CreateHouseholdState(error = DataError.Timeout), darkTheme = true)
