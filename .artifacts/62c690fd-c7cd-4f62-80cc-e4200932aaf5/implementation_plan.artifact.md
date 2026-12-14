# Electronic Ticketing (E-Ticketing) Implementation Plan

Integrate an electronic ticketing system with on-board cash payment, QR code generation/scanning, client and responsible roles, and DEMO mode into **Transporti TN**, preserving all existing 10 screens and architecture.

## User Review Required

> [!IMPORTANT]
> - **QR Code Library**: We will include a lightweight QR code generation library (like ZXing core / Android Embedded ZXing or a pure Kotlin QR generator) for generating and scanning QR codes via CameraX / ML Kit / ZXing integration.
> - **Roles**: Users are assigned `CLIENT` by default upon registration. `RESPONSIBLE` accounts can be managed in Firestore (`role = "RESPONSIBLE"`).
> - **DEMO Mode**: All tickets are clearly marked with a "DEMO" badge and indicator, indicating they are not valid for actual travel.

## Open Questions

- None at this stage; requirements align with Clean Architecture and the provided mockups.

## Proposed Changes

### Domain Layer (`tn.transportitn.app.domain`)
- **[NEW]** `domain/models/Ticket.kt`: `Ticket`, `NewTicket`, `PaymentStatus` (PENDING, PAID, CANCELLED), `TicketStatus` (VALID, USED, EXPIRED, CANCELLED), `TicketError`, `TicketResult`.
- **[NEW]** `domain/use_cases/TicketUseCases.kt`: `CreateTicketUseCase`, `ObserveMyTicketsUseCase`, `ObserveAllTicketsForResponsibleUseCase`, `GetTicketByTokenUseCase`, `ConfirmCashPaymentUseCase`, `MarkTicketAsUsedUseCase`, `CancelTicketUseCase`.
- **[NEW]** `data/repositories/TicketRepository.kt` interface.

### Data Layer (`tn.transportitn.app.data`)
- **[NEW]** `data/data_sources/remote/dto/RemoteTicketDto.kt` and mapper.
- **[NEW]** `data/data_sources/remote/TicketsRemoteDataSource.kt` (Firestore: `users/{uid}/tickets/{id}` and global query for responsible).
- **[NEW]** `data/repositories/TicketRepositoryImpl.kt`.
- **[MODIFY]** `di/AppModule.kt`: Provide `TicketsRemoteDataSource` and `TicketRepository`.

### UI & Navigation (`tn.transportitn.app.ui`)
- **[NEW]** `ui/ticket/`: State holders, ViewModels, and UI screens for ticket creation, generated ticket confirmation, "My Tickets" list (with tabs: All, Valid, Used), and ticket details with QR code.
- **[NEW]** `ui/ticket_scanner/`: Responsible space, QR scanner (CameraX / ZXing), scan result verification, cash payment confirmation, and boarding validation.
- **[MODIFY]** `ui/Screen.kt`: Add new routes for tickets and responsible scanner/space.
- **[MODIFY]** `MainActivity.kt`: Wire up new routes and role-based navigation.
- **[MODIFY]** `JourneyDetailsScreen` / `ReservationFormScreen`: Add "Obtenir mon ticket" button for Bus/Train.
- **[MODIFY]** `SettingsContent.kt`: Add entry for "Mes tickets" and "Espace Responsable" (if user role is RESPONSIBLE).

### Internationalization
- **[MODIFY]** `values/strings.xml`, `values-en/strings.xml`, `values-ar/strings.xml`: Add all strings for ticketing, DEMO badges, payment status, ticket status, scanner, and responsible space in French, English, and Arabic (with RTL).

## Verification Plan

### Automated Tests
- Unit tests for `CreateTicketUseCase` and ticket state validation.
- Run build and unit tests via Gradle.

### Manual Verification
- Deploy to emulator and verify:
  1. Client flow: Select Bus/Train from Journey → "Obtenir mon ticket" → Ticket generated with QR code → "Mes tickets" with filters (All, Valid, Used).
  2. Responsible flow: Log in as responsible → Scan QR Code → Verify ticket status → Confirm cash payment on board → Validate boarding.
  3. DEMO indicators visible everywhere.
  4. Language switching (FR, EN, AR RTL).
