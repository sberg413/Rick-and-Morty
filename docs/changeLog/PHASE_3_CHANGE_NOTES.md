# Phase 3 change notes

Review scope covers the working tree after the Glide checkpoint at `4781db9`. The [dependency audit](../plans/DEPENDENCY_AUDIT.md) records the build history and verification results.

**Start with the missing pagination key.** This is the main runtime behavior change. The other production edit enables schema export. The tests check what happens to cached data, paging results and dependency injection when the libraries that generate code change.

## Why these changes arrived together

Room 2.6.1 failed while processing a DAO query under KSP2. Moving to Room 2.8.5 also brought in Paging 3.3.2 through `room-paging`. The old test helper stopped compiling, so the project aligned Paging runtime, Compose and testing at 3.3.2. Hilt 2.61 now uses KSP 2.3.15 for both app and Android test code, which allowed removal of KAPT. The larger Paging upgrade remains in Phase 5.

## 1. What happens when the next page is unknown?

[RemoteKeyDao.kt](../../app/src/main/java/com/sberg413/rickandmorty/data/local/dao/RemoteKeyDao.kt) looks up a pagination key by name and status. The SQL can return no row. The previous return type promised a `RemoteKey` for every lookup, which can cause Room’s generated Kotlin code to throw on an empty result. Returning `RemoteKey?` makes that case explicit. The query and stored columns are unchanged.

[CharacterRemoteMediator.kt](../../app/src/main/java/com/sberg413/rickandmorty/data/remote/CharacterRemoteMediator.kt) now handles three outcomes when Paging asks to append results.

| Lookup result | What the app does |
| --- | --- |
| No row for the current filters | Stops appending without making a network request. This is the new behavior. |
| Row exists, but `nextKey` is null | Stops at the end of the list, as before. |
| Row contains a page number | Requests that page, as before. |

**Why this matters**

A missing key means the app has no page number to follow. It does not prove the server has no more results. The mediator reports the end of pagination for that append. A refresh still starts at page 1 and can restore the key. This avoids guessing a page or silently restarting the list.

[CharacterRemoteMediatorTest.kt](../../app/src/test/java/com/sberg413/rickandmorty/data/remote/CharacterRemoteMediatorTest.kt) adds two JVM tests.

- `appendWithoutRemoteKeyStopsWithoutRequestingAPage` starts with an empty database and checks that append succeeds, signals the end of pagination, makes no API call and leaves the character table empty.
- `failedRefreshPreservesCachedRowsAndRetryDoesNotDuplicateThem` loads one character, simulates an offline refresh with an `IOException`, then retries successfully. It checks that the same single row survives both the failure and retry. This protects existing cache behavior during the Room upgrade.

## 2. Can existing installations keep their cached data?

[AppDatabase.kt](../../app/src/main/java/com/sberg413/rickandmorty/data/local/db/AppDatabase.kt) removes `exportSchema = false`. The [app build script](../../app/build.gradle.kts) tells Room where to write the schema. **The database stays at version 1.** The two new artifacts answer different review questions.

| Artifact | What it establishes |
| --- | --- |
| [Version 1 schema](../../app/schemas/com.sberg413.rickandmorty.data.local.db.AppDatabase/1.json) | The exported database structure matched byte for byte under Room 2.6.1 and 2.8.5. No schema migration was required. |
| [Populated SQLite fixture](../../app/src/test/resources/room-2.6.1-v1.db) | Room 2.6.1 wrote this test-only file after a simulated refresh. It contains a sample character and a key pointing to page 2. Keeping the original file lets future tests exercise an older database. |

[AppDatabaseTest.kt](../../app/src/test/java/com/sberg413/rickandmorty/data/local/db/AppDatabaseTest.kt) copies the fixture to a temporary database, opens it with the upgraded Room library and reads both records through the DAOs. It checks the full character and the key for the unfiltered list, then deletes the temporary copy. A destructive recreation would lose those rows and fail the assertions. Keep the fixture tied to Room 2.6.1 so the compatibility check remains meaningful.

## 3. Why was the Paging test helper deleted?

The removed `PagingDataExt.kt` implemented a custom collector using `PagingDataDiffer`, `DifferCallback` and `NullPaddedList`. Those references failed to compile with Paging 3.3.2.

[MainViewModelTest.kt](../../app/src/test/java/com/sberg413/rickandmorty/ui/main/MainViewModelTest.kt) now wraps the selected emission in `flowOf(...)` and calls Paging’s `asSnapshot()` test API. The initial list, name filter and status filter tests still compare the same expected characters and verify the same repository arguments and call counts. No production ViewModel or filter logic changed.

## 4. Did Hilt generate the Android test components?

[TestRepositoryModuleTest.kt](../../app/src/androidTest/java/com/sberg413/rickandmorty/di/TestRepositoryModuleTest.kt) runs on Android and asks Hilt to inject both repository interfaces. It verifies that the existing [test module](../../app/src/androidTest/java/com/sberg413/rickandmorty/di/TestRepositoryModule.kt) supplies the character and location test implementations. This catches missing test bindings or accidental use of production repositories after moving from `kaptAndroidTest` to `kspAndroidTest`.

Previously the connected test task could succeed with zero tests. The new test ran and passed on a Pixel 10 API 36 emulator both before and after KAPT removal.

## Verification and limits

The Phase 3 run passed debug and release builds, both lint variants, benchmark APK assembly and configuration-cache reuse. JVM results rose from 44 to 47 passes with one skip. The minified app opened Morty Smith’s details, displayed Citadel of Ricks and returned to the list. The unsigned APK grew by 86,044 bytes compared with the Glide checkpoint.

The offline retry test uses a simulated failure. Manual offline retry and forced pagination remain open. The existing Windows managed benchmark failure prevents a performance comparison, and the JaCoCo mismatch for `RickMortyApplication` persists.
