package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.tab_shopping
import org.jetbrains.compose.resources.stringResource

/** Stands in for the Bevásárlás tab until its feature chunk replaces it. */
@Composable
fun ShoppingPlaceholderScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(stringResource(Res.string.tab_shopping))
    }
}
