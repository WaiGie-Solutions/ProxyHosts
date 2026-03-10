# Development Plan: ProxyHosts

This document outlines the development roadmap for the **ProxyHosts** Android application. The goal is to provide a local VPN service that emulates a virtual `hosts` file for DNS resolution, prioritizing internal entries.

## Project Vision
A local VPN app where users can manage hostname-to-IP mappings. The app routes traffic through its VPN service, resolves DNS using internal mappings first, and falls back to system DNS if no match is found, with intelligent air-gap detection.

## 1. Architecture & Tech Stack
- **Architecture**: Clean Architecture (Data, Domain, Presentation).
- **UI**: Jetpack Compose.
- **Dependency Injection**: Hilt.
- **Persistence**: Room Database (for Host entries).
- **Reactive Programming**: Kotlin Coroutines & Flow (StateFlow).
- **Networking**: `VpnService` and TUN interface handling.
- **Testing**: JUnit for TDD cycle.

## 2. Development Phases

### Phase 1: Core Foundation & Data Layer
- [x] **DI Setup**: Configure Hilt for the project.
- [ ] **Domain Models**: Define `HostEntry` (host, ip, description, enabled).
- [ ] **Data Layer (Persistence)**:
    - Setup Room database and `HostEntryDao`.
    - Implement `HostEntryRepository`.
- [ ] **Domain Layer (Use Cases)**:
    - `GetHostEntriesUseCase`
    - `SaveHostEntryUseCase`
    - `DeleteHostEntryUseCase`
    - `GetIpForHostUseCase` (Core logic for resolution).

### Phase 2: Host Management UI
- [ ] **Host List Screen**: Display all virtual host entries.
- [ ] **Add/Edit Host Entry**: UI and logic to manage individual mappings.
- [ ] **Settings Screen**: Basic toggle for VPN and global app routing settings.

### Phase 3: VPN Service Implementation
- [ ] **LocalVpnService**: Extend `VpnService` and handle lifecycle.
- [ ] **TUN Interface**: Setup the TUN interface to intercept IP packets.
- [ ] **App Filtering**: Logic to include/exclude specific apps from the VPN tunnel.

### Phase 4: DNS Resolution & Routing Logic
- [ ] **Internal DNS Resolver**:
    - intercept DNS packets (UDP port 53).
    - Logic: Check `HostEntryRepository` for matches.
    - Fallback: Use system default DNS if no match is found.
- [ ] **Air-Gap Detection**:
    - Implement connectivity checks.
    - Fail fast on external DNS resolution if the device is air-gapped and no internal match exists.
- [ ] **Packet Processing**: Handle TCP/UDP routing through the TUN interface to the internet.

### Phase 5: Refinement & Testing
- [ ] **TDD Compliance**: Ensure all logic is covered by unit tests (as per `Agents.md`).
- [ ] **Performance Tuning**: Optimize packet handling in the VPN service to minimize latency.
- [ ] **UI/UX Polish**: Material 3 styling and intuitive controls.

## 3. Key Requirements Implementation Details

### DNS Priority Logic
1. Receive DNS Query for `example.com`.
2. Query Local Database for `example.com`.
3. If found, return the mapped IP immediately.
4. If NOT found:
    - Check if the environment is air-gapped.
    - If air-gapped: Fail resolution immediately.
    - If NOT air-gapped: Forward query to system default DNS.

### Air-Gap Detection
The app must detect if a public internet connection is available before attempting external DNS resolution. This prevents long timeouts when the user is intentionally in an isolated environment.

## 4. TDD Cycle for Agents
Every task in this plan must follow the **Red-Green-Refactor** cycle defined in `Agents.md`. No code should be added to the production source set without a corresponding (and initially failing) test in the test source set.
