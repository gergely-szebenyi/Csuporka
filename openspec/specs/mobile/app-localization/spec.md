# app-localization Specification

## Purpose

Defines the language of the text the app shows, and that this text is kept apart from the code so that a translation can be added later without changing code.

## Requirements

### Requirement: The app shows Hungarian text

Every text the app shows to the user SHALL be in Hungarian, whatever language the device is set to.

#### Scenario: Device set to English
- **GIVEN** a device whose language is English
- **WHEN** the app is launched
- **THEN** the tab labels read Bevásárlás, Tervező and Profil

### Requirement: User-facing text comes from string resources

Every text the app shows to the user SHALL come from the app's string resources, with Hungarian as the default language. No user-facing text SHALL be written in code, so that adding a translation needs no code change.

#### Scenario: Adding a translation
- **WHEN** a translated copy of the string resources is added for another language
- **THEN** a device set to that language shows the translated text, and no code changes were needed for it

#### Scenario: Text written in code
- **WHEN** the app's shared code is searched for user-facing text outside the string resources
- **THEN** none is found
