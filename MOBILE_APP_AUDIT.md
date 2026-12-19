# Mobile App Audit: Booknpay Passenger Rebuild

**Scope.** Read-only source/configuration audit for the passenger-app rebuild. The requested backend contract is treated as authoritative. `NOT FOUND` means absent from inspected source or not specified in the supplied backend contract. No build, test, lint, dependency resolution, or source-code change was performed. Only this audit document was written.

## 1. Build And Stack

- **Modules:** one Android application module, `:app`; no other Gradle modules are included by `settings.gradle.kts`.
- **Gradle wrapper:** 9.3.1 (`gradle/wrapper/gradle-wrapper.properties`).
- **AGP:** 9.1.1. **Kotlin:** 2.2.10 (Compose, serialization and parcelize plugins). **KSP:** 2.3.2. **Google Services Gradle plugin:** 4.4.4. **Hilt Gradle plugin/runtime:** 2.59.2. Foojay toolchain resolver plugin: 1.0.0.
- **Compose BOM:** 2026.03.01. **Navigation Compose:** 2.9.7. **Hilt Navigation Compose:** 1.3.0.
- **Android SDK:** `compileSdk` 36, `minSdk` 26, `targetSdk` 35. **Java/Kotlin bytecode target:** 11. `versionCode` 1; `versionName` 1.0.
- **Build types:** `debug` with minification off; `release` with minification on. **Flavors:** NOT FOUND. **Custom signing config:** NOT FOUND. No release signing configuration is defined in `app/build.gradle.kts`; a production-signed release is not established by this project configuration.
- **R8/ProGuard:** enabled for release using `proguard-android-optimize.txt` and `app/proguard-rules.pro`. Rules broadly keep Firebase, all app data models, Hilt, Retrofit, OkHttp, Ktor, Gson, ZXing, Room and serialization classes. Revisit/remove Firebase and unused networking keep rules after migration; broad keep rules reduce optimization. Shrinker behavior was not tested.
- **Dependency versions below** are declared in `gradle/libs.versions.toml` and `app/build.gradle.kts`. Compose artifacts without individual catalog versions are governed by Compose BOM 2026.03.01. Firebase artifacts are governed by Firebase BOM 34.11.0, so their individual resolved versions are **NOT FOUND** without dependency resolution. No dependency resolution was run.

**Declared direct dependencies**

| Group | Libraries and declared versions |
|---|---|
| AndroidX | `androidx.core:core-ktx` 1.18.0; `lifecycle-runtime-ktx`, `lifecycle-runtime-compose`, and `lifecycle-viewmodel-compose` 2.10.0; `activity-compose` 1.13.0; `core-splashscreen` 1.2.0 |
| Compose | Compose BOM 2026.03.01; `ui`, `ui-graphics`, `ui-tooling-preview`, Material 3, animation, Material icons extended, Compose UI test JUnit4, tooling, and test manifest use BOM-managed versions. Additionally, `androidx.compose.ui:ui` and `androidx.compose.runtime:runtime` are explicitly declared at 1.10.6. |
| Navigation | `androidx.navigation:navigation-compose` 2.9.7 |
| Hilt | `hilt-android` and `hilt-compiler` 2.59.2; `hilt-navigation-compose` 1.3.0; `hilt-work` and its compiler 1.3.0 |
| Room | `room-runtime`, `room-ktx`, `room-compiler` 2.8.4 |
| Retrofit / OkHttp | Retrofit 3.0.0; Gson converter 3.0.0; OkHttp and logging-interceptor 5.3.2 |
| Ktor | client core, Android engine, content negotiation, Kotlinx JSON serialization, and logging 3.4.2 |
| Firebase | Firebase BOM 34.11.0; Auth, Firestore, Messaging, Analytics, Storage (individual artifact versions BOM-managed) |
| Google identity / location | AndroidX credentials and credentials Play Services 1.5.0; `googleid` 1.2.0; Play Services Location 21.3.0; Kotlin coroutines Play Services 1.10.2 |
| Work / media / QR | WorkManager KTX 2.11.2; Coil Compose 2.7.0; ZXing core 3.5.4; Lottie Compose 6.7.1 |
| Local preferences / logging / coroutines | DataStore Preferences 1.2.1; Timber 5.0.1; Kotlin coroutines Android 1.10.2 |
| Tests | JUnit 4.13.2; AndroidX JUnit 1.3.0; Espresso 3.7.0; Compose UI test JUnit4 via BOM |

Both Retrofit/OkHttp and Ktor are declared, but **NOT FOUND** in app source as configured API clients. The explicit Compose UI/runtime 1.10.6 declarations coexist with BOM-managed Compose artifacts; inspect resolved dependency alignment during a later build, not in this read-only audit.

## 2. Firebase Inventory

Firebase currently owns the data plane and session, not just push notifications. The app must replace these Firebase Auth/Firestore paths before removing those Firebase dependencies.

