# How a dynamic feature borrows an app dependency

**Learning exercise · 2026-12-21**

Add one install-time dynamic feature named `:portal`. Open a small **Portal destination** screen that displays the API host, currently `rickandmortyapi.com`. Press Back to return to the character list. Read the host from the app's existing Retrofit instance. This works offline and gives us a visible way to check which configuration reached the feature.

## What gets inverted?

The arrow below means "can import classes from". A Gradle module is a build unit. A Dagger `@Module` such as [AppModule](../../app/src/main/java/com/sberg413/rickandmorty/di/AppModule.kt) is a collection of binding declarations.

| Gradle setup | Who can see the feature's classes? | How injection works |
| --- | --- | --- |
| Regular Android library, `:app → :portal` | The app can see them through its dependencies. | Hilt can process the library's bindings with the usual compiler setup. |
| Dynamic feature, `:portal → :app` | The feature sees app classes. The app cannot import feature classes. | Hilt builds the app graph. The feature builds a Dagger component that depends on an interface exposed by the app. |

Hilt uses Dagger underneath. The new part is taking responsibility for creating the feature component and telling it exactly what it can obtain from Hilt. Install-time delivery keeps the reversed dependency while avoiding download and installation UI.

## Follow one object through the app

1. [RickMortyApplication](../../app/src/main/java/com/sberg413/rickandmorty/RickMortyApplication.kt) starts Hilt. The existing `AppModule.provideRetrofit` supplies a singleton in `SingletonComponent`.
2. A new `PortalDependencies` interface in `:app` exposes one method returning Retrofit. Hilt implements this `@EntryPoint` installed in `SingletonComponent`. It adds no new provider. Bindings in the existing `ViewModelComponent` are outside this entry point's reach.
3. In `:portal`, `PortalActivity` obtains the interface from the application using `EntryPointAccessors.fromApplication` and passes it to the generated `PortalComponent` factory.
4. Dagger sees `PortalDependencies` as a component dependency. It calls the interface method to satisfy the injected constructor of `PortalDestination`, a feature class that reads the host from Retrofit's base URL.
5. The activity asks its component for the destination object and passes the resulting host string to Compose. The component is created per activity instance. Recreating the activity in the same process still uses Hilt's original Retrofit singleton.

## Read the implementation in this order

1. [PortalDependencies](../../app/src/main/java/com/sberg413/rickandmorty/di/PortalDependencies.kt) is the contract. Hilt already knows how to supply Retrofit through AppModule.
2. [PortalComponent](../../portal/src/main/java/com/sberg413/rickandmorty/portal/di/PortalComponent.kt) declares that contract as a dependency. Its factory accepts an implementation at runtime.
3. [PortalDestination](../../portal/src/main/java/com/sberg413/rickandmorty/portal/domain/PortalDestination.kt) requests Retrofit through its constructor. It has no knowledge of the activity or Hilt.
4. [PortalActivity](../../portal/src/main/java/com/sberg413/rickandmorty/portal/ui/PortalActivity.kt) passes Hilt's implementation to Dagger before composition. [PortalComponentTest](../../portal/src/test/java/com/sberg413/rickandmorty/portal/di/PortalComponentTest.kt) passes a fake instead.

## Implementation checklist

### 1. Establish the module boundary

- [x] Register `:portal` in settings and the app's `dynamicFeatures`. Apply the Android dynamic feature plugin matching the project's AGP version. Declare the feature's dependency on `:app`. Keep the app free of a reverse implementation dependency.
- [x] Configure install-time delivery, a title resource in the base app and a non-exported `PortalActivity` in the feature manifest. Match the app SDK and JVM settings.
- [x] Add a debug-only launch action on the main screen using an explicit intent with the fully qualified activity name. Verify a placeholder screen opens and Back works before adding injection. The debug control limits UI exposure. The install-time module still ships in release builds.

### 2. Connect the graphs

- [x] Add the app entry point under `di/`. Leave the existing Retrofit provider unchanged.
- [x] Use the version catalog for Dagger runtime and compiler, sharing Hilt's version. Configure KSP in the feature and declare its direct Retrofit and Compose dependencies.
- [x] Implement the feature component, factory and destination class described above. Use a provision method on the component. No feature Hilt plugin, `@AndroidEntryPoint`, extra Dagger provider, repository or ViewModel is needed.
- [x] Replace the placeholder with the injected host. Keep all graph access in the activity.

### 3. Test the explanation

- [x] Build the real feature component in a JVM test with a fake `PortalDependencies` supplying Retrofit configured for `https://example.org/api/`. Expect `example.org`. This catches hardcoded production values without making a request.
- [x] Temporarily remove the Retrofit method from the entry point and compile the feature. Predict and inspect Dagger's missing binding error. Restore the method and rebuild. Find the call to the interface in generated Dagger code.
- [x] With JDK 17 run `.\gradlew.bat :app:assembleDebug :portal:testDebugUnitTest :app:testDebugUnitTest :app:bundleDebug`. Install the debug bundle's base and feature splits together using bundletool or Android Studio.
- [x] Open the screen offline, check the host, rotate and press Back. Use a breakpoint in the Retrofit provider to verify it runs at most once in the same process, even if the list already initialized it.

**Done when** you can explain why the app cannot import the activity, why Dagger can still obtain Retrofit, and which part could disappear if the feature became a regular library.

See Android's [Hilt in multi-module apps](https://developer.android.com/training/dependency-injection/hilt-multi-module) for the two dependency directions and [Play Feature Delivery](https://developer.android.com/guide/playcore/feature-delivery) for packaging.

## Verification on 2026-12-21

- The initial placeholder opened from the debug toolbar and Back returned to MainActivity.
- With the entry point method omitted, `:portal:kspDebugKotlin` failed as expected with `[Dagger/MissingBinding]` for Retrofit in the PortalDestination constructor. Adding `retrofit()` fixed it. In generated sources, search DaggerPortalComponent for `portalDependencies.retrofit()` and the Hilt singleton implementation for `return provideRetrofitProvider.get()`.
- JDK 17 and `.\gradlew.bat :app:assembleDebug :portal:testDebugUnitTest :app:testDebugUnitTest :app:bundleDebug :app:installDebug --continue --max-workers=2` succeeded. The app had 51 passes and one skip. The Portal test passed with the fake host.
- Gradle's bundle-based install fused the install-time feature into the base APK on the Pixel 10 Android 16 emulator. With no active network, the screen showed `rickandmortyapi.com` before and after rotation. Back returned to MainActivity. A JDB breakpoint on AppModule.provideRetrofit fired once from startup through Back in process 8131.
- Debug checks complete. Release packaging and the instrumentation suite were outside these checks.
