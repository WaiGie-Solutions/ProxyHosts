# ProxyHosts App Module

This document provides technical details about the ProxyHosts Android application architecture and implementation.

## Project Structure

```
app/
├── build.gradle.kts           # App-level build configuration
├── proguard-rules.pro         # ProGuard rules
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   ├── java/com/waigiesolutions/proxyhosts/
    │   │   ├── data/           # Data layer
    │   │   ├── domain/         # Domain layer
    │   │   ├── presentation/  # Presentation layer
    │   │   ├── di/             # Hilt modules
    │   │   ├── service/        # VPN service
    │   │   └── ui/             # Theme
    │   └── res/                # Resources
    └── test/                   # Unit tests
```

## Data Layer

### Room Database

The app uses Room for persistent storage of host entries.

- **Entity**: `HostEntryEntity` - database model
- **DAO**: `HostEntryDao` - data access object
- **Database**: `AppDatabase` - Room database

### Repositories

| Repository | Implementation | Responsibility |
|------------|----------------|----------------|
| `HostEntryRepository` | `HostEntryRepositoryImpl` | CRUD operations for host entries |
| `VpnStatusRepository` | In-memory Flow | Tracks VPN active state |

### DNS Resolution

- **SystemExternalResolver**: Delegates to system DNS resolvers
- **ConnectivityAirGapDetector**: Detects network availability

## Domain Layer

### Models

- **HostEntry**: Domain model representing a single host mapping (domain -> IP)

### Use Cases

| Use Case | Description |
|----------|-------------|
| `GetHostEntriesUseCase` | Retrieves all host entries from repository |
| `SaveHostEntryUseCase` | Creates or updates a host entry |
| `DeleteHostEntryUseCase` | Removes a host entry |
| `GetIpForHostUseCase` | Resolves IP address for a hostname |

### Interfaces

- `ExternalResolver`: Abstraction for DNS resolution
- `VpnManager`: Interface for VPN lifecycle management
- `AirGapDetector`: Interface for network connectivity detection

## Presentation Layer

### ViewModels

- **HostListViewModel**: Manages host list UI state and operations
- **SettingsViewModel**: Manages settings screen state

### Screens (Compose)

- **HostListScreen**: Main screen for managing host entries
- **AddEditHostDialog**: Dialog for adding/editing host entries
- **SettingsScreen**: App settings and VPN status

## VPN Service

### How It Works

The `LocalVpnService` implements Android's `VpnService` API to create a local VPN tunnel:

1. **VPN Establishment**: Creates a TUN interface with the address `10.0.0.2/32`
2. **Packet Interception**: All network traffic flows through the VPN interface
3. **DNS Processing**: DNS packets are extracted and processed by `DnsPacketProcessor`
4. **Resolution**: Host entries are checked first, then system DNS is queried as fallback

### VPN Interface Configuration

```kotlin
// Interface: 10.0.0.2/32
// DNS Server: 10.0.0.1
// Routes: 10.0.0.1/32 (DNS traffic only)
```

### Packet Flow

```
Device App → TUN Interface → LocalVpnService → DnsPacketProcessor
                ↓                                      ↓
         Read DNS Query                      Check HostEntries
                ↓                                      ↓
         Process DNS Query              →    Resolve from System DNS
                ↓                                      ↓
         Write DNS Response             →    Return to TUN Interface
                ↓
         Device App receives response
```

## Dependency Injection

The app uses Hilt for dependency injection with the following modules:

| Module | Description |
|--------|-------------|
| `DispatcherModule` | Provides coroutine dispatchers |
| `ServiceModule` | Provides service-related dependencies |
| `RepositoryModule` | Provides repository implementations |
| `DnsModule` | Provides DNS resolution dependencies |
| `DatabaseModule` | Provides Room database and DAOs |

### Custom Dispatcher Annotations

- `@IoDispatcher` - For I/O-bound operations
- `@DefaultDispatcher` - For CPU-bound operations

## Testing

### Unit Tests

- Located in `src/test/java/`
- Uses JUnit 5, MockK, and Kotlin Coroutines Test
- Robolectric for Compose UI testing

### Coverage Requirements

- **Enforced Minimum**: 100% overall coverage (enforced by Kover)
- **Target**: 100% on business logic (ViewModels, UseCases, Repositories)

### Running Tests

```bash
# Run all tests
./gradlew test

# Run with coverage
./gradlew koverHtmlReport

# Open HTML report
open app/build/reports/kover/index.html
```

## Code Quality

### Detekt

Static analysis configuration in `config/detekt/detekt.yml`

```bash
./gradlew detekt
```

### Android Lint

```bash
./gradlew lint
```

### Submission Checklist

- [ ] All tests pass (`./gradlew test`)
- [ ] Coverage maintained/improved (`./gradlew koverHtmlReport`)
- [ ] No Detekt issues (`./gradlew detekt`)
- [ ] No Android Lint issues (`./gradlew lint`)

## Build Configuration

- **Min SDK**: 23 (Android 6.0)
- **Target SDK**: 36 (Android 16)
- **Compile SDK**: 36
- **Java Version**: 11

## Key Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| Jetpack Compose BOM | 2026.03.01 | UI Framework |
| Hilt | 2.59.2 | Dependency Injection |
| Room | 2.8.4 | Local Database |
| Kotlin Coroutines | 1.10.2 | Async Operations |
| MiniDNS | 1.1.1 | DNS Packet Parsing |
| Kover | 0.9.8 | Code Coverage |
| Detekt | 1.23.8 | Static Analysis |

## Version Compatibility

- **AGP**: 9.1.0
- **Gradle**: 9.5.0-milestone-7
- **Kotlin**: 2.3.20
- **Compose Compiler**: Kotlin Compose Compiler plugin (bundled with Kotlin)