| File / class | Firebase use, data read/written | Screens/callers that depend on it |
|---|---|---|
| `data/repository/AuthRepositoryImp.kt` / `AuthRepositoryImp` | Firebase Auth email sign-in, account creation, Google credential sign-in, sign-out, reset email, current-user/auth-state listener. Firestore `users/{uid}` profile reads/writes; signup writes profile fields and timestamps. | `LoginScreen` / `LoginViewModel`, `RegisterScreen` / `RegisterViewModel`, `ForgotPasswordScreen` / `ForgotPasswordViewModel`, `SplashViewModel`; profile and home also call auth/profile operations. |
| `util/GoogleSignInHelper.kt` / `GoogleSignInHelper` | Gets Google ID credentials and exchanges ID token for a Firebase Auth credential. | Google sign-in path in login UI/ViewModel. Google OAuth is not part of the supplied target auth contract; defer/remove unless separately required. |
| `data/repository/FirebaseBookingRepository.kt` / `FirebaseBookingRepository` | Reads/writes Firestore `bookings`; reads and transactionally updates `schedules` booked seats/availability; filters bookings using Firebase Auth UID. Cancels only pending bookings and releases seats. | `BookingRepositoryImpl`, `BookingViewModel`, `MyTicketsViewModel`, `HomeViewModel`, profile booking counts. |
| `data/repository/FirebaseScheduleRepository.kt` / `FirebaseScheduleRepository` | Reads `schedules` (active/upcoming, company schedules, seat availability); snapshot listeners and one-shot reads. | `HomeViewModel`, `SearchViewModel`, `BookingViewModel`, route/schedule views and `ScheduleRepositoryImpl`. |
| `data/repository/FirebaseRouteRepository.kt` / `FirebaseRouteRepository` | Reads `routes`, including origin, destination, stop data and route identifiers. | `HomeViewModel`, `SearchViewModel`, `BookingViewModel`, route screens and schedule composition. |
| `data/repository/FirebaseCompanyRepository.kt` / `FirebaseCompanyRepository` | Reads active documents in `companies`. | `HomeViewModel`; company list/detail paths also use Firestore directly. |
| `ui/company/CompanyViewModel.kt` / `CompanyViewModel` | Direct snapshot listeners on `companies` and `companies/{companyId}/services`; reads company/service records. | `CompanyScreen`, `CompanyDetailScreen`. Listener on the company list is not retained/removed in this ViewModel. |
| `data/repository/UserRepository.kt` / `UserRepository` | Firestore listener and merged writes on `users/{uid}` using Firebase Auth UID. | `ProfileViewModel` / `ProfileScreen`. |
| `domain/repository/NotificationsRepository.kt` / `NotificationRepository` | Reads current user’s `notifications`; writes read timestamps, deletes one/all; computes unread count. This is a Firestore in-app inbox, distinct from FCM. | `NotificationViewModel` / `NotificationsScreen`; `HomeViewModel` unread count; cleanup is called during profile logout. |
| `ui/stations/stationsViewModel.kt` / `StationViewModel` | Direct snapshot listener reading `stations`. | `StationsScreen`. Listener is not retained/removed in this ViewModel. |
| `ui/splash/SplashViewModel.kt` / `SplashViewModel` | Checks `FirebaseAuth.currentUser` to choose home/auth destination. | Splash-to-auth/home routing. |
| `ui/booking/BookingViewModel.kt` / `BookingViewModel` | Directly injects Firebase schedule and route repositories; booking writes go through `BookingRepository`. | `BookingScreen`, seat selection and passenger steps. |
| `ui/home/HomeScreenViewModel.kt` / `HomeViewModel` | Directly uses Firebase schedule, booking, route, company, notification and auth repositories for home content, user name, schedules, trips and unread count. | `HomeScreen`. |
| `ui/search/SearchViewModel.kt` / `SearchViewModel` | Reads routes and schedules through Firebase repositories, then filters/sorts locally. | `SearchScreen`. |
| `ui/routes/RouteScheduleViewModel.kt` / `RouteScheduleViewModel`; `ui/routes/RouteScreen.kt` | Firebase route/schedule access for route lists and route schedules. | `RouteScreen`, `RouteScheduleScreen`. |
| `ui/ticket/MyTicketsViewModel.kt` / `MyTicketsViewModel` | Subscribes to user bookings through `FirebaseBookingRepository`; invokes local booking-approved notification helper when status changes. | `MyTicketsScreen` and `TicketScreen`. |
| `di/AppModule.kt` / `AppModule` | Provides singleton `FirebaseAuth`, `FirebaseFirestore`, and Firebase repository instances. | Hilt graph for the callers above. |
| `domain/repository/AuthRepository.kt` / `AuthRepository` | Interface exposes `FirebaseUser` in its public API. | Auth ViewModels and consumers; this interface must become Firebase-agnostic. |
| `data/model/Booking.kt` / `Booking`, `Passenger` | `Timestamp` fields and Firestore `IgnoreExtraProperties`; Room `Booking` entity embeds Firebase types. | Booking repository, Room persistence, ticket and home UI. |
| `data/model/Route.kt` / `Route`, `data/model/Schedule.kt` / `Schedule`, `data/model/User.kt` / `User`, `data/model/Notification.kt` / `Notification` | Firebase `Timestamp`; `User` additionally uses Firestore document/serialization annotations. | Route/schedule/profile/notification UI and repositories. |
| `util/Converters.kt` / `Converters` | Room type conversion includes Firebase `Timestamp`. | `SafePassDatabase`; remove Firebase timestamp types and converter coupling for API/local models. |

