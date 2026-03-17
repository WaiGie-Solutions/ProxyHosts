# Guide for AI Agents

Welcome to the **ProxyHosts** project. This document outlines the development standards and practices that all AI agents (including yourself) must follow when contributing to this codebase.

## 1. Development Process: TDD (Test-Driven Development)

All development in this project MUST follow a strict TDD cycle:

1.  **Red**: Write a failing unit test that describes the new functionality.
2.  **Green**: Write the minimum amount of code required to make the test pass.
3.  **Refactor**: Clean up the code while ensuring tests remain green.

### Tools for TDD Cycle:
- **JUnit**: Use for all unit tests.
- **Kover**: Ensure 100% code and branch coverage on business logic. ViewModels, UseCases, Repositories, and data sources must have 100% coverage.
- **Detekt**: Run static analysis to ensure code quality and adherence to Kotlin style guides before completing a task. **The use of `@Suppress` tags to bypass static analysis rules is strictly prohibited.** All issues must be addressed by refactoring or adjusting project-wide configuration if truly necessary.
- **Android Lint**: Run `./gradlew lint` to check for Android-specific issues. All linting issues (including warnings) must be resolved before completing a task.

### Testing Overview: test vs androidTest Folders

This project uses **Robolectric** for tests that need Android framework, and plain **JUnit** for pure Kotlin/business logic tests.

**Use plain JUnit for (no Robolectric needed):**
- Domain layer tests (UseCases, models)
- Repository tests (mock dependencies)
- Tests that mock Android classes using MockK
- Pure Kotlin logic

**Use Robolectric for:**
- Compose UI tests (requires `createComposeRule()`)
- Tests that directly use Android framework classes (Activity, Service, etc.)
- Tests that cannot mock Android dependencies

**All tests go in `src/test/java/`** - Avoid `src/androidTest/` as this project doesn't use instrumented tests.

### All Composable Functions Must Be Tested

Every `@Composable` function should have unit tests that verify its behavior, interactions, and UI elements. This includes:
- Screen composables
- Component composables (cards, dialogs, list items)
- Even small reusable UI components
- **Dialog composables** - Must test dialog content, button actions, and dismiss behavior

Example:
```kotlin
@Get:Rule val composeTestRule = createComposeRule()

@Test fun testScreen() {
    val mockViewModel = mockk<MyViewModel>(relaxed = true)
    every { mockViewModel.state } returns MutableStateFlow(MyState())
    
    composeTestRule.setContent {
        MyScreen(viewModel = mockViewModel)
    }
    
    composeTestRule.onNodeWithText("Expected").assertExists()
}

@Test fun testDialog() {
    var dismissed = false
    
    composeTestRule.setContent {
        MyDialog(
            onDismiss = { dismissed = true },
            onConfirm = {}
        )
    }
    
    composeTestRule.onNodeWithText("Confirm").performClick()
    assertEquals(true, confirmed)
}
```

### Appropriate Use of @KoverIgnore

Only tag classes that genuinely don't make sense to include in coverage:
- **DI Modules**: Hilt modules (`@Module`) contain only bindings, no business logic
- **Qualifier Annotations**: `@Qualifier` annotations
- **Android Entry Points**: `MainActivity`, `Application` classes
- **Pure UI Utility**: Theme composables with no logic (pure styling)

**DO NOT** use @KoverIgnore for:
- ViewModels (business logic must be tested)
- State classes (data classes with business fields)
- UseCases (business logic)
- Repositories (business logic)
- Domain models (data classes)
- Composable functions (must have unit tests regardless of coverage)

## 2. Architecture: Clean Android Architecture

This project follows **Clean Architecture** principles as recommended by Google:

- **Data Layer**: Repositories, Data Sources, API/Database models.
- **Domain Layer**: Business logic, UseCases (Interactors), Domain models. This layer should be pure Kotlin and have no dependencies on Android or other layers (except for abstraction).
- **Presentation Layer**: ViewModels, Compose UI, State holders.

### Segregation and Multi-module Support:
- Multi-module structure is encouraged for better segregation of concerns.
- Avoid "God modules." If a feature is large enough, consider creating a dedicated feature module.
- Follow the **Dependency Rule**: Dependencies should only point inwards toward the Domain layer.

## 3. Best Practices

- **Google Best Practices**: Follow the [official Android Guide to App Architecture](https://developer.android.com/topic/architecture).
- **Compose**: Use Jetpack Compose for all UI.
- **State Management**: Use `StateFlow` and `collectAsStateWithLifecycle` for reactive UI updates.
- **Dependency Injection**: Use Hilt (or Koin if specified later) for DI.
- **Naming Conventions**: Follow official Kotlin and Android naming conventions.

## 4. Submission Checklist

Before submitting your changes, ensure:
1.  All new and existing tests pass (`./gradlew test`).
2.  Test coverage is maintained or improved (`./gradlew koverHtmlReport`).
3.  No new Detekt issues are introduced (`./gradlew detekt`).
4.  No new Android Lint issues are introduced (`./gradlew lint`).
5.  The code follows the Clean Architecture layers correctly.
6.  All composables have unit tests that verify their behavior.
