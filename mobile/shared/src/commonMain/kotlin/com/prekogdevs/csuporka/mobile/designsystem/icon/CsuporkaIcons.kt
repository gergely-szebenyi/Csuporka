package com.prekogdevs.csuporka.mobile.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.box_mark_checked
import com.prekogdevs.csuporka.mobile.resources.box_mark_empty
import com.prekogdevs.csuporka.mobile.resources.box_mark_missing
import com.prekogdevs.csuporka.mobile.resources.decor_avatar_ring
import com.prekogdevs.csuporka.mobile.resources.decor_nav_underline
import com.prekogdevs.csuporka.mobile.resources.decor_sheet_handle
import com.prekogdevs.csuporka.mobile.resources.decor_squiggle
import com.prekogdevs.csuporka.mobile.resources.decor_tape
import com.prekogdevs.csuporka.mobile.resources.icon_apple
import com.prekogdevs.csuporka.mobile.resources.icon_back
import com.prekogdevs.csuporka.mobile.resources.icon_bell
import com.prekogdevs.csuporka.mobile.resources.icon_book
import com.prekogdevs.csuporka.mobile.resources.icon_cam
import com.prekogdevs.csuporka.mobile.resources.icon_cart
import com.prekogdevs.csuporka.mobile.resources.icon_category_fozelek
import com.prekogdevs.csuporka.mobile.resources.icon_category_hal
import com.prekogdevs.csuporka.mobile.resources.icon_category_hus
import com.prekogdevs.csuporka.mobile.resources.icon_category_krumpli
import com.prekogdevs.csuporka.mobile.resources.icon_category_rizs
import com.prekogdevs.csuporka.mobile.resources.icon_category_teszta
import com.prekogdevs.csuporka.mobile.resources.icon_chev
import com.prekogdevs.csuporka.mobile.resources.icon_clip
import com.prekogdevs.csuporka.mobile.resources.icon_clock
import com.prekogdevs.csuporka.mobile.resources.icon_close
import com.prekogdevs.csuporka.mobile.resources.icon_ext
import com.prekogdevs.csuporka.mobile.resources.icon_google
import com.prekogdevs.csuporka.mobile.resources.icon_info
import com.prekogdevs.csuporka.mobile.resources.icon_link
import com.prekogdevs.csuporka.mobile.resources.icon_lock
import com.prekogdevs.csuporka.mobile.resources.icon_out
import com.prekogdevs.csuporka.mobile.resources.icon_pen
import com.prekogdevs.csuporka.mobile.resources.icon_plus
import com.prekogdevs.csuporka.mobile.resources.icon_plusc
import com.prekogdevs.csuporka.mobile.resources.icon_qr
import com.prekogdevs.csuporka.mobile.resources.icon_refresh
import com.prekogdevs.csuporka.mobile.resources.icon_scan
import com.prekogdevs.csuporka.mobile.resources.icon_search
import com.prekogdevs.csuporka.mobile.resources.icon_spinner
import com.prekogdevs.csuporka.mobile.resources.icon_trash
import com.prekogdevs.csuporka.mobile.resources.icon_user
import com.prekogdevs.csuporka.mobile.resources.icon_users
import com.prekogdevs.csuporka.mobile.resources.icon_warn
import com.prekogdevs.csuporka.mobile.resources.illustration_basket
import com.prekogdevs.csuporka.mobile.resources.illustration_basket_dark
import com.prekogdevs.csuporka.mobile.resources.illustration_bell
import com.prekogdevs.csuporka.mobile.resources.illustration_bell_dark
import com.prekogdevs.csuporka.mobile.resources.illustration_offline
import com.prekogdevs.csuporka.mobile.resources.illustration_offline_dark
import com.prekogdevs.csuporka.mobile.resources.illustration_pot
import com.prekogdevs.csuporka.mobile.resources.illustration_pot_dark
import com.prekogdevs.csuporka.mobile.resources.illustration_pot_fill
import com.prekogdevs.csuporka.mobile.resources.illustration_pot_fill_dark
import com.prekogdevs.csuporka.mobile.resources.logo_pot
import com.prekogdevs.csuporka.mobile.resources.logo_pot_dark
import com.prekogdevs.csuporka.mobile.resources.wordmark
import com.prekogdevs.csuporka.mobile.resources.wordmark_dark
import com.prekogdevs.csuporka.mobile.resources.wordmark_large
import com.prekogdevs.csuporka.mobile.resources.wordmark_large_dark
import org.jetbrains.compose.resources.DrawableResource

/**
 * Every image exported from the Figma design system (D9), named after Figma in camelCase:
 * `cart` is Icon/cart, `Category.fozelek` is Icon/Category/fozelek. Draw them with `painterResource`.
 *
 * The icons, the category icons, the Box Mark states and the Decor symbols have one color and take
 * the caller's `tint`. The illustrations, the logo and the wordmarks have several colors and are
 * drawn untinted; their getters pick the dark file under the dark theme. "Icon/trashh" is a
 * duplicate of Icon/trash and is not exported (D27).
 */