- **Messaging / FCM:** `firebase-messaging` is declared, but **NOT FOUND** in source: no `FirebaseMessaging` token retrieval, `FirebaseMessagingService`, remote-message handler, or token-registration call. The backend FCM registration endpoint is not built yet.
- **Storage:** dependency declared; direct Storage class/API use **NOT FOUND**.
- **Analytics:** dependency declared; direct Analytics class/API use **NOT FOUND**.
- **Crashlytics:** dependency and source use **NOT FOUND**.
- **Other Firebase products:** direct use **NOT FOUND** in inspected source.
- **`app/google-services.json`:** exists and is tracked/committed (`git ls-files` confirmed the path); contents were not opened. It is consumed through the Google Services plugin applied in `app/build.gradle.kts`, with plugin version declared in the root build/catalog. Keep it only if retaining FCM/Google Services; its contents were not audited.

## 3. Architecture

**Packages and DI**

- Root package: `com.example.booknpay`.
- `data/datastore`: onboarding preference; `data/local`: Room database and DAOs; `data/model`: Firestore-shaped/domain/UI data models; `data/repository`: Firebase and Room-backed implementations.
- `domain/repository`: interfaces and notification implementation; `domain/use_case/validation`: email, name, password, phone, passenger name/age/phone validation.
- `ui`: feature packages for auth, booking, company, components, home, navigation, notifications, payment, profile, routes, search, settings, splash, stations, ticket, and theme. `util` contains location, Google sign-in, notification, conversion and result helpers; `workers` contains `UploadTicketWorker`.
- Hilt modules: `di/AppModule.kt` provides Firebase instances, Room and selected Firebase repositories; `di/RepositoryModule.kt` binds `AuthRepositoryImp`, `ScheduleRepositoryImpl`, and `BookingRepositoryImpl`; `di/UseCaseModule.kt` provides validators; `di/PreferenceModule.kt` provides `PreferencesManager`. There is **NOT FOUND** an HTTP/API/network module or Retrofit/Ktor service binding.

**Navigation graph**

`MainActivity.kt` registers these routes: `splash`, `onboarding`, `login`, `register`, `forgot_password`, `home`, `search`, `my_tickets`, `profile`, `notifications`, `booking/{scheduleId}`, `route_schedules/{origin}/{destination}`, `payment/{bookingId}/{totalAmount}`, `ticket/{bookingReference}`, `discover`, `routes`, `settings`, `companies`, `company/{companyId}`, `stations`, and `help`.

`Screen.kt` also declares but `MainActivity.kt` does not register: `confirmation`, static `payment`, `schedule_details/{scheduleId}`, `booking_details/{bookingId}`, `location`, `about`, `contact_us`, `rate_us`, `privacy_policy`, and `parcel_tracker`. The parcel-tracker graph code is commented out. Drawer entries can therefore target destinations that are not registered. Logout from the drawer navigates to login without calling `signOut`; `ProfileViewModel.logout()` is a separate path that does sign out. Payment navigation from `MyTicketsScreen` currently passes a hard-coded amount of `0.0`.

**Screens, ViewModels and repositories**

| Current screen / file | ViewModel | Current repository / data source |
|---|---|---|
| `ui/splash/SplashScreen.kt`, `ui/splash/OnboardingScreen.kt` | `SplashViewModel` for splash; onboarding has no dedicated VM | `FirebaseAuth.currentUser`; `PreferencesManager` onboarding flag |
| `ui/auth/login/LoginScreen.kt` | `LoginViewModel` | `AuthRepository` -> `AuthRepositoryImp` (Firebase Auth/Firestore); validation use cases |
| `ui/auth/register/RegisterScreen.kt` | `RegisterViewModel` | `AuthRepository` -> Firebase Auth/Firestore; validation use cases |
| `ui/auth/forgot_password/ForgotPasswordScreen.kt` | `ForgotPasswordViewModel` is in the same file | `AuthRepository` -> Firebase Auth |
| `ui/home/HomeScreen.kt` | `HomeViewModel` | Firebase schedule/booking/route/company/notification repositories, auth and `LocationService` |
| `ui/search/SearchScreen.kt` | `SearchViewModel` | Firebase schedule and route repositories; filtering/sorting is local |
| `ui/booking/BookingScreen.kt`, `SeatSelectionScreen.kt`, `components/PassangerDetailsScreen.kt`, `components/ConfirmationScreen.kt` | `BookingViewModel` | Firebase schedule/route repositories and `BookingRepository` -> `BookingRepositoryImpl` -> Firestore; Room cache writes |
| `ui/payment/PaymentScreen.kt` | `PaymentViewModel` is declared in the same file | No repository/API. Mobile-money API and Firestore polling are TODOs; cash path simulates success after a delay. |
| `ui/ticket/MyTicketsScreen.kt` | `MyTicketsViewModel` | `FirebaseBookingRepository`; notification helper |
| `ui/ticket/TicketScreen.kt` | Reuses `MyTicketsViewModel` | Same Firestore-backed booking list; QR is generated from a locally fabricated booking-reference string |
| `ui/profile/ProfileScreen.kt` | `ProfileViewModel` | `UserRepository`, `AuthRepository`, `BookingRepository`, `NotificationRepository`, `ThemeRepository` |
| `ui/notifications/NotificationsScreen.kt` | `NotificationViewModel` | `NotificationRepository` (Firestore inbox) |
| `ui/routes/RouteScreen.kt`, `RouteScheduleScreen.kt` | `RouteScheduleViewModel` for schedule flow; route screen also consumes Firebase repos | Firebase route/schedule repositories |
| `ui/home/components/DiscoveryScreen.kt` (`DiscoverScreen`) | None | Hard-coded sample operators/routes/prices; no repository or API source |
| `ui/company/CompanyScreen.kt`, `CompanyDetailScreen.kt` | `CompanyViewModel` | Direct Firestore company and service listeners |
| `ui/stations/StationsScreen.kt` | `StationViewModel` | Direct Firestore `stations` listener |
| `ui/settings/SettingsScreen.kt` | `SettingsViewModel` | Theme/settings preference; other settings behavior is not established as server-backed |
| `ui/components/PlaceholderScreen.kt` | None | Static placeholder |

