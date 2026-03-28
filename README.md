# ProxyHosts

An Android application that provides local DNS-based proxy and custom host management through a device-wide VPN tunnel.

## Overview

ProxyHosts intercepts DNS queries on your Android device and resolves them based on a user-defined hosts file. This allows you to:

- Redirect domains to custom IP addresses for development, testing, or network management
- Create custom domain redirections
- Implement network-wide filtering without requiring root access

## Features

- **Local VPN-based DNS Proxy**: Uses Android's VpnService API to intercept all DNS traffic
- **Host Entry Management**: Add, edit, and delete custom host mappings
- **Air Gap Detection**: Automatically detects when the device is offline to conserve battery
- **System DNS Fallback**: Falls back to system DNS resolvers when local resolution isn't possible
- **Background Service**: Runs as a persistent foreground service with notification
- **Material Design 3**: Modern, clean UI built with Jetpack Compose

## Screenshots

The app features two main screens:

1. **Host List**: Manage your custom host entries with add/edit/delete functionality
2. **Settings**: Configure app behavior and VPN status

## Getting Started

### Prerequisites

- Android Studio Ladybug or later
- Android SDK 36
- Gradle 9.5.x
- JDK 11+

### Building the Project

```bash
# Clone the repository
git clone https://github.com/yourusername/ProxyHosts.git
cd ProxyHosts

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

### Running Tests

```bash
# Run unit tests
./gradlew test

# Run tests with coverage report
./gradlew koverHtmlReport
```

### Code Quality Checks

```bash
# Run Detekt static analysis
./gradlew detekt

# Run Android Lint
./gradlew lint
```

## Architecture

This project follows **Clean Architecture** principles with clear separation of concerns:

```
app/
├── src/main/java/com/waigiesolutions/proxyhosts/
│   ├── data/           # Data layer - repositories, data sources
│   ├── domain/         # Domain layer - business logic, use cases
│   ├── presentation/   # Presentation layer - ViewModels, Compose UI
│   ├── di/             # Dependency injection modules
│   ├── service/        # VPN and DNS services
│   └── ui/             # UI theme and styling
```

### Key Components

| Layer | Components |
|-------|------------|
| **Data** | `HostEntryRepositoryImpl`, `HostEntryDao`, `SystemExternalResolver`, `VpnManagerImpl` |
| **Domain** | `HostEntry` (model), `GetHostEntriesUseCase`, `SaveHostEntryUseCase`, `DeleteHostEntryUseCase`, `GetIpForHostUseCase` |
| **Presentation** | `HostListViewModel`, `SettingsViewModel`, `HostListScreen`, `SettingsScreen` |
| **Service** | `LocalVpnService`, `DnsPacketProcessor`, `DnsResolver` |

### Technology Stack

- **Language**: Kotlin 2.3.20
- **UI**: Jetpack Compose with Material 3 (BOM 2026.03.01)
- **Architecture**: MVVM + Clean Architecture
- **DI**: Hilt 2.59.2
- **Database**: Room 2.8.4
- **Async**: Kotlin Coroutines + Flow 1.10.2
- **Testing**: JUnit 4.13.2, MockK 1.14.9, Robolectric 4.16.1
- **Code Coverage**: Kover 0.9.8
- **Static Analysis**: Detekt 1.23.8
- **Build**: AGP 9.1.0, Gradle 9.5.0-milestone-7

## Development Standards

This project follows strict development practices:

- **Test-Driven Development (TDD)**: All new features require failing tests first
- **100% Coverage**: Business logic (ViewModels, UseCases, Repositories) must have complete code and branch coverage
- **Static Analysis**: No Detekt or Android Lint warnings permitted
- **Clean Architecture**: Dependencies only point inward toward the Domain layer

See [AGENTS.md](AGENTS.md) for detailed AI agent development guidelines.

## Permissions

The app requires the following permissions:

- `INTERNET` - For DNS resolution and network communication
- `ACCESS_NETWORK_STATE` - To detect network connectivity changes
- `FOREGROUND_SERVICE` - To run the VPN service in the background
- `FOREGROUND_SERVICE_SPECIAL_USE` - Specifically for VPN functionality

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes following the TDD cycle
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

Before submitting:
- Ensure all tests pass (`./gradlew test`)
- Maintain or improve code coverage (`./gradlew koverHtmlReport`)
- Fix any Detekt issues (`./gradlew detekt`)
- Fix any Android Lint issues (`./gradlew lint`)

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE.md) file for details.

## Acknowledgments

- Built with [Google's Android Architecture Components](https://developer.android.com/topic/architecture)
- Uses [miniDNS](https://github.com/AgentPlus/MiniDNS) for DNS packet processing
- Inspired by similar hosts-based DNS proxy applications
- App icon designed by [Daryl Pong](https://www.linkedin.com/in/darylpong/)
