package com.prekogdevs.csuporka.mobile

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.performSemanticsAction

/**
 * Presses a button below a text field that the test has typed into. The keyboard may still be opening
 * and moving the button, which the test does not wait for, so a tap on its place could miss it.
 */
internal fun SemanticsNodeInteraction.pressBelowField() {
    assertIsEnabled()
    performSemanticsAction(SemanticsActions.OnClick)
}
