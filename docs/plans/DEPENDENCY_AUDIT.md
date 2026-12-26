# Android dependency audit and modernization plan

**Status** Phase 6 complete and ready for review. Phase 7 UI modernization awaits approval. Managed performance measurements remain open.
Implementation of each subsequent phase requires
explicit user approval.

## Resume here

Read AGENTS.md and check Git status before resuming.
Compare the working tree with this snapshot and
identify the first unfinished phase.

Keep historical targets separate from verified results.

## Implementation constraints

- Obtain explicit user approval before implementing
  each phase.
- Do not automatically proceed to subsequent phases.
- Run appropriate verification after each logical
  group of changes.
- Stop and report unexpected blockers that require
  changes outside the approved scope.
- Update the implementation log with actual changes,
  verification results and outstanding issues.
- Do not commit changes without explicit user approval.

## Implementation log

### Phase 6 networking on December 26, 2026

- Started on `dependencyUpdates` at `b7ec7e3`. Preserved the untracked UI performance plan and portal directory. Phase 0 lacks measured startup and scrolling baselines. Phase 1 cleanup is implemented, with later phases covering device checks. Leave historical checkboxes open pending review.
- JDK 17 baseline with both app builds, both lint tasks, JVM tests, JaCoCo, Android test and benchmark APK assembly and `:app:dependencies` matched Phase 5. Both runtime graphs selected Retrofit and converter-moshi 2.11.0 and OkHttp 4.12.0. JVM tests had 51 passes and 1 skip. Each lint variant had 0 errors and 165 warnings. Coverage was 1,464/1,859 lines and 75/89 classes. Unsigned release measured 9,209,055 bytes.
- Added interceptor-backed HTTP 503, transport failure and in-flight cancellation tests. Only cancellation failed on the original dependencies. OkHttp cancelled the call but handleApiResponse wrapped cancellation. Rethrowing CancellationException restored propagation. `:app:testDebugUnitTest` passed with 54 passes and 1 skip before upgrading.
- Maven Central metadata confirmed Retrofit 3.0.0 and OkHttp BOM 5.5.1. Updated Retrofit and converter-moshi first. `:app:assembleDebug :app:testDebugUnitTest :app:dependencies --configuration releaseRuntimeClasspath` passed with OkHttp and logging-interceptor still at 4.12.0.

- Declared the client explicitly and aligned it and logging-interceptor through the OkHttp BOM. Debug and release runtime graphs select Retrofit and converter-moshi 3.0.0 and OkHttp, okhttp-android and logging-interceptor 5.5.1. Kept Moshi 1.15.2 and KotlinJsonAdapterFactory. CharacterListApi no longer requests a generated adapter. Any KSP migration remains separate.
- Ran `./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease :app:testDebugUnitTest :app:jacocoTestReport :app:assembleDebugAndroidTest :baselineprofile:assembleBenchmarkRelease --continue :app:dependencies --max-workers=2` twice on JDK 17. Both passed with configuration cache reuse on repeat. JVM tests had 54 passes, 1 skip and 0 failures. Each lint variant had 0 errors and 162 warnings, down 3. JaCoCo reported 1,466/1,861 lines and 75/89 classes. The existing RickMortyApplication mismatch persists. Unsigned release measured 9,258,998 bytes, up 49,943 from Phase 5 and 99,232 from Phase 0.
- Targeted a temporary read-only Pixel 9a API 37 via ADB because another emulator was unresponsive. Installed both debug APKs and ran CustomTestRunner directly instead of connectedDebugAndroidTest. One test passed. Signed and verified a local copy of the minified release with the debug key. An emulator System UI warning cleared after selecting Wait. Verified cold launch, HTTPS list and detail parsing, Morty Smith and Citadel of Ricks, Back, pages 2–4, Morty search and Alive filtering. Rapid detail entry, Back and reopening succeeded. The JVM test directly verifies in-flight cancellation. Release navigation alone cannot establish request timing.
- Offline cold launch displayed a DNS error and empty results. After reconnecting, selecting Alive restored rows and pagination. R8 listed HttpLoggingInterceptor as removed and logcat showed no OkHttp entries. Shut down the temporary emulator. No performance measurements.

### Phase 5 Paging on December 21, 2026

