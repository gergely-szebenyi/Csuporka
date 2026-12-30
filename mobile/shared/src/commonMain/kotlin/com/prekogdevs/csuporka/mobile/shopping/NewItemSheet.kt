package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheet
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheetHeader
import com.prekogdevs.csuporka.mobile.designsystem.component.AppTextField
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_add
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_add_failed
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_label
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_limit
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_new
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_too_long
import org.jetbrains.compose.resources.stringResource

/** The sheet that adds a manual item. Its text is lost when it closes. */
@Composable
internal fun NewItemSheet(
    isAdding: Boolean,
    error: DataError?,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit,
) {
    // Remembered outside the sheet, so that the text stays when the sheet turns into a card.
    val text = rememberTextFieldState()
    AppSheet(onDismissRequest = onDismiss) {
        NewItemContent(text, isAdding, error, onAdd)
    }
}

@Composable
internal fun NewItemContent(
    text: TextFieldState,
    isAdding: Boolean,
    error: DataError?,
    onAdd: (String) -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    val item = text.text.trim()
    val isTooLong = item.length > MANUAL_ITEM_MAX_LENGTH
    val focus = remember { FocusRequester() }
    // The sheet has one field, so the user can type at once.
    LaunchedEffect(focus) { focus.requestFocus() }
    Column(
        modifier = Modifier.imePadding().verticalScroll(rememberScrollState()).padding(bottom = spacing.space22),
        verticalArrangement = Arrangement.spacedBy(spacing.space16),
    ) {
        AppSheetHeader(title = stringResource(Res.string.shopping_manual_new))
        AppTextField(
            state = text,
            label = stringResource(Res.string.shopping_manual_label),
            modifier = Modifier.padding(horizontal = spacing.space22).focusRequester(focus),
            isError = isTooLong,
            errorMessage = stringResource(Res.string.shopping_manual_too_long),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        if (error != null) {
            AppNote(
                text = stringResource(
                    if (error == DataError.LimitReached) {
                        Res.string.shopping_manual_limit
                    } else {
                        Res.string.shopping_manual_add_failed
                    },
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.space22),
                tone = NoteTone.Rust,
            )
        }
        AppButton(
            text = stringResource(Res.string.shopping_manual_add),
            onClick = { onAdd(item.toString()) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.space22),
            enabled = item.isNotEmpty() && !isTooLong && !isAdding,
        )
    }
}

@Preview(name = "New item, light", widthDp = 393)
@Composable
private fun NewItemLightPreview() {
    CsuporkaPreview(darkTheme = false) {
        NewItemContent(rememberTextFieldState("2 csomag WC-papír"), isAdding = false, error = null, onAdd = {})
    }
}

@Preview(name = "New item, failed, dark", widthDp = 393)
@Composable
private fun NewItemDarkPreview() {
    CsuporkaPreview(darkTheme = true) {
        NewItemContent(
            rememberTextFieldState("2 csomag WC-papír"),
            isAdding = false,
            error = DataError.LimitReached,
            onAdd = {},
        )
    }
}