internal object CsuporkaIcons {
    val cart: DrawableResource = Res.drawable.icon_cart
    val user: DrawableResource = Res.drawable.icon_user
    val back: DrawableResource = Res.drawable.icon_back
    val chev: DrawableResource = Res.drawable.icon_chev
    val close: DrawableResource = Res.drawable.icon_close
    val pen: DrawableResource = Res.drawable.icon_pen
    val trash: DrawableResource = Res.drawable.icon_trash
    val search: DrawableResource = Res.drawable.icon_search
    val plus: DrawableResource = Res.drawable.icon_plus
    val link: DrawableResource = Res.drawable.icon_link
    val ext: DrawableResource = Res.drawable.icon_ext
    val clip: DrawableResource = Res.drawable.icon_clip
    val bell: DrawableResource = Res.drawable.icon_bell
    val book: DrawableResource = Res.drawable.icon_book
    val qr: DrawableResource = Res.drawable.icon_qr
    val scan: DrawableResource = Res.drawable.icon_scan
    val users: DrawableResource = Res.drawable.icon_users
    val out: DrawableResource = Res.drawable.icon_out
    val clock: DrawableResource = Res.drawable.icon_clock
    val warn: DrawableResource = Res.drawable.icon_warn
    val info: DrawableResource = Res.drawable.icon_info
    val cam: DrawableResource = Res.drawable.icon_cam
    val refresh: DrawableResource = Res.drawable.icon_refresh
    val lock: DrawableResource = Res.drawable.icon_lock
    val plusc: DrawableResource = Res.drawable.icon_plusc
    val spinner: DrawableResource = Res.drawable.icon_spinner
    val google: DrawableResource = Res.drawable.icon_google
    val apple: DrawableResource = Res.drawable.icon_apple

    /** Icon/Category/…: one per recipe category. */
    object Category {
        val fozelek: DrawableResource = Res.drawable.icon_category_fozelek
        val hus: DrawableResource = Res.drawable.icon_category_hus
        val hal: DrawableResource = Res.drawable.icon_category_hal
        val rizs: DrawableResource = Res.drawable.icon_category_rizs
        val krumpli: DrawableResource = Res.drawable.icon_category_krumpli
        val teszta: DrawableResource = Res.drawable.icon_category_teszta
    }

    /** Decor/…: the hand-drawn lines. */
    object Decor {
        /** Decor/Squiggle */
        val squiggle: DrawableResource = Res.drawable.decor_squiggle
        /** Decor/Nav Underline */
        val navUnderline: DrawableResource = Res.drawable.decor_nav_underline
        /** Decor/Avatar Ring */
        val avatarRing: DrawableResource = Res.drawable.decor_avatar_ring
        /** Decor/Sheet Handle */
        val sheetHandle: DrawableResource = Res.drawable.decor_sheet_handle
        /** The tape of the Today Row's sticky note; draw it in the tape color. */
        val tape: DrawableResource = Res.drawable.decor_tape
    }

    /** The states of the Box Mark component. */
    object BoxMark {
        /** State=Empty */
        val empty: DrawableResource = Res.drawable.box_mark_empty
        /** State=Checked */
        val checked: DrawableResource = Res.drawable.box_mark_checked
        /** State=Missing */
        val missing: DrawableResource = Res.drawable.box_mark_missing
    }

    /** Illustration/…: the 120-point pictures of the empty and loading states. */
    object Illustration {
        /** Illustration/Pot */
        val pot: DrawableResource
            @Composable @ReadOnlyComposable get() = themed(Res.drawable.illustration_pot, Res.drawable.illustration_pot_dark)
        /** Illustration/Basket */
        val basket: DrawableResource
            @Composable @ReadOnlyComposable get() = themed(Res.drawable.illustration_basket, Res.drawable.illustration_basket_dark)
        /** Illustration/Bell */
        val bell: DrawableResource
            @Composable @ReadOnlyComposable get() = themed(Res.drawable.illustration_bell, Res.drawable.illustration_bell_dark)
        /** Illustration/Pot Fill */
        val potFill: DrawableResource
            @Composable @ReadOnlyComposable get() = themed(Res.drawable.illustration_pot_fill, Res.drawable.illustration_pot_fill_dark)
        /** Illustration/Offline */
        val offline: DrawableResource
            @Composable @ReadOnlyComposable get() = themed(Res.drawable.illustration_offline, Res.drawable.illustration_offline_dark)
    }

    /** Logo/Pot */
    val logoPot: DrawableResource
        @Composable @ReadOnlyComposable get() = themed(Res.drawable.logo_pot, Res.drawable.logo_pot_dark)

    /** Wordmark */
    val wordmark: DrawableResource
        @Composable @ReadOnlyComposable get() = themed(Res.drawable.wordmark, Res.drawable.wordmark_dark)

    /** Wordmark Large */
    val wordmarkLarge: DrawableResource
        @Composable @ReadOnlyComposable get() = themed(Res.drawable.wordmark_large, Res.drawable.wordmark_large_dark)
}

@Composable
@ReadOnlyComposable
private fun themed(light: DrawableResource, dark: DrawableResource): DrawableResource =
    if (CsuporkaTheme.isDark) dark else light
