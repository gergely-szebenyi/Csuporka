package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.invite_qr_description
import com.prekogdevs.csuporka.mobile.resources.logo_pot_dark
import io.github.alexzhirkevich.qrose.options.QrBrush
import io.github.alexzhirkevich.qrose.options.QrColors
import io.github.alexzhirkevich.qrose.options.QrErrorCorrectionLevel
import io.github.alexzhirkevich.qrose.options.solid
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma "QR Note": sizes without a token. */
private val QrSize = 196.dp
private val LogoBoxSize = 28.dp
private val LogoSize = 20.dp
private val LogoCorner = 8.dp
private val CornerTopStart = 4.dp
private val CornerTopEnd = 16.dp
private val CornerBottomEnd = 6.dp
private val TapeWidth = 96.dp
private val TapeHeight = 24.dp
private val TapeRise = 14.dp
private const val NoteRotation = 1.4f
private const val TapeRotation = -3f

/**
 * The invite's QR code with the household's name on a taped note (Figma "QR Note"). It is dark on
 * light in both themes, because not every camera reads a light code on dark. The code is drawn with
 * high error correction, so the pot in its middle does not make it unreadable.
 */
@Composable
internal fun QrNote(qrText: String, caption: String, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val shape = RoundedCornerShape(CornerTopStart, CornerTopEnd, CornerBottomEnd, CsuporkaTheme.radius.md)
    Box(modifier.rotate(NoteRotation)) {
        Column(
            modifier = Modifier
                .csuporkaShadow(CsuporkaTheme.shadows.noteCard, shape)
                .background(colors.qrBackground, shape)
                .padding(start = spacing.space22, top = spacing.space22, end = spacing.space22, bottom = spacing.space18),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.space8),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = rememberQrCodePainter(
                        data = qrText,
                        colors = QrColors(dark = QrBrush.solid(colors.onSurfaceFixed)),
                        errorCorrectionLevel = QrErrorCorrectionLevel.High,
                    ),
                    contentDescription = stringResource(Res.string.invite_qr_description, caption),
                    // Smaller on a phone that is too narrow for the note.
                    modifier = Modifier.widthIn(max = QrSize).fillMaxWidth().aspectRatio(1f),
                )
                Box(
                    modifier = Modifier.size(LogoBoxSize).background(colors.onSurfaceFixed, RoundedCornerShape(LogoCorner)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(painterResource(Res.drawable.logo_pot_dark), contentDescription = null, Modifier.size(LogoSize))
                }
            }
            Text(
                text = caption,
                modifier = Modifier.widthIn(max = QrSize),
                color = colors.rustFixed,
                style = CsuporkaTheme.typography.handLarge,
                textAlign = TextAlign.Center,
            )
        }
        Icon(
            painter = painterResource(CsuporkaIcons.Decor.tape),
            contentDescription = null,
            tint = colors.tape,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = -TapeRise)
                .rotate(TapeRotation)
                .size(TapeWidth, TapeHeight),
        )
    }
}

@Composable
private fun QrNoteSample() {
    QrNote("csuporka://invite/00000000-0000-0000-0000-000000000001", "Teszt család", Modifier.padding(20.dp))
}

@Preview(name = "QR Note, light")
@Composable
private fun QrNoteLightPreview() {
    CsuporkaPreview(darkTheme = false) { QrNoteSample() }
}

@Preview(name = "QR Note, dark")
@Composable
private fun QrNoteDarkPreview() {
    CsuporkaPreview(darkTheme = true) { QrNoteSample() }
}
