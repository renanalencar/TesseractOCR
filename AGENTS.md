# Agent Guidelines for TesseractOCR Android Project

## Build & Test Commands
- Build: `./gradlew build`
- Run tests: `./gradlew test` (unit tests), `./gradlew connectedAndroidTest` (instrumented tests)
- Run single test: `./gradlew test --tests "ExampleUnitTest.addition_isCorrect"`
- Lint: `./gradlew lint`
- Clean: `./gradlew clean`

## Code Style Guidelines
- **Language**: Kotlin with Android Compose UI and Material3
- **Package structure**: `br.com.renanalencar.tesseractocr.{ui,data,domain}`
- **Imports**: Use qualified imports, avoid star imports (see OcrScreen.kt for reference)
- **Naming**: camelCase for variables/functions, PascalCase for classes and data classes
- **Compose**: Use `@Composable` functions, `@OptIn(ExperimentalMaterial3Api::class)` when needed
- **ViewModels**: Use private `MutableStateFlow` with public `StateFlow` exposure pattern
- **Coroutines**: Use `viewModelScope.launch` and `withContext(Dispatchers.IO)` for background work
- **Error handling**: Use try/catch blocks, log errors with `Log.d/e/w`, return meaningful error messages
- **Dependencies**: Use version catalog (libs.versions.toml) for all dependencies
- **Testing**: JUnit for unit tests (`@Test` functions), AndroidJUnit4 for instrumented tests (`@RunWith`)

## Architecture
- MVVM with Compose UI, Repository pattern for data access
- Target SDK 36, Min SDK 34, Java 11 compatibility
- Use dependency injection through constructor parameters (see OcrViewModel)