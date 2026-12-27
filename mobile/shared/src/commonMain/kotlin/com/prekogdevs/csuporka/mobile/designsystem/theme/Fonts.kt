package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.baloo2_semibold
import com.prekogdevs.csuporka.mobile.resources.caveat_bold
import com.prekogdevs.csuporka.mobile.resources.nunito_bold
import com.prekogdevs.csuporka.mobile.resources.nunito_extrabold
import com.prekogdevs.csuporka.mobile.resources.nunito_semibold
import org.jetbrains.compose.resources.Font

/** The three font families of the Figma text styles, from the bundled TTFs (D8, D29). */
@Immutable
internal data class CsuporkaFontFamilies(
    /** Baloo 2: the Display styles. */
    val display: FontFamily,
    /** Nunito: the Body and Label styles. */
    val body: FontFamily,
    /** Caveat: the Hand styles. */
    val hand: FontFamily,
)

/** Loads the bundled fonts. Compose resource fonts can only be read in composition. */
@Composable
internal fun csuporkaFontFamilies(): CsuporkaFontFamilies = CsuporkaFontFamilies(
    display = FontFamily(Font(Res.font.baloo2_semibold, FontWeight.SemiBold)),
    body = FontFamily(
        Font(Res.font.nunito_semibold, FontWeight.SemiBold),
        Font(Res.font.nunito_bold, FontWeight.Bold),
        Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
    ),
    hand = FontFamily(Font(Res.font.caveat_bold, FontWeight.Bold)),
)
