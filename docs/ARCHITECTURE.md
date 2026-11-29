# Architecture LeafVibe — v0.2.0

## Applications and responsibility boundaries

- **LeafSoul** (LeafMood + LeafMind): mood check-ins, emotional vocabulary, private thought notes, reflection prompts.
- **LeafPulse** (LeafMotion + LeafAlive): energy check-ins, small actions, movement ideas, gentle routine tracking.
- **LeafDream**: idea capture, creative notes, dream-to-project prompts.
- **LeafExplore** (LeafDiscovery + LeafQuest + LeafAdventure + LeafJourney): discovery ideas, personal challenges, outing/experience notes, journey log.

Each APK is independent. Installing one does not require the other three.

## Shared core

- `LeafJournal`: small private offline journal storage built on Android SharedPreferences for this first MVP.
- `LeafNavigator`: optional explicit launch of another installed Leaf application.
- The app sandboxes are intentionally separate. No app silently reads another app's private notes.
- Cross-app data transfer is not implemented yet; future transfer must be explicit, user-triggered and previewed.

## Privacy and safety decisions

- No network permission is declared in the current app manifests.
- No account, analytics SDK, ads SDK, location or contacts access.
- Journal entries stay in each app's private application storage.
- Android automatic backup is disabled until a user-controlled export/import flow and its privacy implications are implemented.
- Entries are free-form and should not be treated as medical records or a diagnosis.
- Prompts are optional; no streak loss, shame language or pressure to complete tasks.
- Add a clear crisis/support resources page before adding any therapeutic claims.

## Current MVP persistence

The shared helper stores a JSON array in app-private SharedPreferences. This is intentionally a small first step. Before larger datasets, attachments, search, filters or multi-device sync, migrate to Room. Android recommends Room for structured local data and offline-first persistence:
https://developer.android.com/training/data-storage/room

## Interaction map

- Each app offers quick-start prompts that prefill the editor.
- Each app can save a timestamped entry with a 1–5 subjective scale.
- History is displayed newest-first.
- Users can erase the full local history after confirmation.
- Each app offers navigation shortcuts to the other three APKs. If a target is not installed, the user sees a message.

## Technical baseline

- Java / native Android Views, no runtime internet dependency.
- compileSdk 35, targetSdk 35, minSdk 23.
- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17.
- Four separate application IDs.
- Adaptive launcher icon resources in each app module.

## Known limitations to resolve

1. Replace SharedPreferences JSON journal with Room once migrations and larger histories are required.
2. Add user-controlled JSON export/import using Android Storage Access Framework.
3. Add edit/delete per individual entry, not only clear-all.
4. Add accessibility audit: TalkBack order, contrast, scalable type, keyboard navigation.
5. Add UI/instrumentation tests and device tests on Android 13/14/15/16.
6. Validate adaptive icon resources and generate legacy launcher PNGs for API 23–25.
7. Add localization and date/time formatting tests.
8. Add an optional LeafVibe hub / explicit share sheet for moving selected content between apps.
9. Add app-specific onboarding and settings without making account creation mandatory.
10. Add clear wellbeing boundaries and emergency support guidance; do not imply the apps replace professional care.

## Research basis

- WHO, *Doing What Matters in Times of Stress*: grounding, unhooking from difficult thoughts, values-based action and self-kindness. https://www.who.int/publications/i/item/9789240003927
- WHO, 2026, *Psychological self-help interventions*: evidence-based self-help interventions and implementation guidance. https://www.who.int/publications/i/item/9789240120785
- Android Developers, Room local database guidance. https://developer.android.com/training/data-storage/room
- Android Developers, app data storage overview. https://developer.android.com/training/data-storage
- CNIL, mobile application security by design. https://www.cnil.fr/fr/securite-applications-mobiles-conception-et-developpement
- CNIL, mobile app permissions and privacy recommendations. https://www.cnil.fr/fr/permissions-applications-mobiles-recommandations-de-la-cnil-pour-respecter-la-vie-privee

These sources inform design principles; they do not mean this software is clinically validated.