- Started on `finalDependencyUpdates` at `35c88a2` with the same tracked tree as Phase 4. Left the untracked UI performance plan untouched. JDK 17 `:app:assembleDebug :app:testDebugUnitTest` reused the 47 passing tests and 1 skip. Gradle dependencyInsight confirmed Paging 3.3.2 in releaseRuntimeClasspath.
- Added tests for failed append and retry through the last page, separate remote keys for a filtered refresh, default empty StateFlow presentation and the transition from a pending request to completed empty results. A one-shot flow did not reproduce the ViewModel's StateFlow behavior. With a delayed repository, the real ViewModel failed to show loading on both 3.3.2 and 3.5.3. Set its initial refresh state explicitly to Loading. The expanded suite passed on 3.3.2 with `:app:testDebugUnitTest --rerun` before the final upgrade.
- Updated the shared Paging version to 3.5.3. Verified runtime and Compose in releaseRuntimeClasspath and paging-testing in debugUnitTestRuntimeClasspath using `:app:dependencyInsight`. Room remains 2.8.5. No schema changes.
- Ran `./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease :app:testDebugUnitTest :app:jacocoTestReport :app:assembleDebugAndroidTest :baselineprofile:assembleBenchmarkRelease --continue --max-workers=2` twice with JDK 17. Both passed with configuration cache reuse on repeat. 51 JVM passes, 1 skip and 0 failures on both Paging versions after the fix. Each lint variant had 0 errors and 165 warnings, down 3 from Phase 4. JaCoCo reported 1,464/1,859 lines and 75/89 classes. The RickMortyApplication mismatch persists. Unsigned release measured 9,209,055 bytes, up 3,748 from Phase 4 and 49,289 from Phase 0. The managed Pixel 6 benchmark dry run passed. No performance measurements.
- On a temporary Pixel 9a API 37 emulator, installed debug and Android test APKs and ran CustomTestRunner via ADB with 1 pass. Verified the locally debug-key-signed minified release, cold launch, Morty Smith details and Back. Scrolling showed later rows and logs confirmed refresh page 1 and appends 2–4. Alive and Morty filters restarted at page 1. A no-match search displayed the empty view.
- An offline cold start showed a network snackbar and the empty view. Reconnecting and toggling Alive then All restored the list. Mediator tests verified cached rows survive failed refresh, retries avoid duplicates and a failed append retries the same page. The existing UI hides cached results on refresh error and has no direct retry control. Device recovery used a filter change.

### Phase 4 Kotlin integration on December 19, 2026

**Final versions** Kotlin, Compose compiler and Parcelize use 2.4.21. KSP remains at 2.3.15. The 2.4.0 results below are an intermediate checkpoint.

- Repeated the full JDK 17 verification command below on 2.4.21. All 223 tasks executed successfully and the repeat reused the configuration cache. Results matched 2.4.0 with 47 JVM passes, 1 skip, 0 errors and 168 warnings per lint variant, and JaCoCo coverage of 1,454/1,855 lines and 75/89 classes. The RickMortyApplication mismatch persists. The unsigned APK measured 9,205,307 bytes, up 72 from 2.4.0 and down 210 from the Phase 4 starting point.
- Targeted only the API 37 emulator with `adb -s emulator-5554` because a physical device was also connected. Installed both debug APKs and ran `am instrument -w com.sberg413.rickandmorty.test/com.sberg413.rickandmorty.CustomTestRunner` with 1 pass. Verified a debug-key-signed copy of the minified 2.4.21 release, cold launch, list, Morty Smith details with Citadel of Ricks and Back. The managed benchmark dry run passed again. No performance measurements were taken.

**Migration history**