**Room and models**

- `data/local/SafePassDatabase.kt`: `SafePassDatabase`, version 4, entities `Route`, `Schedule`, `Booking`; `exportSchema = false`; `Converters` registered. `AppModule` uses `fallbackToDestructiveMigration()` and registers no migration objects. **Migrations: NOT FOUND.** Destructive fallback risks deleting cached tickets/bookings on schema upgrades.
- DAOs: `RouteDao` inserts and lists routes; `ScheduleDao` inserts/lists/searches schedules, mutates available-seat count locally, and gets schedule by ID; `BookingDao` inserts/deletes/lists bookings and gets by booking/user ID.
- `Ticket.kt` is annotated `@Entity(tableName = "tickets")`, but is not in `SafePassDatabase.entities`; no `TicketDao` found. It is not an offline ticket cache.
- `ScheduleDao.searchSchedules()` joins `schedules` to `routes`, but no production call to `RouteDao.insertRoutes()` was found in the inspected repository path. Offline/local results may therefore be empty even when schedules are cached.
- Models include `Booking`/`Passenger`, `Route`/`Stop`, `Schedule`, `Ticket`, `User`, `Company`/`CompanyService`, `Notification`, `Station`, `ScheduleDetails`, `TicketDetails`, `RegisterRequest`, `GoogleSignInModels`, `AuthResult`, and booking/auth result wrappers. These are currently a mix of Firestore models, Room entities and UI/domain models rather than a clean API DTO layer.
- API request/response DTOs for the supplied REST API: **NOT FOUND**. `RegisterRequest` is an app model, not a working HTTP DTO.

**Network and auth**

- Retrofit, Gson converter and OkHttp dependencies are present; Retrofit interfaces/builders, OkHttp client, auth interceptor/authenticator, API calls and REST base URL are **NOT FOUND** in app source.
- Ktor dependencies are present; `HttpClient` construction or PayChangu Ktor calls are **NOT FOUND**. The build file comment claims Ktor is for STK push, while `PaymentViewModel` contains TODOs and the supplied backend instead returns a hosted checkout URL.
- There are no dev/prod API base URLs or environment build config values found. **Base URL and API response schema: NOT FOUND.** Configure separate dev/prod values without committing credentials.
- Auth state and access/refresh tokens are currently managed/persisted by the Firebase Auth SDK. Custom Supabase token storage, refresh logic and secure token storage: **NOT FOUND**. The two DataStore uses found store only onboarding completion (`PreferencesManager`) and dark-mode preference (`ThemeRepository`).
- Target auth must be Supabase GoTrue password login/refresh/signup, customer role only; exact Supabase project URL, public client key/header requirements and exact GoTrue paths are **NOT FOUND** in the supplied contract. Do not invent them. Signup/profile sync endpoint is explicitly not built.

## 4. UI And Theme

- Theme entry point: `ui/theme/Theme.kt`, `BooknpayTheme`, light/dark Material 3 schemes. Colors in `Color.kt`; typography in `Typography.kt`; shapes in `Shape.kt`; `Spacing.kt` and `Elevation.kt` also exist.
- Current primary is blue `#0073B7` (`Brand500`) with blue/indigo `BrandIndigo #2B3896`, amber and teal secondary tokens. It is materially different from the web primary teal `#005A5B` scale and coral `#E8604C` / `#D04F3C`. Teal exists as non-primary tokens, coral tokens were **NOT FOUND**.
- Typography uses `FontFamily.Default` and standard Material sizes, consistent with the web system-font direction. The logo file `app/src/main/res/drawable-nodpi/tibhukebus_logo.png` exists; visual equivalence to `/tibhukebus_logo_transparent.png` was not verified.
- Reusable components under `ui/components`: `AppButton`, `AppCard`, `EmptyState`, `ErrorState`, `LoadingOverlay`, `PriceText`, `SectionHeader`, `StatusChip`, `PlaceholderScreen`, and `Base64` helper. Search has `SearchForm`, `FilterBottomSheet`, `SearchResultSkeleton`; home has schedule, route, action and date components.
- A quick global token remap is possible but incomplete: ticket and passenger UI define private hard-coded brand colors (`BrandIndigo`, `BrandDeep`, `TealGreen`, amber/orange), and other screens include literal colors. Replace these with shared tokens to get consistent teal/coral restyling. Large rounded card styles (including 20–24dp) are also hard-coded in booking/ticket UI.
- `MyTicketsScreen.kt` includes static Unsplash image URL literals; those appear to be sample/placeholder media, not API endpoints. Confirm whether to remove or replace them for the passenger brand.

## 5. Screen-By-Screen Plan

The API names below are exactly those supplied in the request. Where a backend endpoint or callback URL was not supplied, the table says `NOT FOUND` rather than guessing.

