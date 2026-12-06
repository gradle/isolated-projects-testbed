# Isolated Projects Benchmarks

Projects and scenarios for benchmarking Isolated Projects.

## Projects

| Project              | DSL    | Modules |
|----------------------|--------|---------|
| `android-100-groovy` | Groovy | 100     |
| `android-100-kts`    | Kotlin | 100     |
| `android-500-kts`    | Kotlin | 500     |

All three use the same versions: Gradle 9.9.3, AGP 9.5.3, Kotlin 2.5.0, KSP 2.3.15 and Hilt 2.61.
They compile against Android API 37.2 and use a Java 21 toolchain.
The Gradle daemon heap is 5 GiB, except in `android-500-kts`, where `assemble` with Isolated Projects needs 16 GiB.

Isolated Projects is on in each project's `gradle.properties`:

```properties
org.gradle.isolated-projects=true
```

## Android Studio Sync

Various scenarios for Sync are located in [android-sync.scenarios](./android-sync.scenarios).

They require:

- [Gradle Profiler](https://github.com/gradle/gradle-profiler#installing) `v0.26.0` or later
- Java 21 toolchain

Run Sync benchmarks from the root of this repository, and not from the project directory.
You want the Gradle User Home directory used for benchmarks to be located outside of the project directory.
By default it is created relative to the current directory (where you run Gradle Profiler from).

```bash
gradle-profiler --benchmark \
  --scenario-file android-sync.scenarios \
  --project-dir android-500-kts \
  --studio-install-dir '/path/to/Applications/Android Studio.app' \
  --gradle-version 9.9.3 \
  --csv-format long \
  resync_st_scr_change_pip_warm
```

Pass `--build-ops-trace` if you want to capture build operations trace.

To run Android Studio without a window, set `GRADLE_PROFILER_OPTS="-Dide.tests.headless=true"`.
The Gradle Profiler README does not document this property yet.

Use `--group resync_st_scr_change_warm` instead of a scenario name to run all scenarios in the group.
See available groups in the scenario file.

To run Sync benchmarks on projects with Groovy DSL, point the scenarios at the Groovy scripts with environment variables:

```bash
export SCENARIO_SETTINGS_SCRIPT=settings.gradle
export SCENARIO_BUILD_SCRIPT_CHANGE_FILE=core/push/build.gradle
```