- Started from clean `dependency-updates` at `152bf24`. The seven files changed since Phase 3 were UI sources. The JDK 17 baseline had 47 JVM passes, 1 skip, 0 lint errors and 169 warnings per variant. JaCoCo covered 1,447/1,849 lines and 74/88 classes. The unsigned APK measured 9,205,517 bytes. The first device report contained zero tests because Android system services were unavailable.
- Migrated app, shared-test and baselineProfile to typed compilerOptions for JVM 17. Preserved the app opt-in. App and shared-test compilation and benchmark assembly passed. Removing the external Kotlin Android plugin and built-in Kotlin opt-out passed debug and Android test compilation with Kotlin 2.2.10, the previous resolved version.
- Removing the new DSL opt-out and cleaning the app exposed unresolved Parcelize in debug and release. Aligned Kotlin, Parcelize and Compose compiler at 2.4.0. Dependency insight confirmed kotlin-parcelize-runtime 2.4.0 and javap confirmed Character.CREATOR, describeContents and writeToParcel. Verified generated Room DAOs, Glide module and Hilt injectors. No model or schema changes.
- JaCoCo now reads compileDebugKotlin's destinationDirectory. The old tmp/kotlin-classes/debug directory was absent after cleaning. Before instrumentation, coverage was 1,454/1,855 lines and 75/89 classes. Generated classes and the existing RickMortyApplication mismatch limit comparison. Run instrumentation separately because Gradle detects an undeclared task dependency if combined with jacocoTestReport.
- A long-lived daemon exhausted metaspace. Retried with a fresh daemon and unchanged JVM settings. JDK 17 `./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease :app:testDebugUnitTest :app:jacocoTestReport :app:assembleDebugAndroidTest :baselineprofile:assembleBenchmarkRelease --continue --max-workers=2` passed with configuration cache reuse. JVM results remained 47 passes and 1 skip. Each lint variant had 0 errors and 168 warnings, down one. Two Robolectric tests use deprecated Compose rules. The unsigned APK measured 9,205,235 bytes, down 282 from this baseline and up 45,469 from Phase 0.
- After cold booting Pixel 9a API 37, `:app:connectedDebugAndroidTest` passed 1 test. Verified a local debug-key-signed minified APK, cold launch, list, Morty Smith details with Citadel of Ricks and Back. The `:baselineprofile:pixel6Api31BenchmarkReleaseAndroidTest --dry-run` task graph now passes on Windows. Performance measurements and earlier manual filter, forced pagination, refresh and offline retry checks remain open. Review Phase 5 before changing Paging.

### Phase 3 processor migration on December 17, 2026

- Aligned Dagger Hilt plugin, runtime, compiler and testing at 2.61. Moved the app and Android test processors to ksp and kspAndroidTest. The first build saw duplicate factories from stale KAPT output. `:app:clean :app:assembleDebugAndroidTest :app:assembleDebug` passed with both KAPT tasks skipped. Inspected the generated app and test singleton components and test injector. On Pixel 10 API 36, `:app:connectedDebugAndroidTest` ran one test verifying both replacement repositories. It passed before and after removing the KAPT plugin, configuration and alias.
- The first combined verification exhausted Gradle daemon metaspace. A fresh JDK 17 daemon passed `./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease :app:testDebugUnitTest :app:jacocoTestReport :app:assembleDebugAndroidTest :baselineprofile:assembleBenchmarkRelease --continue --max-workers=2` using the existing JVM settings. A second run reused the configuration cache. Ran the connected check separately.
- Compared with the Glide checkpoint, the unsigned APK grew 86,044 bytes to 9,205,517 bytes (45,751 above Phase 0). Each lint variant reported 0 errors and 167 warnings, down 8. JVM results were 47 passed and 1 skipped, up 3 passes from Glide and 8 from Phase 0. JaCoCo reported 1,431/1,835 lines and 74/88 classes versus 1,377/1,824 and 81/97 at Glide. Generated code is included and class totals changed. The RickMortyApplication mismatch persists, so the counts are not directly comparable.
- Verified and installed a local debug-key-signed copy of the minified APK on Pixel 10 API 36. Cold launch, list, Morty Smith details with Citadel of Ricks and Back passed via ADB and Android CLI layouts. The managed `:baselineprofile:pixel6Api31BenchmarkReleaseAndroidTest --dry-run` still fails at `:app:kspBenchmarkReleaseKotlin` on the Windows path `app/provider(?)`. No performance comparison. Earlier manual filter, forced pagination, refresh and offline retry checks remain open.

- Approved the minimum Paging update required by Room. Aligned runtime, Compose and testing at 3.3.2 and replaced the custom PagingDataDiffer helper with paging-testing snapshots. With Room 2.6.1, `:app:testDebugUnitTest --tests '*MainViewModelTest' --tests '*CharacterRepositoryImplTest'` passed all 10 tests.
- Updated Room runtime, compiler, room-paging and testing to 2.8.5, removed the separate room-ktx dependency and switched to KSP 2.3.15. After removing the KSP1 opt-out, `:app:testDebugUnitTest :app:dependencies --configuration releaseRuntimeClasspath` passed with 47 passes and 1 skip. Paging runtime resolved to 3.3.2. Generated Kotlin DAOs read the saved character and pagination key from the Room 2.6.1 fixture. The version 1 schema matched the original byte for byte. No database migration was needed.

### Phase 3 schema checkpoint on December 17, 2026