| Screen | Exists? (file) | Current data source | Target API endpoint(s) | Work | Size |
|---|---|---|---|---|---|
| Splash | Yes: `ui/splash/SplashScreen.kt` | Firebase auth current-user + onboarding DataStore | Supabase session restoration; GoTrue refresh (exact path/base URL NOT FOUND) | Adapt | S |
| Login | Yes: `ui/auth/login/LoginScreen.kt` | Firebase Auth email login; optional Google credential path | Supabase Auth password login (exact path/base URL NOT FOUND) | Rewrite | M |
| Signup | Yes: `ui/auth/register/RegisterScreen.kt` | Firebase Auth signup + Firestore user profile write | Supabase Auth signup (exact path/base URL NOT FOUND); mobile profile-sync endpoint NOT BUILT | Rewrite | M |
| Forgot password | Yes: `ui/auth/forgot_password/ForgotPasswordScreen.kt` | Firebase Auth reset email | NOT FOUND in supplied API contract; confirm GoTrue recovery route | Adapt | S |
| Home / search | Yes: `ui/home/HomeScreen.kt`, `ui/search/SearchScreen.kt` | Firestore schedules/routes/bookings/companies; client-side filters | `GET /api/search/schedules?origin&destination&date&page&limit&sortBy`; optionally `GET /api/bookings` for upcoming booking summary | Adapt | M |
| Results | Yes: `ui/search/SearchScreen.kt` (results included in search screen) | Firestore-loaded schedule list, filtered/sorted on device; currently no request pagination/date contract | `GET /api/search/schedules?origin&destination&date&page&limit&sortBy` | Adapt | M |
| Trip details with seat map | Yes: `ui/booking/BookingScreen.kt`, `ui/booking/SeatSelectionScreen.kt` | Firebase schedule/route records; seat state locally selected | `GET /api/bookings/details/{scheduleId}` | Adapt | M |
| Seat hold | No server hold; selection UI exists in `ui/booking/SeatSelectionScreen.kt` | Local selection then legacy Firestore transaction during booking | `POST /api/bookings/reserve-seats` with `scheduleId`, `seatNumbers[]`, optional stop IDs; hold lasts 5 minutes | Rewrite | M |
| Passenger details (multiple) | Yes: `ui/booking/components/PassangerDetailsScreen.kt` (filename spelling as committed) | `BookingViewModel` in-memory list, one form per selected seat | Data submitted in `POST /api/bookings/create` with `passengerDetails[]`, `reservationIds[]`, route/company/schedule and seat IDs | Adapt | M |
| Checkout and payment | Yes: `ui/payment/PaymentScreen.kt` | Mock mobile-money polling; simulated cash success; no repository | `POST /api/bookings/create`; `POST /api/payments/paychangu/charge` -> hosted checkout URL; `GET /api/payments/paychangu/verify/{bookingId}` | Rewrite | L |
| Payment return | No App Link/callback route found | NOT FOUND | Verify with `GET /api/payments/paychangu/verify/{bookingId}` after return; exact return URI NOT FOUND | New | M |
| My bookings | Yes: `ui/ticket/MyTicketsScreen.kt` | Firestore live bookings | `GET /api/bookings` | Adapt | M |
| Booking detail | No dedicated detail screen/route; `TicketScreen.kt` is the nearest existing view | Ticket view searches the already-loaded Firebase booking list by reference | `GET /api/bookings/{id}` | Adapt | M |
| Ticket with QR (offline-capable) | Partial: `ui/ticket/TicketScreen.kt` generates a QR, but ticket data is not API-sourced or safely cached | Firebase-backed booking list + locally fabricated `TIBHUKEBUS-{bookingReference}` QR | `GET /api/bookings/{id}/ticket` (confirmed + paid only); cache signed QR payload and ticket fields locally | Rewrite | M |
| Transfer: start/share code | No transfer UI or route found | NOT FOUND | `POST /api/bookings/{id}/transfer` | New | M |
| Transfer: enter code and accept | No transfer UI or route found | NOT FOUND | `GET /api/transfers/lookup?code=`; `POST /api/transfers/{id}/accept` with passenger first/last names | New | M |
| Transfer: seller confirm/cancel | No transfer UI or route found | NOT FOUND | `POST /api/transfers/{id}/confirm`; `POST /api/transfers/{id}/cancel` | New | S |
| Transfers list | No transfer UI or route found | NOT FOUND | `GET /api/transfers` | New | S |
| Notifications | Yes: `ui/notifications/NotificationsScreen.kt` | Firestore inbox; no FCM handling | `GET /api/notifications/list`; FCM token registration endpoint NOT BUILT | Adapt | S |
| Profile | Yes: `ui/profile/ProfileScreen.kt` | Firestore user document, Firebase auth, booking counts, theme DataStore | Profile-sync endpoint NOT BUILT; Supabase Auth user metadata may be available, but exact sync contract NOT FOUND | Adapt | M |

Keep the backend authoritative for availability, booking/payment state and ticket validity. Send `{}` as the JSON body for any POST endpoint in the contract that takes no data. Do not expose a paid-booking cancel action: no refund flow or cancellation endpoint is supplied. The backend says ticket details/QR are available only for confirmed + paid bookings, so do not generate or display a scannable ticket for pending/unpaid bookings.

## 6. MVP Gaps

