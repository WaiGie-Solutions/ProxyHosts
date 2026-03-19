# Guide for AI Agents

Welcome to the **ProxyHosts** project. This document outlines the development standards and practices for all AI agents contributing to this codebase.

## 1. Development Process: TDD (Test-Driven Development)

Follow a strict TDD cycle: (1) Write a failing test, (2) Write minimal code to pass, (3) Refactor while keeping tests green.

### Tools
- **JUnit**: Unit tests
- **Kover**: 100% coverage required for ViewModels, UseCases, Repositories, data sources
- **Detekt**: Static analysis - no `@Suppress` allowed
- **Android Lint**: `./gradlew lint` - all issues must be resolved

### Commands

```bash
# Build
./gradlew assembleDebug          # Debug APK
./gradlew assembleRelease        # Release APK
./gradlew build                  # Full build with checks

# Testing
./gradlew test                   # All unit tests
./gradlew test --tests "com.example.MyTest"           # Single class
./gradlew test --tests "com.example.MyTest.testMethod" # Single method
./gradlew test --tests "*ViewModel*"                   # Pattern match

# Code Quality
./gradlew detekt                # Static analysis
./gradlew lint                  # Android Lint
./gradlew koverHtmlReport       # Coverage report
./gradlew koverVerify           # Verify 90% threshold
```

### Testing: test vs androidTest

Use plain **JUnit** for: domain tests, repository tests (mocked), pure Kotlin logic.
Use **Robolectric** for: Compose UI tests, Android framework classes.

All tests go in `src/test/java/`.

### Composable Testing

Every `@Composable` must be tested. Dialogs must test content, buttons, and dismiss behavior.

```kotlin
@Test fun testDialog() {
    var dismissed = false
    composeTestRule.setContent {
        MyDialog(onDismiss = { dismissed = true }, onConfirm = {})
    }
    composeTestRule.onNodeWithText("Confirm").performClick()
    assertTrue(dismissed)
}
```

### @KoverIgnore

Only use for: DI Modules, @Qualifier annotations, MainActivity/Application, pure UI theming.

DO NOT use for: ViewModels, State classes, UseCases, Repositories, Domain models, Composables.

## 2. Architecture: Clean Android Architecture

- **Data Layer**: Repositories, Data Sources, API/DB models
- **Domain Layer**: Business logic, UseCases, Domain models (pure Kotlin)
- **Presentation Layer**: ViewModels, Compose UI, State holders

Follow the **Dependency Rule**: dependencies point inward toward Domain layer.

## 3. Code Style Guidelines

### Imports
- Use explicit imports, no wildcards (`.*`)
- Group: stdlib → Android → third-party → project
- Sort alphabetically within groups

### Formatting
- Max 120 characters per line
- 4 spaces for indentation (no tabs)
- Blank lines between functions/class members
- Trailing commas for multi-line constructs

### Types
- Prefer immutable data classes
- Use `val` by default; `var` only when needed
- Explicit return types for public functions
- Use nullable types (`?`) and safe calls (`?.`)

### Naming
- **Classes**: PascalCase (`HostEntryRepository`)
- **Functions/Properties**: camelCase (`getHostEntries`)
- **Constants**: UPPER_SNAKE_CASE (`MAX_RETRIES`)
- **Packages**: lowercase (`com.waigiesolutions.proxyhosts.data`)
- **Test classes**: suffix `Test` (`HostEntryRepositoryTest`)
- **Test methods**: snake_case (`test_save_host_entry_saves_to_database`)

### Error Handling
- Use `Result<T>` for operations that can fail
- Throw only for unexpected/unrecoverable errors
- Handle errors at presentation layer
- Log with appropriate severity

### Compose Best Practices
- Extract UI state into ViewModel State classes
- Use `remember`/`mutableStateOf` for local state
- Pass StateFlow-derived state, not ViewModel
- Use `LaunchedEffect` for side effects

## 4. Best Practices

- Follow [official Android Architecture](https://developer.android.com/topic/architecture)
- Use Jetpack Compose for all UI
- Use `StateFlow` and `collectAsStateWithLifecycle`
- Use Hilt for DI

### Version Control: Commit Often

- Commit at logical checkpoints
- Use Emoji Commitizen style: `✨` feature, `🐛` fix, `♻️` refactor, `📝` docs, `✅` tests, `🔧` build, `💄` UI
- Write meaningful messages

## 5. Submission Checklist

Before submitting:
1. All tests pass (`./gradlew test`)
2. Coverage maintained (`./gradlew koverHtmlReport`)
3. No Detekt issues (`./gradlew detekt`)
4. No Android Lint issues (`./gradlew lint`)
5. Clean Architecture layers followed
6. All composables tested

## 6. No Deprecated APIs

Never use deprecated APIs. Always use the current non-deprecated alternatives.

### Hilt ViewModel

Use `androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel` (not `androidx.hilt.navigation.compose.hiltViewModel`).

```kotlin
// Correct
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun Screen(viewModel: MyViewModel = hiltViewModel()) { }

// Incorrect - deprecated
import androidx.hilt.navigation.compose.hiltViewModel
```