- Enabled schema export to `app/schemas` with Room 2.6.1 and KSP1. Saved a populated version 1 database in `app/src/test/resources/room-2.6.1-v1.db` by running the mediator refresh test with a temporary file-backed database, closing it and copying the file. It contains only test data. The schema identity hash is `09cb05e1ecb15c25ff538d9bafb488f7`.
- Trialed Room 2.8.5 without room-ktx and KSP 2.3.15 with KSP2. Debug generation produced both Kotlin DAOs, AppDatabase_Impl and GeneratedAppGlideModuleImpl. The exported schema matched the saved JSON byte for byte. Debug app compilation passed, but `:app:compileDebugUnitTestKotlin` failed on DifferCallback, NullPaddedList and PagingDataDiffer in PagingDataExt.kt. No tests ran with the upgraded dependencies.
- `:app:dependencies --configuration releaseRuntimeClasspath` showed room-paging-android pulling Paging 3.3.2 despite the 3.2.1 pin. Published room-paging-android POMs for 2.7.0 through 2.7.2 and 2.8.0 through 2.8.5 all request 3.3.2. Restored Room 2.6.1 and KSP1 to keep Paging 3.2.1.
- Made missing remote keys nullable and stopped append when no key exists. Added tests for this case, offline refresh and retry without duplicates, and reading the saved character and remote key. With original dependencies, JDK 17 `./gradlew :app:testDebugUnitTest :app:assembleDebug --max-workers=2` passed with 47 JVM passes, 1 skip and no failures, three more passes than the Glide checkpoint.
- Pending approval to align Paging at 3.3.2 and replace the obsolete test helper with paging-testing snapshots. Then repeat Room and KSP2 verification including the populated database test. Hilt migration and phase-wide release, lint, coverage, device and benchmark checks remain pending.

### Phase 3 scope update on December 17, 2026

- Committed the verified Glide checkpoint as `4781db9`. Approved moving Room from Phase 5 into Phase 3 because Room 2.6.1 failed under both tested KSP2 versions. Room implementation remains pending. Keep Paging at 3.2.1 until Phase 5.

### Phase 3 on December 16, 2026

- Started from clean `1969633`, which includes `develop` at `569c848`. The JDK 17 baseline passed `./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease :app:testDebugUnitTest :app:jacocoTestReport :app:assembleDebugAndroidTest :baselineprofile:assembleBenchmarkRelease --continue`. Both lint variants had 0 errors and 175 warnings. JVM tests had 44 passes and 1 skip. JaCoCo covered 1,375/1,824 lines and 81/97 classes with the existing RickMortyApplication mismatch. Unsigned release measured 9,119,553 bytes, unchanged from Phase 2 and 40,213 below Phase 0.
- The initial release graph resolved Glide 5.0.0-rc01 despite the 4.16.0 catalog entry. Glide 5.0.10 with Compose beta11 failed at `:app:kspDebugKotlin` because the Compose artifact and Kotlin stdlib 2.4.20 use metadata 2.4.0. Kept the effective Kotlin plugin at 2.2.10 and selected Glide 5.0.9 with Compose beta10. `:app:compileDebugKotlin` passed and `:app:dependencies --configuration kspDebugKotlinProcessorClasspath` showed Glide KSP 5.0.9.
- With the KSP1 opt-out removed, KSP 2.3.15 failed debug and release generation with `unexpected jvm signature V`. Reproduced with KSP 2.2.10-2.0.2 using `:app:kspDebugKotlin --stacktrace --info`. The trace reaches Room 2.6.1 InternalQueryProcessor and KSTypeJavaPoetExt. Glide generated GeneratedAppGlideModuleImpl. Restored the original KSP settings for a working checkpoint.

- Glide-only checkpoint with KSP1 passed the same baseline tasks with `--max-workers=2`, plus `:app:compileReleaseJavaWithJavac`. The release runtime graph selected Glide 5.0.9 and Compose beta10. Verified generated Glide module, both DAOs and AppDatabase. JVM and lint counts were unchanged. JaCoCo covered 1,377/1,824 lines and 81/97 classes with the same mismatch. Unsigned release measured 9,119,473 bytes, down 80 from the fresh baseline and 40,293 from Phase 0.
- On Pixel 10 API 36, `:app:connectedDebugAndroidTest` succeeded with zero tests. Installed a debug-key-signed copy of the minified APK and cold launched with `adb shell am start -W -S`. After choosing Wait on a System UI ANR, verified list images by screenshot and Morty Smith details including Citadel of Ricks and Back via Android CLI layouts. No performance inference. Managed benchmarks and earlier outstanding filter, pagination, refresh and offline checks remain open.
- Stopped at the Glide checkpoint pending a decision on moving Room forward from Phase 5.

