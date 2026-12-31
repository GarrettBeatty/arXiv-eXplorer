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

### android test

```sh
[bundle exec] fastlane android test
```

Runs all the tests

### android bundle

```sh
[bundle exec] fastlane android bundle
```

Builds the signed release bundle. Uploads nothing to Google Play

### android check

```sh
[bundle exec] fastlane android check
```

Checks the key and the whole upload with Google Play, without publishing anything

### android internal

```sh
[bundle exec] fastlane android internal
```

Tests, builds, signs and uploads a release to the internal test track

### android screenshotPhone

```sh
[bundle exec] fastlane android screenshotPhone
```



### android screenshot7

```sh
[bundle exec] fastlane android screenshot7
```



### android screenshot10

```sh
[bundle exec] fastlane android screenshot10
```



### android uploadScreenshots

```sh
[bundle exec] fastlane android uploadScreenshots
```



----

This README.md is auto-generated and will be re-generated every time [_fastlane_](https://fastlane.tools) is run.

More information about _fastlane_ can be found on [fastlane.tools](https://fastlane.tools).

The documentation of _fastlane_ can be found on [docs.fastlane.tools](https://docs.fastlane.tools).
