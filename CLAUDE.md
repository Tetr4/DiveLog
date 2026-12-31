# DiveLog

Offline-first Android dive log. Dives are entered by hand or imported from dive computers (Bluetooth LE) and UDDF files.

Kotlin, Compose (Material 3), Navigation 3, Room, Koin, MapLibre Compose.

Modules (details in `README.md`):
- `app`: UI. Screens, view models, resources.
- `data`: business logic. Repositories, dive computer and UDDF import, backup.
- `persistence`: Room database and migrations.
- `bluetooth`: generic Bluetooth LE connectivity. No dive-specific code.

## Data safety

- The app only reads from dive computers. Never send write commands to one: it holds the diver's only copy of their log.
- A database schema change needs a migration with a test, and the regenerated schema JSON in `persistence/schemas` committed with it. Users' logs must survive every update.

## Commands

- `./gradlew :app:assembleDebug`: build.
- `./gradlew detekt testDebugUnitTest`: lint and unit tests. Run after every change.

Fix detekt findings by restructuring; a `@Suppress` is only a stopgap.

Both checks can pass while the app is broken (e.g. a database call on the main thread). Try UI and database changes in the running app as well, on an emulator or a test device.

## Screens

Each screen is a trio `Route` / `Screen` / `ViewModel` in its own package under `app/.../ui`, named entity + purpose: `ui/dive/detail`, `ui/dive/edit`, `ui/location/map`, `ui/location/edit`. Sub-packages: `items`, `states`, `topbar`, `map`, …

Before adding or changing a screen, read `ui/dive/edit` (`DiveEditRoute.kt`, `DiveEditScreen.kt`, `DiveEditViewModel.kt`) and mirror it. Consistency between screens matters more than a locally nicer solution.

- **State:** sealed `…State` (`Loading` / `Error` / `Create` / `Update`) plus a sealed `SaveState`, combined into one UI state with `combine(...).stateIn(...)`.
- **Route:** a nullable id means "create", a given id means "edit".
- **Screen:** one `Scaffold`; its body switches over loading, error and content states.
- **Navigation callbacks:** `onShow<ScreenName>`, e.g. `onShowLocationEdit`.
- **Results:** a screen returns data through the Navigation 3 result API, so screens stay independent of each other. Example: `LocationEditRoute.kt` sends, `DiveEditRoute.kt` receives.
- **Composables:** a part with its own job (a button, a hint, a pin) becomes a private composable, or its own file once it is shared within the screen. Every composable gets a preview.

A screen package must not use another screen package's components. If two screens need the same thing, move it to `ui/common` (`topbar`, `dialogs`, `form`, `map`, …) or keep a copy per screen.

## Design and wording

- Material 3, modelled on the Google Calendar and Contacts apps.
- Code says `location`, user-facing text says "dive spot" (German: "Tauchplatz").
- Strings exist in `values` and `values-de`; change both.

## Simplicity

- Ask before introducing a structure the code base does not have yet.
- If a nicety needs extra state or plumbing, propose dropping the nicety first.
- Dive imports are atomic: all or nothing, no partial results or recovery for broken input.

## Tests

- Few, simple tests with `// given`, `// when`, `// then` comments.
- Plain JVM tests by default; Robolectric only where production code needs Android classes.

## Reference docs

Read the relevant one before changing an import:
- `docs/Shearwater.md`: Bluetooth protocol of Shearwater Petrel and Perdix.
- `docs/OSTC.md`: Bluetooth protocol of OSTC (hwOS) computers.