### Phase 2 on December 14, 2026

- Started from clean `61d1085` with approval to carry forward Phase 1 verification. Before edits, debug startup and character rendering worked on a Pixel 5 API 31. On a Pixel 10 API 36, MainActivity had a 5,006 ms input ANR alongside system ANRs. A headless retry with 4 GB RAM and software graphics passed scrolling, submitted Morty search, details and Back. This is a functional baseline only.
- Checked Kotlin, XML and build references. The app uses Compose routes with an integer argument. Removed Safe Args and Kotlin serialization plugins, serialization JSON, legacy-support-v4, SwipeRefreshLayout, Navigation UI KTX and direct ConstraintLayout. Removed unused Navigation Fragment KTX, Benchmark Common, Paging Common Android and Glide compiler aliases. Glide KSP remains. Preserved Material XML themes, Parcelize, Fragment test support and `kotlinCompilerExt`.
- Compared `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` before and after removal. The first group passed `:app:assembleDebug :app:compileDebugUnitTestKotlin :app:compileDebugAndroidTestKotlin`. ConstraintLayout fell to 2.2.1 and serialization core to 1.7.3. Added constraints to retain 2.2.2 and 1.8.0 respectively when required transitively.
- Inspected the resolved AARs. Core, Activity, Fragment, Lifecycle Runtime, Lifecycle ViewModel and Paging Runtime KTX had no classes in classes.jar. Switched to base modules at unchanged versions, including Core in shared-test. Kept Room KTX and AndroidX Test JUnit KTX, which contained 22 and 1 classes respectively. Renamed the test Core alias to distinguish it from AndroidX Core.

- The final release graph lost 16 modules with no changes to retained versions. Core, Activity and the two Lifecycle KTX wrappers remain transitive. The graph still includes ConstraintLayout and serialization core.
- JDK 17 verification passed with `./gradlew :app:dependencies --configuration releaseRuntimeClasspath :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease :app:testDebugUnitTest :app:jacocoTestReport :app:assembleDebugAndroidTest :baselineprofile:assembleBenchmarkRelease --continue`. The unsigned release was 9,119,553 bytes, down 40,217 from Phase 1 and 40,213 from Phase 0.
- Each lint variant reported 0 errors and 175 warnings, down 5 warnings from Phase 1. JVM results matched Phase 1 with 41 passed, 1 skipped and no failures. Phase 0 had 39 passed and 1 skipped. JaCoCo matched Phase 1 at 1,376/1,824 lines and 81/97 classes. The existing RickMortyApplication execution data mismatch persists. Phase 0 used an older JaCoCo and counted 90/108 classes.

- `:app:connectedDebugAndroidTest` initially failed with no device. It passed after restarting the Pixel 10 API 36, but its XML reported zero tests. Manual debug launch, Morty Smith details (including Citadel of Ricks) and Back passed.
- Signed a local release copy with the debug key and verified it with apksigner. On the same emulator, used `adb install -r`, `adb shell am start -W`, input gestures, UI Automator dumps and logcat. After dismissing a System UI ANR with Wait, cold launch, list, scrolling and submitted search worked. No OkHttpClient logs appeared for the release process. Searching for Morty and tapping Morty Smith crashed the app before Back could be tested.
- Reproduced the same main-thread ClassCastException on the saved Phase 1 release. Built an isolated archive of `61d1085` with `./gradlew -p .gradle/p2base :app:assembleRelease --max-workers=2`. The 9,159,770-byte baseline produced the exact R8 map ID in the Phase 1 crash. SDK retrace mapped both releases to `GetCharacterDetailUseCase.handleLocationResult` at line 46, called from line 27. The underlying cause remains unconfirmed.
- December 15 decision: Phase 2 accepted because the release crash also occurs on the baseline. R8 usage.txt lists data.model.Location as removed. Address the crash separately from develop and recheck release details and Back. After that fix merges, rebase the dependency branch and rerun verification. Status filters, forced pagination, refresh, offline retry and managed benchmarks remain unverified.

### Phase 1 on December 13, 2026

- JDK 17 verification passed twice with configuration cache reuse on the second run. Checks included debug, minified release, Android test and benchmark APK assembly, both lint variants, debug JVM tests and JaCoCo. Unsigned release measured 9,159,770 bytes, up 4 bytes from Phase 0. R8 listed HttpLoggingInterceptor as removed. Verified signatures for debug and a local debug-key-signed copy of release, leaving production signing unchanged.

