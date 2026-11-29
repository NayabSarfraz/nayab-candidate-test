# Introduction
Welcome to Yoti's code challenge project. This repository contains an Android application with some basic functionality
to support the development of the code test required during the hiring process for an Android developer in Yoti.

# The challenge
A candidate have to add the required code in this project to implement the following feature:

- When the user open the app, we need to display a list of crypto currency assets (see CoincapService and AssetsApiData),
  displaying the asset name and symbol.

- When the user tap on an asset, we navigate to a new Fragment where we need to display detailed view of one Market (see CoincapService and MarketsApiData) 
  that has the selected crypto currency as the "baseId", and has the highest volume transacted in the last 24 hours ("volumeUsd24Hr").
  The information to display in this view is:
  + Exchange ID
  + Rank
  + Price
  + Updated date with the format "Day/Month/Year"

# Guideline
The candidate is free to implement the solution in any way that consider appropriated but bear in mind that we 
in Yoti love well designed, clear and simple code. SOLID principles and Clean Architecture are fundamental concepts in our development philosophy.

Below some points and tips that we evaluate:
- The functionality needs to be testable, and adding different types of tests as the candidate consider appropriated is not only a very positive bonus but almost a requirement. The absence of tests can be a very strong factor to fail this exercise.
- The presentation layer can be implemented following any of the industry well known patterns: MVVM, MVP, etc. 
  Although is not mandatory, using one of these paradigms is a positive point in the evaluation.
- Use any third party library not included in the project if needed.
- The webserver API used in this exercise can frequently return errors when many requests (sometimes just a few) are performed from the same IP address. Take this into account as part of the exercise to treat errors properly.

# How to submit the code challenge to Yoti
- The candidate can checkout the project locally and push to a newly created repo with public permissions so we can access it (please DO NOT use Fork button from github). Alternatively, you can clone the project and send the recruiter the updated project in a zip file.
 
# Reference links
- Coincap API: https://docs.coincap.io/

---
# Solution
A two-screen app: a list of crypto assets, and the highest-volume market of the asset you tap.

## Configuration

**Built with Android Studio Rabbit 2 | 2026.2.2 Patch 1, AGP 9.5.3, Gradle 9.8.0, Kotlin 2.4.21 and JDK 17. The app targets SDK 37.**

Please copy `local.properties.sample` to `local.properties` (git-ignored) and set `COIN_API_KEY` and
`COIN_API_BASE_URL` (the CoinCap v3 base URL, with a trailing slash).

## Architecture
Clean Architecture, with an MVI-style presentation layer (state down, actions up).

- **data**: Retrofit service, DTO mappers, `ErrorHandler`, repository, Paging 3 source.
- **domain**: models, repository interface, use cases.
- **presentation**: Compose screens in Fragments. Each ViewModel exposes the screen state and an `onAction` for input such as `Retry`.
- **common**: small shared helpers (formatters, icon URL).

**Decisions:**

- **No nulls reach the UI.** Mappers drop rows missing essential fields and turn optional ones into empty text.
- **Errors.** Every failure becomes an `AppError` (`Network`, `RateLimited`, `Client`, `Server`, `Unexpected`) shown with a message and a Retry button. This covers the API's rate limiting, including while scrolling (the loaded assets stay and the message appears at the end of the list).
- **Top market.** The use case requests the first 100 markets and picks the highest `volumeUsd24Hr`. The docs don't state an order, but in Postman (limits 100, 2000 and 10000) the markets always came back highest volume first, so based on that observation 100 is enough. 

## Testing

96 tests, using fakes instead of mocks:

- **Unit (62):** mappers, repository, a `MockWebServer` contract test, paging source, use cases, ViewModels (Turbine) and formatters.
- **UI (Compose, instrumented):** each screen state and component, with no test tags.
- **End-to-end (Hilt, instrumented):** navigation, rotation and a full journey, with a fake repository.
- **Screenshot (5):** Roborazzi. Run `./gradlew verifyRoborazziDebug` to check them and `./gradlew recordRoborazziDebug` to update the images.

## Versioning and Git usage

V1 (`v1.0`) contains everything the challenge asks for: the assets list with name and symbol, the top-volume market details, error handling for the API's rate limiting, and tests. The assets list in V1 is deliberately basic (one request for the first 20 assets). V2 (`v2.0`) improves on it with pagination (Paging 3), a new color theme, the AGP 9 / Kotlin 2.4 / SDK 37 upgrade, and screenshot tests.
- **Branches:** `main` holds released versions and `development` is the integration branch. Work happens on short-lived branches with a type prefix: `chore/` (project setup), `feat/` (features), `fix/` (bug fixes), `refactor/`, and `test/`.
- **Releases:** I cut a `release/vX.0` branch from `development` for the final changes (README, last fixes), merge it into `main` with a merge commit, tag it (`v1.0`, `v2.0`), and then merge `main` back into `development`.
- **Commits:** each commit has a short imperative title and a bullet-list description, and does one thing, for example "Add markets data flow from API to ViewModel".
- **Bugs found after a feature were fixed on their own branches** (for example `fix/repeated-market-symbol-icon`) so the history shows what was fixed and why.


## Notes 📝
**Timeline:** I have worked on this assignment, over several short sessions rather than one continuous block of time.

**1. Code Limitations:**

- API paths and query parameter names are string literals in `CoinCapService`, not constants.
- Screenshot tests run on Android 35. The app builds and targets SDK 37, but running the screenshot tests on 37 needs Java 21, and the project builds with Java 17.
- Light theme only, with no dark mode.

**2. Choices I would re-think:**

- Kept Gson because it was already in the project. Moshi suits Kotlin better, since Gson can silently put `null` into non-nullable properties. I contained this by making all DTO fields nullable and validating them in the mappers.

**3. Choices that are not an oversight:**

- I chose an XML-to-Compose migration over a fresh Compose-only app with a navigation graph, for the continuity of the project code. The Activity, Fragments and `FragmentManager` navigation stay, and the screens are Compose inside them.
- Continued with colors.xml instead of introducing Jetpack Compose Color file.
- `FakeCoinRepository` exists twice, once for unit tests and once for instrumented tests. Sharing one would need extra Gradle test-fixtures setup.
- The project is a single module with separation of concerns done at the package level (`data`/`domain`/`presentation`/`common`) rather than true Gradle modules, to avoid the extra time cost of module wiring and per-module test setup. For a larger, real-world product I'd modularise based on what's actually shared - e.g. a feature reused across multiple apps in the company would become its own module, and the design system would become its own shared/core module usable across projects.
- Kept `DateFormatter` and `CurrencyFormatter` in `common`. They started in the data layer for a screen listing all 100 markets, and when I dropped that screen the use case needed them, so `common` is a neutral place that any layer can use without breaking the dependency direction. Formatting is a presentation concern, so the next step would be moving it there with a small UI model.


### AI Usage
I used AI for discussions across project. The parts below were generated entirely by AI prompts:
- The color palette and design update.
- `DateFormatter` and `CurrencyFormatter`.
- `AssetsPagingTest`.
- Converting the assets list from a manual implementation to Paging 3.
- The Gradle/SDK upgrade and fixing the resulting compilation errors.
- `AppToolbar`, `ContentCard`, `ErrorView` and `SymbolAvatar`.

