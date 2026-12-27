# devcrocod portfolio

Personal site of [devcrocod](https://github.com/devcrocod). Built with Compose Multiplatform targeting Kotlin/Wasm.

Live: https://gorgulov.com

## Stack

- Kotlin Multiplatform (Wasm/JS target only)
- Compose Multiplatform + Material 3
- [Haze](https://github.com/chrisbanes/haze) for blur effects

## Run locally

Requires JDK 21 or newer (CI builds with JDK 25).

```sh
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

Then open the URL Gradle prints (usually http://localhost:8080).

## Test

```sh
./gradlew :composeApp:wasmJsBrowserTest
```

The tests run in headless Chrome, which has to be installed.

## Build

```sh
./gradlew :composeApp:wasmJsBrowserDistribution
```

Output goes to `composeApp/build/dist/wasmJs/productionExecutable`. Compiler warnings fail the build.

If Gradle stops with "Lock file was changed", a dependency change has reached the npm side:
run `./gradlew kotlinWasmUpgradeYarnLock`. The lock file is local and is not committed.

## Deploy

A push to `master` tests and builds the site and publishes it to GitHub Pages; a failed test stops the publication.
Pull requests are tested and built too. Both workflows are in `.github/workflows`.

The app is a single page with its own router. So that a direct link such as `/work` or `/project/koog`
answers 200 instead of falling back to `404.html`, the deploy step copies `index.html` once per route.