- Removed duplicate declarations of legacy-support-v4, lifecycle-runtime-compose-android and navigation-compose, keeping one of each. Removed mockito-inline. Updated the wrapper to Gradle 9.9.4 with SHA-256 verification and JaCoCo to 0.8.16.
- Aligned AndroidX Test Core, Rules and Runner at 1.7.0. Updated Espresso to 3.7.0, UI Automator to 2.4.1 and Macrobenchmark to 1.5.0. The unused Benchmark Common alias remains unchanged.
- Enabled BuildConfig and gated OkHttp BODY logging on BuildConfig.DEBUG. Generated debug and release flags were true and false respectively. The project exposes no testReleaseUnitTest task, so two debug JVM tests exercise both client configurations.
- JVM tests reported 41 passing, 1 skipped and 0 failures. Both lint variants reported 0 errors and 180 warnings. The earlier catalog quick-fix diagnostics for stale Test versions did not recur on fresh analysis.
- JaCoCo reported 1,376 of 1,824 lines and 81 of 97 classes covered. Comparing 0.8.12 and 0.8.16 against identical inputs reproduced the change in covered counts and 11 fewer counted classes, including inlined Kotlin code. Both the interrupted Phase 1 run and this run reported a class mismatch for RickMortyApplication. Its coverage is unreliable.
- The benchmark APK assembled. The managed Pixel 6 API 31 task still fails even in dry-run at :app:kspBenchmarkReleaseKotlin with the invalid Windows path app/provider(?), also seen in Phase 0. No performance comparison is available. Processor changes remain deferred.
- ADB listed no devices. The app instrumentation sources contain no runnable tests. Manual checks remain open for startup, pagination, search and filters, details, back navigation, refresh, offline retry and absence of HTTP body logs in the minified build. Keep Phase 1 unchecked until verification is reviewed. Phase 2 had not started at that checkpoint.

### Phase 0 on December 11, 2026

- Gradle 9.9.3 on JDK 17.0.9 resolved Kotlin Gradle Plugin 2.2.10 and KSP 2.2.10-2.0.2. Debug KSP selected Glide 4.16.0. Debug and release runtimes selected Glide 5.0.0-rc01, required by Glide Compose beta01. Release UI resolved to 1.11.2 and Material 3 to 1.3.1.
- Both APK builds, both lint tasks, JVM tests, JaCoCo and instrumentation APK assembly passed twice. The second run reused the configuration cache. Gradle reported deprecated features ahead of Gradle 10.
- JVM tests reported 39 passing, 1 skipped and 0 failures. JaCoCo covered 1,382 of 1,853 lines and 90 of 108 classes. Unsigned release APK measured 9,159,766 bytes.
- ADB listed no connected devices. The app androidTest tree contains test support code with no @Test methods. APK assembly does not establish on-device behavior.

The user reported a working build and app. The audit inspected source, existing outputs and upstream releases without running Gradle. Preserve AGP 9.5.3, Java 17, compile/target SDK 37, min SDK 26 and Navigation 2 during initial work. Use separate reviewable PRs. Record actual versions, results and outstanding issues here after each phase.

## Evidence and open questions

- The existing app/build/outputs/sdk-dependencies/release/sdkDependencies.txt predates the latest catalog and app build script. It showed Glide 5.0.0-rc01 despite a 4.16.0 pin, Glide Compose beta01, Compose UI 1.11.2, Material 3 1.3.1 and Kotlin stdlib 2.2.20. Recheck the live graph. A transitive Glide Compose requirement is a hypothesis. Runtime metadata cannot establish compiler or processor versions.
- AGP 9 can raise effective Kotlin and KSP versions. The catalog pins Kotlin 2.1.10 and KSP 2.1.10-1.0.31. The project opts out of built-in Kotlin, the new DSL and KSP2. Check the effective plugins before choosing intermediate releases.
- The published standalone Kotlin 2.5.0 support matrix at audit time extended through Gradle 9.8.1 and AGP 9.4.1. The working project exceeds those documented ranges. Prefer AGP-supported integration and validate compatibility before forcing versions.
- AppModule.kt configures BODY logging unconditionally. Restrict it to debug. CharacterListApi requests a generated Moshi adapter, but the app registers KotlinJsonAdapterFactory and no Moshi processor was found. Verify parsing before changing this strategy.
- The earlier release manifest included ui-test-manifest. The build script documents a workaround for release testing. Verify the full build before narrowing its scope.
- This snapshot covers direct dependencies and selected existing outputs. It does not certify transitive security or compatibility. Recheck upstream releases if resuming later.

