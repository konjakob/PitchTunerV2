fastlane documentation
----

# Installation

Make sure you have the latest version of the Xcode command line tools installed:

```sh
xcode-select --install
```

For _fastlane_ installation instructions, see [Installing _fastlane_](https://docs.fastlane.tools/#installing-fastlane)

# Available Actions

## Android

### android screenshots

```sh
[bundle exec] fastlane android screenshots
```

Build the app and the test APK, then take screenshots on the running emulator

### android version_codes

```sh
[bundle exec] fastlane android version_codes
```

Upload only the screenshots to Google Play

Show the version codes of the releases in a track (default: production)

### android upload_screenshots

```sh
[bundle exec] fastlane android upload_screenshots
```

Upload only the screenshots to Google Play

Usage: bundle exec fastlane upload_screenshots version_code:12 [track:production]

----

This README.md is auto-generated and will be re-generated every time [_fastlane_](https://fastlane.tools) is run.

More information about _fastlane_ can be found on [fastlane.tools](https://fastlane.tools).

The documentation of _fastlane_ can be found on [docs.fastlane.tools](https://docs.fastlane.tools).