- Supabase Auth session model and secure persistence: no access/refresh token store. Add encrypted local persistence backed by Android Keystore (for example DataStore with a Keystore-protected encryption key); never put tokens in Room, logs, backups or navigation arguments. Revisit backup exclusions after choosing storage.
- Auth refresh serialization and API authorization: no Bearer token interceptor/authenticator, refresh flow, 401 retry policy, logout/session-expiry handling or customer-role rejection path.
- Network setup: dev/prod base URL configuration, API service interfaces, DTOs, serializers/error envelope, timeouts, retry policy and pagination integration are all NOT FOUND.
- Booking transaction UX: implement 5-minute hold countdown, reservation expiry/seat conflict behavior, exact reservation response parsing, then create booking with returned `reservationIds[]`. Exact hold release endpoint and response schema: NOT FOUND.
- PayChangu hosted checkout launch, return/deep-link handling, status verification, duplicate-return handling and verified success UI are missing. Exact payment return URI and checkout browser mechanism are NOT FOUND.
- Ticket: call ticket endpoint only for paid/confirmed bookings, render the signed server payload with ZXing, cache a minimal ticket snapshot for offline display, distinguish stale/offline tickets, and define cache invalidation. Current `Ticket` Room entity is not registered and is not suitable as-is.
- Android App Link intent filter and website asset-link configuration: NOT FOUND. Payment return and transfer-code deep-link URLs are NOT FOUND.
- Transfer screens and lifecycle are absent. Add seller share-code flow, buyer lookup/accept, seller confirm/cancel and transfers list. Define code parsing, expiry and error responses with backend contract before implementation.
- FCM: Messaging dependency exists, but token retrieval/refresh handling and backend token-registration endpoint are NOT BUILT. Do not route the in-app notifications list through FCM; use `GET /api/notifications/list` for inbox content.
- Profile sync/signup contract, password recovery path, and customer-role rules are incomplete/not supplied. Define profile fields and auth metadata ownership before retaining profile edit controls.
- Consistent loading/error/empty/retry states, offline behavior, request cancellation, date/time-zone and currency formatting need API-backed tests. Current reusable empty/error/loading composables are available, but coverage is incomplete.
- Backup policy: `allowBackup=true`, and backup/data-extraction rules contain no exclusions. Exclude credentials and evaluate whether personal/ticket data should restore to another device.
- Notification permission flow: app declares no `POST_NOTIFICATIONS` in its source manifest; add runtime permission handling if local/FCM notifications are used on Android 13+.
- Test coverage for auth, refresh, repositories, Room migrations/cache, seat holds, payment verification, ticket eligibility, transfers, navigation and deep links is NOT FOUND.

## 7. Risks And Quality

- **Credential/config files:** root `local.properties` and `app/google-services.json` exist. `google-services.json` is tracked. Neither file was opened, printed or audited for values. `local.properties` is at the repository root; its contents and reference details are NOT FOUND because it was not opened. Google Services plugin use is in `app/build.gradle.kts`.
- **Hard-coded source identifier:** `app/src/main/java/com/example/booknpay/util/GoogleSignInHelper.kt:19` contains a hard-coded Google Web Client ID literal; value intentionally omitted. A client ID is generally a public OAuth identifier, not a client secret; it is still environment-specific and Google sign-in is not in the supplied backend scope. No private signing key value was reported.
- **Hard-coded URLs:** sample external Unsplash image URLs are in `app/src/main/java/com/example/booknpay/ui/ticket/MyTicketsScreen.kt` (lines 36-39 and 165). REST/Supabase base URLs were NOT FOUND in inspected source. No values from secret-bearing files were read.
- **Cleartext:** app manifest has no `usesCleartextTraffic="true"` and no network security config was found in `res/xml`. No API URL exists to verify HTTPS configuration. Android’s merged manifest/runtime policy was not built or inspected.
- **Exported components:** the app-authored manifest explicitly exports `MainActivity` for the launcher, as expected. No other app-authored activity/service/provider is declared there; merged-manifest components from libraries were NOT FOUND because no build was run. No App Link intent filter exists.
- **Debug/release:** debug build type is present and not minified. Release minification is enabled. No explicit `debuggable` override was found. Release signing config is NOT FOUND. Do not ship until signing and merged-manifest outputs are reviewed.
- **Backup:** `android:allowBackup="true"`; `backup_rules.xml` and `data_extraction_rules.xml` contain only sample/commented rules and no exclusions. This matters before persisting Supabase refresh tokens or personal/ticket information.
- **Sensitive logging:** `FirebaseScheduleRepository` prints snapshot objects and errors; `FirebaseRouteRepository` prints route IDs/origin/destination and parse/query errors; other paths use `println`/exception messages. Remove raw snapshots and sensitive/user-specific data from production logs. `MainApplication` plants Timber only for `BuildConfig.DEBUG`, but that does not suppress direct `println` calls.
- **Data ownership/booking correctness:** client currently writes bookings and seat inventory directly to Firestore. Replace with server API; never trust local seat counts or ticket QR generation. Existing cancellation only accepts pending Firestore bookings; keep paid cancellation unavailable because no refund flow exists.
- **Room risks:** destructive migration fallback, no migration objects/schema export, Firebase `Timestamp` model dependency, unregistered `Ticket` entity, and local route table population gap. Do not store Supabase credentials in this database.
- **Listener lifecycle:** `FirebaseScheduleRepository` shares a listener-registration field across callback flows; overlapping subscribers can remove the wrong listener. `CompanyViewModel` and `StationViewModel` list listeners are not removed in `onCleared`.
- **Dead/legacy code clues:** Firebase-only `FirebaseBookingRepository`, `FirebaseCompanyRepository`, `FirebaseRouteRepository`, `FirebaseScheduleRepository`, `UserRepository`, and `NotificationRepository` become replacement/deletion candidates after migration. `FirebaseRepository.kt` is an empty/unused-looking domain file; `Ticket.kt` is not registered as a Room entity. `GoogleSignInModels.kt` and `GoogleSignInHelper.kt` may be removable if Google auth is out of scope. Several declared routes are unregistered; parcel tracking is commented out. Verify references before deletion.
- **Tests/lint:** only template tests exist: `ExampleUnitTest` performs arithmetic; `ExampleInstrumentedTest` checks package name. Feature tests are NOT FOUND. Lint configuration/report/status is NOT FOUND and lint was NOT run.
- **Build validation:** NOT RUN by request. Toolchain compatibility, actual dependency resolution, compilation, R8 output, manifest merge and installability remain unverified. `compileSdk = 36` is the configured value; the source comment describing it as preview is not a validation result.