## Version targets at audit time

Targets are candidates for staged testing. Risk estimates concern migration impact.

| Family | Declared | Candidate | Risk |
|---|---|---|---|
| Gradle wrapper | 9.9.3 | 9.9.4 | Low |
| JaCoCo | 0.8.12 | 0.8.16 | Low |
| Kotlin, Compose compiler, Parcelize, serialization plugin | 2.1.10 | Built-in Kotlin path, latest standalone 2.5.0 | High |
| KSP | 2.1.10-1.0.31 | KSP2 2.3.15 | High |
| Dagger Hilt plugin, runtime, compiler, testing | 2.55 | 2.61 | High |
| AndroidX Hilt | 1.2.0 | 1.4.0 | Medium |
| Compose BOM | 2025.02.00 | 2026.12.00 | High |
| Glide runtime and KSP | 4.16.0 | 5.0.10 | High |
| Glide Compose | 1.0.0-beta01 | 1.0.0-beta11, still prerelease | High |
| Room runtime, compiler, Paging, testing | 2.6.1 | 2.8.5 | High |
| Paging runtime, Compose, testing | 3.2.1 | 3.5.3 | Medium |
| Retrofit and Moshi converter | 2.11.0 | 3.0.0 | Medium |
| OkHttp logging interceptor | 4.12.0 | 5.5.1 with matching client | High |
| Kotlin serialization JSON | 1.8.0 | Remove if unused, otherwise 1.13.0 | Medium |
| SwipeRefreshLayout | 1.1.0 | Remove if unused, otherwise 1.2.0 | Low |
| AndroidX Test Core, Rules, Runner | 1.6.1, 1.6.1, 1.6.2 | 1.7.0 | Low |
| Espresso | 3.6.1 | 3.7.0 | Low |
| UI Automator | 2.3.0 | 2.4.1 | Medium |
| Macrobenchmark and Benchmark Common | 1.4.1 | 1.5.0 if used | Medium |

Keep the existing Activity 1.13.0, AppCompat 1.8.0, Core 1.19.1, Lifecycle 2.11.1, Navigation 2.10.2, Material Components 1.14.0, Coroutines 1.11.0, Moshi 1.15.2, Profile Installer 1.4.1 and Baseline Profile plugin 1.5.0. Retain JUnit 4.13.2, AndroidX JUnit 1.3.0, Mockito Core and Android 5.25.0, Mockito Kotlin 6.4.0 and Robolectric 4.18.1.

## Incremental plan

- [ ] **0. Capture the baseline.** Run the diagnostics below once authorized. Inspect debug and release graphs, processor classpaths, test results, coverage class count, APK size, startup and scrolling benchmarks, and configuration-cache reuse.

  **Progress:** Build, lint, JVM tests, coverage, dependency resolution and configuration-cache baselines captured. On-device verification and performance benchmarks remain outstanding. Determine whether these outstanding items block Phase 1 before proceeding.

- [ ] **1. Low-risk cleanup.** Deduplicate legacy-support-v4, lifecycle-runtime-compose-android and navigation-compose. Remove mockito-inline 5.2.0 since Mockito 5 defaults to inline JVM mocking. Patch Gradle and JaCoCo separately. Align test and benchmark dependencies. Restrict HTTP logging in a separate change.
- [x] **2. Verify removal candidates.** Check legacy-support-v4, SwipeRefreshLayout, ConstraintLayout, navigation-ui-ktx, Safe Args, serialization and unused aliases individually. Replace consolidated KTX artifacts at supported versions. Preserve XML Material themes, Parcelize, Fragment test helpers and the explicitly marked kotlinCompilerExt entry pending review.
- [x] **3. Upgrade Room and align processors.** Verify each step before continuing.
  - [x] Align Glide runtime and KSP at 5.0.9 with Compose beta10.
  - [x] Export and retain the version 1 schema using Room 2.6.1 and KSP1. Save a populated version 1 database for compatibility checks.
  - [x] Align Paging at 3.3.2 for Room 2.8.5. Upgrade Room runtime, compiler, room-paging and testing together, remove room-ktx and enable KSP2 with KSP 2.3.15.
  - [x] Check generated Glide and Room sources, DAO nullability, version 1 schema equality and existing database reads. Test RemoteMediator, refresh, retry, offline data, duplicate rows and empty states.
  - [x] Align Dagger Hilt plugin, runtime, compiler and testing. Move `kapt` and `kaptAndroidTest` dependencies to `ksp` and `kspAndroidTest`. Verify generated app and test components with a runnable Hilt injection test before removing KAPT. Repeat the PR checks against the Glide checkpoint.
