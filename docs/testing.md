# Testing

## Unit and UI tests

Tests in `composeApp/src/commonTest` are written once and run on every platform:

| Platform | Task | Notes |
| --- | --- | --- |
| Desktop | `:composeApp:jvmTest` | Quickest |
| Android | `:composeApp:testAndroidHostTest` | Robolectric, no emulator needed |
| iOS | `:composeApp:iosSimulatorArm64Test` | Needs a Mac with Xcode |

Screen tests use real ViewModels with fake repositories and a fake AI. Navigation tests run the whole app through Koin with the same fakes. New UI tests should extend `UiTest` and use `setAppContent`, so they never use the network.

## Screenshot tests

Roborazzi captures the `@Preview`s in the `ui` package on all three platforms. Reference images are in `composeApp/screenshots/<androidHostTest|jvm|iosSimulatorArm64>`.

```shell
# Fails if the UI changed
./gradlew :composeApp:verifyRoborazziAndroidHostTest :composeApp:verifyRoborazziJvm :composeApp:verifyRoborazziIosSimulatorArm64
# Updates the reference images after an intended UI change
./gradlew :composeApp:recordRoborazziAndroidHostTest :composeApp:recordRoborazziJvm :composeApp:recordRoborazziIosSimulatorArm64
```

When adding a preview:

- Use `@PreviewLightDark` to capture both themes.
- Wrap it in `PreviewTheme`, which adds a background and bundled avatars (characters 1-3), so no images load from the network.
- Don't pass `placeholder` or `error` painters to `AsyncImage`: they replace the bundled avatars in screenshots. Put a `.background()` behind the image instead; it shows while the image loads.
- Make it `internal` and add it to `composeApp/src/iosTest/.../PreviewScreenshotTest.kt`. Android and desktop find previews automatically, but iOS can't.

## Static analysis

```shell
./gradlew spotlessCheck detekt   # what CI runs
./gradlew spotlessApply          # fixes most formatting issues
```