## 8. Recommended Plan

**Ordered milestones (relative sizing)**

1. **Contract and foundation (M):** agree dev/prod API URLs, GoTrue paths/headers, DTO schemas/error envelope, customer-role behavior, payment return URI, profile fields, transfer URI/code, reservation expiry, and all no-payload POST bodies. Add environment config, Retrofit/OkHttp/Hilt API client and serialization DTO/domain mapping. Do not put secret server keys in the app.
2. **Supabase auth (M):** implement password login, signup, refresh, logout and session restoration; secure token storage; serialized refresh and 401 handling; customer-only access. Rewire splash/login/signup/forgot-password and remove Firebase Auth/Firestore profile writes only after parity tests. Signup profile sync and forgot-password endpoint require contract confirmation.
3. **Search vertical slice (M):** API-backed origin/destination/date search with page/limit/sort; loading/error/empty/retry states; schedule results and details. Add contract/repository tests; replace home/search Firestore repositories.
4. **Seat inventory and hold (M):** fetch `GET /api/bookings/details/{scheduleId}`, render availability from server, reserve through `POST /api/bookings/reserve-seats`, show five-minute expiry and handle conflicts/expired holds. Test multiple selected seats and retry/expiry.
5. **Passenger and booking create (M):** retain/adapt multi-passenger UI; validate passenger count/seats match; submit route/company/schedule, reservations, passenger details and optional promo to `POST /api/bookings/create`. Verify idempotency/error behavior with backend.
6. **PayChangu checkout and return (L):** request hosted checkout with `POST /api/payments/paychangu/charge`, open checkout, implement the agreed App Link return, then verify using `GET /api/payments/paychangu/verify/{bookingId}`. Only verified paid status advances to ticket. Remove mock cash and polling behavior unless a separate cash flow is specified.
7. **Bookings and ticket (M):** implement `GET /api/bookings`, details by ID and ticket endpoint; render only backend-signed QR payload for confirmed+paid bookings. Add ZXing generation and a Room ticket-cache entity/migration for offline display. No paid cancellation control.
8. **Transfers and notifications (L):** implement transfer start/share, lookup/accept, seller confirm/cancel and transfer list; add agreed app/deep links. Wire `GET /api/notifications/list`; later add FCM token registration once backend endpoint is available.
9. **Cleanup, restyle and release hardening (M):** remove Firebase Auth/Firestore and company/station/parcel routes not in passenger scope; retain Firebase only for FCM when complete. Replace Firebase timestamp types, migrations, backup exclusions, release signing, permissions, lint, accessibility and end-to-end coverage. Apply web teal/coral tokens and replace literal colors/sample media.

**Recommendations**

- **Supabase auth client:** prefer plain Retrofit/OkHttp calls to GoTrue REST for this app. Retrofit is already declared and the app also needs custom platform REST endpoints; one client, DTO layer, token interceptor and consistent error handling are simpler than introducing `supabase-kt`. Keep Supabase auth URL/public-key requirements in environment configuration and verify them with the backend contract; never embed a service-role secret. Re-evaluate only if the product later needs Supabase Realtime/storage or a supported SDK feature that materially reduces code.
- **Delete/replace:** after migration and reference checks, replace `AuthRepositoryImp`, `FirebaseBookingRepository`, `FirebaseScheduleRepository`, `FirebaseRouteRepository`, `FirebaseCompanyRepository`, `UserRepository`, Firestore `NotificationRepository`, and their Firebase providers/callers. Remove Firebase Auth, Firestore, Storage, Analytics dependencies and Google sign-in dependencies if out of scope. Keep `firebase-messaging`/Google Services only when FCM integration is implemented. Remove company/station/parcel legacy UI/routes if not part of passenger MVP. Drop fake cash payment and fake QR strings. Adapt useful screens/components rather than deleting passenger booking UI wholesale.
- **QR:** keep ZXing core 3.5.4 for QR encoding; it is already declared and used. Replace its input with the exact signed payload from `GET /api/bookings/{id}/ticket`; never synthesize an authorization-bearing QR from a booking reference. Confirm payload size/encoding and offline-verification expectations with backend.
- **Room:** keep Room only as a deliberately small offline ticket cache (and optionally recent search cache). Cache the signed QR payload, ticket/passenger/route/time fields, verification timestamp and expiry/status needed for offline display; do not make cached availability authoritative. Register a ticket entity, provide explicit migrations and export schemas, and exclude credential material from backups. If offline ticket viewing is not an MVP requirement, remove the existing unused/local cache rather than carrying its Firebase-coupled schema forward.