- [x] **4. Modernize Kotlin integration.** Move kotlinOptions to compilerOptions in app, shared-test and baselineProfile. Adopt built-in Kotlin, align compiler plugins and remove external Kotlin Android plugin usage as appropriate. Retire android.builtInKotlin=false and android.newDsl=false in tested steps. Verify JaCoCo still finds Kotlin classes and configuration caching works.
- [x] **5. Upgrade Paging beyond 3.3.2.** Align AndroidX Paging runtime, Compose and testing. Repeat the Phase 3 RemoteMediator and offline checks. Verify pagination, refresh, retry, duplicate rows and empty states, including the default NotLoading behavior of PagingData.empty().
- [x] **6. Upgrade networking.** Pair Retrofit and converter-moshi 3.0.0 with OkHttp 4.12.0 first. Then align the explicit client and interceptor using the OkHttp BOM. Test HTTPS, cancellation, failures and parsing in minified builds. Decide on Moshi reflection versus KSP separately.
- [ ] **7. Modernize UI.** Move hiltViewModel to androidx.hilt.lifecycle.viewmodel.compose and use hilt-lifecycle-viewmodel-compose. Step through Compose BOM releases as needed. Test Material 3 experimental APIs, search, filters, navigation, transitions, image caching, placeholders, rapid scrolling, rotation and process recreation. Revisit debug-only test manifest scope.
- [ ] **8. Optimize releases.** Reduce broad R8 keep and warning rules one family at a time, protecting reflective DTOs. Reassess strict keep rules and optimized resource shrinking separately. Regenerate baseline profiles and compare size and performance. Defer Navigation 3 and restructuring the reciprocal app/shared-test dependency to separate architecture reviews.

## Phase 0 diagnostics

Run from the repository root in PowerShell. These commands were not executed during the audit.

~~~powershell
.\gradlew.bat --version
.\gradlew.bat buildEnvironment :app:buildEnvironment
.\gradlew.bat :app:dependencies --configuration debugRuntimeClasspath
.\gradlew.bat :app:dependencies --configuration releaseRuntimeClasspath
.\gradlew.bat :app:dependencyInsight --dependency com.github.bumptech.glide:glide --configuration releaseRuntimeClasspath
.\gradlew.bat :app:dependencyInsight --dependency androidx.compose.ui:ui --configuration releaseRuntimeClasspath
~~~

## Verification for each PR

~~~powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease
.\gradlew.bat :app:lintDebug :app:lintRelease
.\gradlew.bat :app:testDebugUnitTest :app:jacocoTestReport
.\gradlew.bat :app:connectedDebugAndroidTest
~~~

Use an emulator or device for instrumentation. Exercise minified release startup and changed features. Compare results against Phase 0 before proceeding. If a check fails, isolate the change and record the blocker.

## Upstream references

- [AGP releases](https://developer.android.com/build/releases/gradle-plugin), [AGP 9 plugin resolution](https://developer.android.com/build/releases/agp-9-0-0-release-notes), [built-in Kotlin migration](https://developer.android.com/build/migrate-to-built-in-kotlin), [Kotlin compatibility](https://kotlinlang.org/docs/gradle-configure-project.html), [KSP](https://github.com/google/ksp/releases)
- [AndroidX releases](https://developer.android.com/jetpack/androidx/versions), [KTX consolidation](https://developer.android.com/kotlin/ktx), [Compose BOM](https://developer.android.com/develop/ui/compose/bom), [AndroidX Hilt](https://developer.android.com/jetpack/androidx/releases/hilt), [Hilt setup](https://dagger.dev/hilt/gradle-setup)
- [Glide](https://github.com/bumptech/glide/releases), [Room](https://developer.android.com/jetpack/androidx/releases/room), [Paging](https://developer.android.com/jetpack/androidx/releases/paging), [Retrofit](https://github.com/square/retrofit/releases), [OkHttp](https://github.com/square/okhttp/blob/master/CHANGELOG.md), [Moshi](https://github.com/square/moshi/blob/master/CHANGELOG.md)
- [AndroidX Test](https://developer.android.com/jetpack/androidx/releases/test), [Mockito 5](https://github.com/mockito/mockito/releases/tag/v5.0.0), [Benchmark](https://developer.android.com/jetpack/androidx/releases/benchmark), [JaCoCo](https://github.com/jacoco/jacoco/releases)
