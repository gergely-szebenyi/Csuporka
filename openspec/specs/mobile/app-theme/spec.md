# app-theme Specification

## Purpose

Defines how the whole app looks and adapts to the device: light and dark following the system, the Figma fonts and large text, the small-phone sizes, drawing behind the system bars, and reduced motion.

## Requirements

### Requirement: The app follows the system's light or dark setting

The app SHALL show its light theme when the device is set to light mode and its dark theme when the device is set to dark mode, on Android and iOS, as the Figma file named in `mobile/AGENTS.md` draws every screen in both modes. The app SHALL offer no setting of its own for this.

#### Scenario: Device in dark mode
- **GIVEN** a device set to dark mode
- **WHEN** the app is launched
- **THEN** the app shows its dark theme

#### Scenario: Mode changed while the app is open
- **GIVEN** the app is open in its light theme
- **WHEN** the user switches the device to dark mode
- **THEN** the app shows its dark theme without being restarted, on the same screen and tab

### Requirement: The app's look comes from the Figma design system

The app's colors, text styles, spacing, corner radii, shadows and strokes SHALL be the ones defined on the Figma page "🍯 Design System" (section "Alapok", node `66:440`), in both modes. A screen SHALL NOT use a color, size or font that the design system does not define.

#### Scenario: A color on screen
- **WHEN** any color on any of the app's screens is compared with the design system
- **THEN** it is one of the design system's colors for the current mode

### Requirement: The app shows its text in the Figma fonts on every device

The app SHALL show its text in the fonts the Figma design system uses, on every Android and iOS device, whether or not the device has these fonts installed.

#### Scenario: Device without the fonts
- **GIVEN** a device that has none of the design system's fonts installed
- **WHEN** the app shows a tab label
- **THEN** the label is drawn in the design system's font, not in the device's system font

### Requirement: Text follows the system text size without a limit

The app's text SHALL grow and shrink with the device's text size setting, with no upper limit. Rows and controls SHALL grow with their text, so that no text is cut off or overlaps other content. The one exception is a tab's label in the bottom bar or the rail: it SHALL stay on one line and shrink just enough to fit its tab when it would be wider than the tab.

#### Scenario: Largest text size
- **GIVEN** a device set to its largest text size
- **WHEN** the app shows a screen with a bottom bar
- **THEN** every label is fully visible, and the bar is taller than at the default text size

### Requirement: Narrow phones use the small-phone sizes

When the window is narrower than 380dp, the app SHALL use the design system's small-phone sizes (the "Small" and "Compact" variants in Figma). From 380dp it SHALL use the default sizes. The tablet layout from 600dp is set by `mobile/app-navigation`.

#### Scenario: Small phone
- **GIVEN** a window 360dp wide
- **WHEN** the app shows the bottom bar
- **THEN** the bar uses the small-phone size

#### Scenario: Large phone
- **GIVEN** a window 393dp wide
- **WHEN** the app shows the bottom bar
- **THEN** the bar uses the default size

#### Scenario: Width exactly at the boundary
- **GIVEN** a window 380dp wide
- **WHEN** the app shows the bottom bar
- **THEN** the bar uses the default size

### Requirement: The app draws behind the system bars

On Android and iOS, the app's background SHALL reach behind the status bar and the system navigation bar or home indicator. The app's content and controls SHALL stay clear of these bars and of display cutouts.

#### Scenario: Status bar over the paper
- **WHEN** a tab's screen is shown
- **THEN** the screen's background is visible behind the status bar, and no text or control lies under it

#### Scenario: Bottom bar above the home indicator
- **GIVEN** an iPhone with a home indicator
- **WHEN** the bottom bar is shown
- **THEN** the bar's items are above the home indicator

### Requirement: The status bar icons match the theme

The status bar's icons SHALL be dark while the app shows its light theme and light while it shows its dark theme.

#### Scenario: Dark theme
- **GIVEN** the device is in dark mode
- **WHEN** the app is shown
- **THEN** the status bar's clock and icons are light

### Requirement: Reduced motion makes the animations instant

When the device asks for reduced motion (animations turned off on Android, Reduce Motion on iOS), every animation of the app's shared components SHALL be replaced by an instant change to the end state.

#### Scenario: Sheet with reduced motion
- **GIVEN** the device asks for reduced motion
- **WHEN** a sheet is opened
- **THEN** the sheet appears in its open position at once, without sliding up

#### Scenario: Sheet without reduced motion
- **GIVEN** the device does not ask for reduced motion
- **WHEN** a sheet is opened
- **THEN** the sheet slides up into its open position in 250 ms
