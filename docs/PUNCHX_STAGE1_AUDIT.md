# PUNCHX Stage 1 — Punchoo / PullNotify Source Audit

## Repository and baseline
- Repository: https://github.com/puttishiva147/Punchoo
- Baseline branch: main (preserved)
- Development branch: punchx/stage1-punchoo
- Application ID / namespace: com.pullnotify.app
- Source version: 1.0.0 / versionCode 1
- minSdk 26; compileSdk 35; targetSdk 35
- Kotlin, Android Views, DataStore Preferences; Java 17 bytecode target.

## Verified source inventory
- MainActivity: permission status, overlay permission flow, preview cue,
  character catalogue, app selection, settings toggles and recent activity.
- PullNotificationListener: NotificationListenerService.
- NotificationFilter: ongoing/group-summary filtering and duplicate-key suppression.
- CueOverlay: WindowManager application overlay, queued cues, contentIntent handling.
- CharacterSystem: 60 registered identities, vector/procedural Canvas renderer,
  PullState animation state machine and CharacterAnimator interface.
- SettingsRepository: DataStore durable preferences and SharedPreferences compatibility mirror.

## Verified notification behaviour
- Ignores notifications from its own package.
- Pauses processing when paused setting is true.
- Handles only selected app package names.
- Filters ongoing notifications, group summaries and rapid duplicate updates.
- Stores a bounded recent-event list of app label and time only.
- Optional cue overlay, optional short vibration, optional notification beep.
- Tapping cue can send the source notification content PendingIntent.
- Listener requests rebind after disconnection.

## Permissions / platform integration found
- SYSTEM_ALERT_WINDOW, VIBRATE, QUERY_ALL_PACKAGES.
- Notification listener protected by BIND_NOTIFICATION_LISTENER_SERVICE.
- No notification text is persisted by the current listener history implementation.
- Overlay access and notification-listener access are user-granted special settings.

## Known risks / unverified items
- README documents that the app shows a separate cue; it does not control Android's system banner.
- QUERY_ALL_PACKAGES requires Play policy justification; consider replacing with launcher
  intent queries and an explicit allowlist where possible.
- Current character catalogue has 60 identities, but entries share a common procedural
  renderer and not every ID necessarily has a bespoke silhouette or unique rig.
- Notification categories, importance, missed calls and message-specific event semantics
  are not yet routed into distinct character reactions.
- No automated test source tree was found in the inspected repository.
- Current workflow builds a debug APK; last inspected successful run was 2026-12-04.
- Physical notification timing, overlay behaviour, sound and haptics remain device-unverified.

## Preservation rules
- Keep the notification listener and original character renderer intact while evolving.
- Do not store notification bodies or transmit notification content.
- Do not claim full notification control; Android owns system notification UI.
- Preserve the existing package ID until migration is explicitly planned.
