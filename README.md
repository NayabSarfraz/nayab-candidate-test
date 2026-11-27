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

# Solution (V1)

The app lists crypto assets (name and symbol). Tapping an asset opens the market with the highest 24h volume,
showing Exchange ID, Rank, Price and the updated date (`dd/MM/yyyy`).

## Configuration

Copy `local.properties.sample` to `local.properties` (git-ignored) and set `COIN_API_KEY`
and `COIN_API_BASE_URL` (the CoinCap v3 base URL with a trailing slash.

## Architecture

- **data**: Retrofit service, DTO mappers, `ErrorHandler`, repository implementation.
- **domain**: models, repository interface, use cases.
- **presentation**: Compose screens in Fragments, one `ViewModel` per screen exposing a sealed UI state
  (`Loading`, `Content`/`Data`, `Empty`, `Error`) and an `onAction` for user input such as `Retry`.
- **common**: small shared helpers (formatters, icon URL).

**Decisions:**

- **No nulls reach the UI.** Mappers drop rows missing the essential fields and turn optional ones into empty text.
- **Error handling.** Failures become an `AppError` (`Network`, `RateLimited`, `Client`, `Server`, `Unexpected`)
  shown with a message and a Retry button. This covers the API's rate limiting.
- **Top market.** The use case requests the first 100 markets of the asset and picks the highest `volumeUsd24Hr`.
  The API docs don't state an order, but in Postman, with limits of 100, 2000 and 10000, the markets came back in the
  same order every time, highest volume first and lowest at the end. Based on that observation, the first 100 are
  enough. The explicit maximum in the use case keeps the result correct if the order inside that page changed. If the
  API stopped sorting by volume, the best market could fall outside the first 100. The date uses the device time zone.

## Testing

86 tests: 63 unit and 23 instrumented.

**Unit tests** (`./gradlew testDebugUnitTest`)

- Mappers: DTO to model, dropped rows, empty fallbacks, numeric precision of the volume.
- Repository: mapping, arguments passed to the service, failure mapping, cancellation.
- Contract test with `MockWebServer`: the real request path and query, the API key header, a real response body, and
  how HTTP errors reach the `ErrorHandler`.
- Use cases: top market selection (highest volume), price and date formatting, empty and failure results.
- ViewModels: state transitions (`Loading` -> result, `Retry`), tested with Turbine, and the base id argument.
- Formatters and error message mapping.

**Instrumented tests** (`./gradlew connectedDebugAndroidTest`)

- Compose UI tests for each screen state and each component, using text and content descriptions (no test tags).
- Hilt tests that replace the repository with a fake: navigation (asset -> markets, both back paths, error and
  Retry), rotation (state survives, nothing is fetched again) and a full journey (failure, Retry, list, market, back).

Fakes are used instead of mocks, so tests check the resulting state rather than how the code calls its dependencies.

## Planned for V2

- Pagination of the assets list
- Screenshot tests
- A refreshed color scheme