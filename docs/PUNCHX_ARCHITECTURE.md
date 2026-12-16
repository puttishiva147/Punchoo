# PUNCHX — Stage 1 Architecture Contract

## Product boundary
PUNCHX is the eventual unified Android product. Stage 1 keeps AssistX and Punchoo independently buildable. No package migration, module deletion, or cross-repository merge occurs in this stage.

## Interaction Intelligence Engine (PIIE)
PIIE is an event-driven software architecture, not a trained AI model.

### Contracts
1. Notification Intelligence: normalize notification metadata and apply user rules.
2. Floating Interaction: own assistant overlay state and explicit user gestures.
3. Character Intelligence: map normalized app events to character reactions.
4. Contextual Actions: expose only supported, user-approved Android actions.
5. Haptic Intelligence: centralize semantic haptic patterns and user settings.
6. Visual Experience: resolve theme tokens, motion and component states.
7. Personalisation: persist independent assistant and character preferences.
8. Android Integration: isolate permission, lifecycle, service and OS-version logic.

## Event envelope
- eventId: stable identifier for deduplication within a session
- occurredAtEpochMs: event timestamp
- source: notification / assistant / quick_action / lifecycle
- type: normalized event type
- appPackage: nullable package identity
- sensitivity: metadata_only by default
- payload: typed, minimal metadata; never raw notification body by default

## Privacy and platform rules
- Notification listener and overlay permissions remain separate and user-controlled.
- Never read screen content through Accessibility for this product architecture.
- Avoid notification body persistence and analytics transmission.
- Do not promise Android can move or replace system-owned notification banners.
- Use foreground services only for user-visible, policy-compliant ongoing work.
- Gate optional capabilities by SDK version and actual hardware support.

## Theme system
Assistant and character themes remain independently configurable. Optional sync is a preference, not an implicit coupling. Presets must eventually define surface, border, icon, motion, state, opacity and elevation tokens—not merely a background colour.

## Stage 1 exit package
- Verified source inventory for each original app.
- Independently buildable source projects.
- Integration contract, dependency inventory, build instructions and test report.
- Stage 2 merges only after both Stage 1 projects are reviewed.