## Files Read And Undetermined Items

**Workspace files read directly for this audit**

- `build.gradle.kts`
- `settings.gradle.kts`
- `app/build.gradle.kts`
- `gradle/libs.versions.toml`
- `gradle/wrapper/gradle-wrapper.properties`
- `app/proguard-rules.pro`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/xml/backup_rules.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`
- `app/src/test/java/com/example/booknpay/ExampleUnitTest.kt`
- `app/src/androidTest/java/com/example/booknpay/ExampleInstrumentedTest.kt`
- `app/src/main/java/com/example/booknpay/MainActivity.kt`
- `app/src/main/java/com/example/booknpay/MainApplication.kt`
- `app/src/main/java/com/example/booknpay/ui/navigation/Screen.kt`
- `app/src/main/java/com/example/booknpay/di/AppModule.kt`
- `app/src/main/java/com/example/booknpay/di/RepositoryModule.kt`
- `app/src/main/java/com/example/booknpay/di/UseCaseModule.kt`
- `app/src/main/java/com/example/booknpay/di/PreferenceModule.kt`
- `app/src/main/java/com/example/booknpay/data/local/SafePassDatabase.kt`
- `app/src/main/java/com/example/booknpay/data/local/RouteDao.kt`
- `app/src/main/java/com/example/booknpay/data/local/ScheduleDao.kt`
- `app/src/main/java/com/example/booknpay/data/local/BookingDao.kt`
- `app/src/main/java/com/example/booknpay/data/repository/AuthRepositoryImp.kt`
- `app/src/main/java/com/example/booknpay/data/repository/BookingRepositoryImpl.kt`
- `app/src/main/java/com/example/booknpay/data/repository/ScheduleRepositoryImpl.kt`
- `app/src/main/java/com/example/booknpay/data/repository/FirebaseBookingRepository.kt`
- `app/src/main/java/com/example/booknpay/data/repository/FirebaseScheduleRepository.kt`
- `app/src/main/java/com/example/booknpay/data/repository/FirebaseRouteRepository.kt`
- `app/src/main/java/com/example/booknpay/data/repository/FirebaseCompanyRepository.kt`
- `app/src/main/java/com/example/booknpay/data/repository/UserRepository.kt`
- `app/src/main/java/com/example/booknpay/domain/repository/NotificationsRepository.kt`
- `app/src/main/java/com/example/booknpay/data/datastore/PreferenceManager.kt`
- `app/src/main/java/com/example/booknpay/data/repository/ThemeRepository.kt`
- `app/src/main/java/com/example/booknpay/data/model/AuthResult.kt`
- `app/src/main/java/com/example/booknpay/data/model/Booking.kt`
- `app/src/main/java/com/example/booknpay/data/model/Ticket.kt`
- `app/src/main/java/com/example/booknpay/ui/splash/SplashViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/auth/login/LoginViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/auth/register/RegisterViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/auth/forgot_password/ForgotPasswordScreen.kt`
- `app/src/main/java/com/example/booknpay/ui/home/HomeScreenViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/home/components/DiscoveryScreen.kt`
- `app/src/main/java/com/example/booknpay/ui/search/SearchViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/booking/BookingViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/booking/BookingScreen.kt`
- `app/src/main/java/com/example/booknpay/ui/booking/components/PassangerDetailsScreen.kt`
- `app/src/main/java/com/example/booknpay/ui/payment/PaymentScreen.kt`
- `app/src/main/java/com/example/booknpay/ui/ticket/TicketScreen.kt`
- `app/src/main/java/com/example/booknpay/ui/ticket/MyTicketsViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/notifications/NotificationsViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/company/CompanyViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/stations/stationsViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/profile/ProfileViewModel.kt`
- `app/src/main/java/com/example/booknpay/ui/theme/Color.kt`
- `app/src/main/java/com/example/booknpay/ui/theme/Typography.kt`
- `app/src/main/java/com/example/booknpay/ui/theme/Shape.kt`
- `app/src/main/java/com/example/booknpay/ui/theme/Theme.kt`
- `MOBILE_APP_AUDIT.md` (pre-existing draft before replacement)

**Metadata-only checks, not content reads:** `app/google-services.json` exists and is tracked; root `local.properties` exists. Neither was opened. No keystore, `.jks`, `.env` or secret-file contents were opened.

**Could not determine from the inspected workspace/contract**

- Exact dev/prod REST base URLs, Supabase project/auth URL, public client key/header requirements, exact GoTrue paths and response/error DTO schemas.
- Password-recovery route, mobile signup/profile-sync endpoint, profile update contract, FCM registration endpoint and boarding-marker endpoint (the latter three are explicitly not built per request).
- Exact required/optional booking-create fields represented by `...`, reservation response/expiry/release behavior, idempotency rules and payment return URI.
- Transfer deep-link format, transfer code lifetime, confirm/cancel request body schemas where no body is described, and error responses.
- Signed ticket QR payload format, offline verification policy/expiry and exact ticket-cache retention policy.
- Contents of `google-services.json` and `local.properties`, Firebase security rules/project settings, production signing credentials, merged manifest, resolved dependency graph, build/lint status, and runtime behavior. These were intentionally not inspected or executed under the stated constraints.
