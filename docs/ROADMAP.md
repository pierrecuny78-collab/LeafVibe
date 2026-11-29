# Roadmap LeafVibe

## 0.2.0 — Interactive offline foundation
- [x] Four independent Android application modules.
- [x] Distinct adaptive launcher icon per APK.
- [x] Local journal capture and timestamped history.
- [x] App-specific quick prompts and subjective scale.
- [x] Confirmed clear-history action.
- [x] Optional navigation shortcuts among installed Leaf apps.
- [x] No network permission / no account requirement.
- [x] Document architecture, privacy boundaries and known limitations.

## 0.3.0 — Reliable personal data
- [ ] Room database migration with schema versioning.
- [ ] Edit/delete individual entries.
- [ ] User-triggered JSON export/import through Storage Access Framework.
- [ ] Backup validation, duplicate handling and import preview.
- [ ] Tests for empty, long, Unicode and malformed content.

## 0.4.0 — Better daily experience
- [ ] Dashboard cards and configurable quick actions.
- [ ] Search, filters, favorites and categories.
- [ ] Accessible UI, larger text, TalkBack and contrast checks.
- [ ] French/English localization.
- [ ] Optional reminders only after explicit opt-in.

## 0.5.0 — LeafVibe interaction
- [ ] Explicit sharing of selected entries between apps.
- [ ] Shared user-approved activity suggestions.
- [ ] Cross-app journey timeline without hidden data access.
- [ ] Optional LeafVibe companion hub.

## Quality gates for every release
- [ ] GitHub Actions build succeeds for all four APKs.
- [ ] Verify all four APK artifacts exist and are non-empty.
- [ ] Install and launch tests on emulator/device.
- [ ] Check app IDs, version names, launcher labels and icons.
- [ ] Check offline behavior and absence of unexpected permissions.
- [ ] Keep source, release notes and artifacts together.
