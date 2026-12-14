# Android dependency audit and modernization plan

**Status** Phase 1 implemented. Device verification and managed benchmarks remain open.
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

### Phase 1 on December 13, 2026

- JDK 17 verification passed twice with configuration cache reuse on the second run. Checks included debug, minified release, Android test and benchmark APK assembly, both lint variants, debug JVM tests and JaCoCo. Unsigned release measured 9,159,770 bytes, up 4 bytes from Phase 0. R8 listed HttpLoggingInterceptor as removed. Verified signatures for debug and a local debug-key-signed copy of release, leaving production signing unchanged.

- Removed duplicate declarations of legacy-support-v4, lifecycle-runtime-compose-android and navigation-compose, keeping one of each. Removed mockito-inline. Updated the wrapper to Gradle 9.9.4 with SHA-256 verification and JaCoCo to 0.8.16.
- Aligned AndroidX Test Core, Rules and Runner at 1.7.0. Updated Espresso to 3.7.0, UI Automator to 2.4.1 and Macrobenchmark to 1.5.0. The unused Benchmark Common alias remains unchanged.
- Enabled BuildConfig and gated OkHttp BODY logging on BuildConfig.DEBUG. Generated debug and release flags were true and false respectively. The project exposes no testReleaseUnitTest task, so two debug JVM tests exercise both client configurations.
- JVM tests reported 41 passing, 1 skipped and 0 failures. Both lint variants reported 0 errors and 180 warnings. The earlier catalog quick-fix diagnostics for stale Test versions did not recur on fresh analysis.
- JaCoCo reported 1,376 of 1,824 lines and 81 of 97 classes covered. Comparing 0.8.12 and 0.8.16 against identical inputs reproduced the change in covered counts and 11 fewer counted classes, including inlined Kotlin code. Both the interrupted Phase 1 run and this run reported a class mismatch for RickMortyApplication. Its coverage is unreliable.
- The benchmark APK assembled. The managed Pixel 6 API 31 task still fails even in dry-run at :app:kspBenchmarkReleaseKotlin with the invalid Windows path app/provider(?), also seen in Phase 0. No performance comparison is available. Processor changes remain deferred.
- ADB listed no devices. The app instrumentation sources contain no runnable tests. Manual checks remain open for startup, pagination, search and filters, details, back navigation, refresh, offline retry and absence of HTTP body logs in the minified build. Keep Phase 1 unchecked until verification is reviewed. Phase 2 has not started.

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
- [ ] **2. Verify removal candidates.** Check legacy-support-v4, SwipeRefreshLayout, ConstraintLayout, navigation-ui-ktx, Safe Args, serialization and unused aliases individually. Replace consolidated KTX artifacts at supported versions. Preserve XML Material themes, Parcelize, Fragment test helpers and the explicitly marked kotlinCompilerExt entry pending review.
- [ ] **3. Align processors.** Resolve Glide runtime and processor skew first. Test matching Glide and Compose integration releases. Hilt 2.59 introduced AGP 9 support. Align Hilt artifacts and establish Room and Glide KSP2 compatibility. KSP 2.3.15 requires Gradle 8.13+ and Kotlin Gradle Plugin 2.2.10+. Remove ksp.useKSP2=false when ready. Move Hilt from kapt and kaptAndroidTest to ksp and kspAndroidTest. Verify generated components before removing KAPT.
- [ ] **4. Modernize Kotlin integration.** Move kotlinOptions to compilerOptions in app, shared-test and baselineProfile. Adopt built-in Kotlin, align compiler plugins and remove external Kotlin Android plugin usage as appropriate. Retire android.builtInKotlin=false and android.newDsl=false in tested steps. Verify JaCoCo still finds Kotlin classes and configuration caching works.
- [ ] **5. Upgrade Room, then Paging.** Export the version 1 schema before persistence changes. Room 2.7+ defaults to Kotlin generation under KSP. Check DAO nullability, existing database reads and room-ktx consolidation. Only increment schema version for schema changes. Test RemoteMediator, refresh, retry, offline data, duplicate rows and empty states. PagingData.empty() now emits NotLoading by default.
- [ ] **6. Upgrade networking.** Pair Retrofit and converter-moshi 3.0.0 with OkHttp 4.12.0 first. Then align the explicit client and interceptor using the OkHttp BOM. Test HTTPS, cancellation, failures and parsing in minified builds. Decide on Moshi reflection versus KSP separately.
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
