# Buckshot and Crosses

A native Android adaptation of Buckshot and Crosses, which gives a Buckshot Roulette flavour to
classic noughts and crosses.

Original Web Project: [Buckshot and Crosses](https://github.com/TotalDwarf03/buckshot-and-crosses)

This project was created as part of IS3S664 - Advanced Internet and Mobile Computing at the
University of South Wales (USW).

The curriculum for the module can be found
here: [IS3S664 - Advanced Internet and Mobile Computing](https://curriculum.southwales.ac.uk/Module/Details?moduleId=MOD009108)

## Getting Started

To get started with the project, clone down the repository and open it in Android Studio.
Alternatively, if on an android device, the playable APK is available within the releases for this
project.

## Disclaimers

### Documentation

Since this is a rebuild of the web game, documentation around the game itself (i.e. dealer logic /
items)
is a lot more sparse. The documentation within `/docs` will be mainly related to the Kotlin /
Android specific implementation.

If you want more information about the game, please see the original project repository linked
above.

### Accessibility and Support

**Please Note:** This game only supports playing in portrait. Accessibility and compatibility
with a range of devices has not been fully considered or tested.

This game has been developed using Android Studio's Medium Phone which is 1080 x 2400px.
Additionally, this has been play tested using a OnePlus 13, being 1440 x 3168px.

## About the Game

Buckshot and Crosses is a single-player game that combines a 3×3 Noughts and Crosses board with a
shotgun loaded with random X, O, and blank shells. The player and the dealer take turns firing at
empty squares; the shooter who completes a line of three matching marks wins the round.

The player must win 2 rounds to win the game. The player starts with two health points and can
collect single-use items to change the odds.

Simply click `Start Game` to begin playing.

> Further information about the game and its mechanics can be found in the original web version of
> the project linked above.

## CI

> **Note:** All commands ran in CI are available via a Makefile at the root of the repository.
> Run `make` to see all the available commands.

### Kotlin / Android

The [CI workflow](.github/workflows/ci.yml) runs four independent jobs on pull
requests, pushes to `main`, and manual dispatch:

- Running tests
- Verifying the project builds
- Linting
- Formatting

The workflow will only run when changes are made in the `app` or `gradle` directories,
or to the workflow itself.

The workflow passes when all four jobs succeed. A failed check fails its job
and the workflow.

CI uses Temurin JDK 25, Android SDK platform 37, and the project's Gradle wrapper.
Gradle dependencies are cached using `gradle/actions/setup-gradle`.

Run the commands below from the repository root with JDK 25 and Android SDK
platform 37 installed. Configure the SDK location through Android Studio's
`local.properties` or the `ANDROID_HOME` environment variable. On Windows, use
`gradlew.bat` instead of `./gradlew`.

#### Testing

Local unit tests use **JUnit 4**, run through the Android Gradle Plugin. They run
on the JVM without an emulator:

```sh
./gradlew :app:testDebugUnitTest
```

Instrumented device tests in `app/src/androidTest` are not run by CI.

#### Project Build

The **Android Gradle Plugin** compiles Kotlin code and packages resources into a
debug APK:

```sh
./gradlew :app:assembleDebug
```

This job does not create or publish a release build.

#### Linting

**Android Lint**, provided by the Android Gradle Plugin, checks for Android
correctness, accessibility, performance, and resource issues:

```sh
./gradlew :app:lintDebug
```

#### Formatting

**Spotless** uses **ktlint** to enforce formatting for Kotlin source files and
Gradle Kotlin scripts. The configuration in `build.gradle.kts` allows
capitalised function names for `@Composable` functions.

Check formatting without modifying files, as CI does:

```sh
./gradlew spotlessCheck
```

Apply formatting fixes locally:

```sh
./gradlew spotlessApply
```

Review and stage the resulting changes before committing. Android Studio's
built-in formatter may differ from these rules; Spotless is the source of truth
for CI.

### Publishing

The project makes use of a [release-apk workflow](./.github/workflows/release-apk.yml) to build and
publish the application to GitHub Releases.

A new release can be triggered by tagging and pushing said tag to remote.
The tag must be in the format `vX.Y.Z` inline with semantic versioning.

```bash
git tag v1.0.0
git push origin v1.0.0
```

#### APK Signing

The release workflow expects four GitHub Actions repository secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

These are used to sign the APK, verifying that its contents are actually from this project.

To get these secrets:

1. Create a signing keystore (if you do not already have one):

    ```bash
    keytool -genkeypair \
      -v \
      -keystore release-keystore.jks \
      -storetype JKS \
      -alias release \
      -keyalg RSA \
      -keysize 2048 \
      -validity 10000
    ```

2. Inspect the keystore and confirm the alias:

    ```bash
    keytool -list -v -keystore release-keystore.jks
    ```

   Set `ANDROID_KEY_ALIAS` to the `Alias name` shown in the output.

3. Encode the keystore for GitHub Secrets:

    ```bash
    base64 -w 0 release-keystore.jks
    ```

   If your `base64` command does not support `-w`, use:

    ```bash
    base64 release-keystore.jks | tr -d '\n'
    ```

   Use the command output as `ANDROID_KEYSTORE_BASE64`. The password values you entered when
   creating
   the keystore are used for `ANDROID_KEYSTORE_PASSWORD` and `ANDROID_KEY_PASSWORD`.

4. These secrets can then be added to GitHub.

### Docs / Markdown

Markdownlint is used to ensure documentation is consistently formatted.
This is run via GitHub Actions and is defined in
the [Markdownlint workflow](.github/workflows/markdownlint.yml).

To run Markdownlint locally, you will need to have Node.js and npm installed.
You can then run Markdownlint using the following command:

```bash
npx markdownlint . --fix
```

This will lint all Markdown files in the project and automatically fix any issues that can be fixed.

## AI Usage Disclaimer

AI has been used in this project to assist in the following areas:

- Art and graphics generation (i.e. game assets, branding, etc.)

Everything else has been implemented by hand.

## Credits and Acknowledgements

- Game inspired
  by [Buckshot Roulette](https://store.steampowered.com/app/2835570/Buckshot_Roulette/), developed
  by Mike Klubnika.
- Audio and music largely taken from Buckshot Roulette, alongside some non-copyrighted sound
  effects.
- [Markdownlint-cli](https://github.com/igorshubovych/markdownlint-cli)
