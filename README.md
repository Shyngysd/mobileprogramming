
Queue
Android group project for the Mobile Programming course.

Project description
Queue is a mobile app for any place that has a line: clinics, dentists, banks, public service centers, cafés, barbershops and post offices. The app loads real places near Almaty from OpenStreetMap, shows how many people are waiting and how long the wait is, and lets the user take an electronic ticket before going there. While the user waits, the queue moves forward in the background and the app sends a notification when it is their turn.

Main features
Places from the internet: real places are loaded from the OpenStreetMap Overpass REST API with Retrofit. Place photos are loaded with Coil.
Loading, error and empty states: the Home screen shows a loader, an error message with a Retry button when there is no internet, and an empty state.
Search and filters: search places by name or address, filter by category (Health, Banks, Public services, Food & cafés, Beauty, Post) or show only open places.
Explore and sorting: sort places by queue size or by wait time. The chosen sort mode is saved.
Place details: address, category, Open/Closed badge, people in queue and estimated wait time.
Join queue: take a ticket for a place. Tickets are saved in a Room database and stay after the app is restarted.
Ticket management (CRUD): see waiting tickets and history, mark a ticket as served, cancel or delete it.
Live queue in the background: WorkManager moves the queue forward every 20 seconds and sends an "It's your turn!" notification.
Export and import: save all tickets to a CSV file and load them back from a file.
Profile and settings: name, phone, email and dark theme are saved with DataStore. Settings can be reset.
Custom design: teal and orange Material 3 theme with light and dark modes.
Technologies
Area	What we used
Language	Kotlin
UI	Jetpack Compose, Material 3
Navigation	Navigation Compose
Architecture	MVVM, ViewModel, StateFlow, Unidirectional Data Flow
Async	Kotlin Coroutines and Flow
Local database	Room (with KSP)
Settings	Preferences DataStore
Network	Retrofit, OkHttp, kotlinx.serialization
API	OpenStreetMap Overpass API (maps.mail.ru mirror)
Images	Coil
Background work	WorkManager (CoroutineWorker) and notifications
Files	Storage Access Framework (CSV export and import)
Tests	JUnit, kotlinx-coroutines-test
Min SDK 28 (Android 9), target SDK 36.

Architecture
The app follows MVVM:

Compose screen  →  ViewModel (StateFlow)  →  Repository  →  Room / Retrofit / DataStore / files
UI layer: Compose screens in ui/ show the state and send user events to the ViewModel.
ViewModel layer: each screen has a ViewModel that keeps the UI state in a StateFlow.
Data layer: repositories in data/repository/ hide where the data comes from: Room (data/local/), the REST API (data/remote/), DataStore and CSV files (data/file/).
Background work: work/ contains the WorkManager worker, the scheduler and the notification code.
AppContainer creates the database and the repositories once and gives them to the ViewModels.
How a ticket flows through the app: Ticket (Entity) → TicketDao → QueueDatabase → OfflineTicketRepository → ViewModel (StateFlow) → Compose screen. Room returns a Flow, so the screen updates by itself after every insert, update or delete, including changes made by the background worker.

Project structure
app/src/main/java/com/example/mobileprogramming/
├── AppContainer.kt          # creates repositories once
├── MainActivity.kt
├── navigation/              # Navigation Compose graph
├── data/
│   ├── model/               # Ticket, QueueService, ServiceCategory, UserProfile
│   ├── local/               # Room (TicketDao, QueueDatabase), DataStore
│   ├── remote/              # Retrofit API service, Overpass DTOs
│   ├── repository/          # ticket, service and preferences repositories
│   └── file/                # CSV export and import
├── work/                    # WorkManager worker, scheduler, notifications
└── ui/
├── home/  explore/  details/  ticket/  tickets/  profile/
├── components/          # shared cards and UI parts
└── theme/               # colors, typography, light and dark theme
Team members and contributions
Member	What they did
Torekhan	Saved tickets in a local database, made the new design, and added background queue updates with "It's your turn!" notifications.
Marzhan Mamatova	Loaded real places and photos from the internet, and added export and import of tickets as a file.
Shyngyskhan Datkabek	Made the Home screen with search and filters, saved user settings (dark theme, sorting, profile), and put the final app together.
How to run
Clone the repository and open it in Android Studio.
Wait for Gradle sync to finish.
Start an emulator or connect a phone with Android 9 or newer, with internet access.
Press Run.
Allow notifications when the app asks, so you can see the "It's your turn!" message.
Run the unit tests:

./gradlew test
Demo scenario
Home: places load from the internet with photos. Turn off Wi-Fi to show the error state, then turn it on and press Retry.
Explore: search, filter by category, change sorting.
Details → Join queue: a ticket is created (Room, Create).
My tickets: the ticket is listed (Read). Wait and watch "people ahead" go down. Minimize the app and get the notification (WorkManager).
Served / Cancel / Delete: the ticket moves to history or is removed (Update, Delete).
Export / Import: export to tickets.csv, delete a ticket, import the file, and the ticket comes back.
Profile: change the phone and turn on dark theme. Close the app fully and open it again: tickets, theme, sorting and profile are still there. Press Reset settings.