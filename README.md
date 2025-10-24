# TesseractOCR Android App

An Android application that performs Optical Character Recognition (OCR) using Tesseract 4 Android library. The app allows users to select images from their device and extract text in multiple languages using a modern Material 3 UI built with Jetpack Compose.

## Features

- 📷 **Image Selection**: Pick images from device gallery
- 🔤 **Text Recognition**: Extract text from images using Tesseract OCR engine
- 🌐 **Multi-language Support**: Supports English, Simplified Chinese, and Traditional Chinese
- 📱 **Modern UI**: Built with Jetpack Compose and Material 3 design
- ⚡ **Real-time Processing**: Live processing status with progress indicators
- 📋 **Scrollable Results**: View extracted text in a scrollable card view

## Screenshots

The app provides a clean, intuitive interface with:
- Language selection dropdown
- Image picker integration
- Real-time processing feedback
- Scrollable text output display

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **OCR Engine**: Tesseract 4 Android
- **Design System**: Material 3
- **Minimum SDK**: 34 (Android 14)
- **Target SDK**: 36
- **Build System**: Gradle with Kotlin DSL

## Dependencies

- **Core Android**: AndroidX Core KTX, Lifecycle Runtime
- **Compose**: Compose BOM, UI, Material3, Activity Compose
- **OCR**: Tesseract4Android OpenMP
- **Architecture**: ViewModel Compose, Lifecycle Runtime Compose
- **Testing**: JUnit, AndroidX Test, Espresso

## Project Structure

```
app/src/main/java/br/com/renanalencar/tesseractocr/
├── data/
│   └── OcrRepository.kt          # Data layer for OCR operations
├── domain/
│   └── OcrUseCase.kt            # Business logic layer
├── ui/
│   ├── theme/                   # App theming (Color, Theme, Type)
│   ├── OcrScreen.kt             # Main OCR screen composable
│   └── OcrViewModel.kt          # UI state management
└── MainActivity.kt              # Entry point activity

app/src/main/assets/tessdata/    # Tesseract language data files
├── eng.traineddata             # English language model
├── chi_sim.traineddata         # Simplified Chinese language model
└── chi_tra.traineddata         # Traditional Chinese language model
```

## Setup and Installation

### Prerequisites

- Android Studio Hedgehog or later
- Android SDK 34 or higher
- JDK 11

### Building the Project

1. Clone the repository:
```bash
git clone <repository-url>
cd TesseractOCR
```

2. Open the project in Android Studio

3. Sync the project with Gradle files

4. Build and run:
```bash
./gradlew build
```

### Available Gradle Tasks

- **Build**: `./gradlew build`
- **Clean**: `./gradlew clean`
- **Unit Tests**: `./gradlew test`
- **Instrumented Tests**: `./gradlew connectedAndroidTest`
- **Lint Check**: `./gradlew lint`

## Architecture

The app follows Clean Architecture principles with MVVM pattern:

- **UI Layer**: Jetpack Compose screens and ViewModels
- **Domain Layer**: Use cases for business logic
- **Data Layer**: Repository pattern for OCR operations

### Key Components

- **OcrScreen**: Main UI composable with image selection and text display
- **OcrViewModel**: Manages UI state and coordinates OCR operations
- **OcrRepository**: Handles Tesseract OCR engine interactions
- **OcrUseCase**: Encapsulates OCR business logic

## Usage

1. **Launch the app**
2. **Select a language** from the dropdown menu (English, Simplified Chinese, Traditional Chinese)
3. **Tap "Select Image"** to choose an image from your device
4. **Tap "Recognize Text"** to start OCR processing
5. **View the extracted text** in the results card below

## Supported Languages

- 🇺🇸 **English** (`eng`)
- 🇨🇳 **Simplified Chinese** (`chi_sim`)
- 🇹🇼 **Traditional Chinese** (`chi_tra`)

Additional language models can be added by placing the corresponding `.traineddata` files in the `assets/tessdata/` directory.

## Development Guidelines

### Code Style
- Use Kotlin with Compose UI patterns
- Follow Material 3 design guidelines
- Maintain consistent package structure: `ui`, `data`, `domain`
- Use qualified imports, avoid star imports
- Follow camelCase for variables/functions, PascalCase for classes

### Testing
- Unit tests in `src/test/` directory
- Instrumented tests in `src/androidTest/` directory
- Run tests with: `./gradlew test` and `./gradlew connectedAndroidTest`

## Performance Considerations

- OCR processing runs on background threads using Coroutines
- UI remains responsive during text recognition
- Efficient bitmap handling for memory management
- Native library optimization with ABI filters

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes following the code style guidelines
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- [Tesseract4Android](https://github.com/adaptech-cz/Tesseract4Android) for the OCR engine
- [Tesseract OCR](https://github.com/tesseract-ocr/tesseract) for the underlying OCR technology
- Google's Material Design team for the design system