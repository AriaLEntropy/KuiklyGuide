# KuiklyGuide

**English** | [中文](README.md)

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Release](https://img.shields.io/badge/release-v0.1.0-orange.svg)](CHANGELOG.md)
[![Kuikly](https://img.shields.io/badge/Kuikly-2.24.0--2.1.21-4C8BF5.svg)](https://github.com/Tencent-TDS/KuiklyUI)

Cross-platform onboarding guide component for [Kuikly](https://github.com/Tencent-TDS/KuiklyUI): Spotlight, paged walkthrough, resume and accessibility.

Use it for onboarding and guided tours: highlight a real control with a cut-out overlay, or show a full-screen walkthrough. Session state, persistence and analytics are host-owned.

## Scope

In scope:

- Unified guide session: steps, active step, generation, completed/skipped/failed.
- Spotlight: anchor measurement, canvas cut-out, four-rectangle hit regions, bubble placement.
- Paged: linear paging, page events, follow-finger drag, transition lock, announcements.
- Progress recorder/storage interface, analytics event interface.

Out of scope:

- Guide copy, images and business assets (the host supplies them; `GuideVisual` is host-drawn).
- Auto-scrolling to off-screen targets.
- Remote config or A/B experiments.
- An analytics backend; this library only emits events.

## Platform status

| Capability | Android | iOS | HarmonyOS |
|---|---|---|---|
| Spotlight highlight / hit regions | Verified | Not verified | Not verified |
| Paged walkthrough / drag / announce | Verified | Not verified | Not verified |
| Session, progress, analytics (common) | Verified | Not verified | Not verified |

Only Android has acceptance evidence today. iOS and HarmonyOS targets compile but have no device smoke test.

## Requirements

| Item | Requirement |
|---|---|
| Kuikly | `2.24.0-2.1.21` (match the host) |
| Kotlin | `2.1.21` |
| Android | `minSdk 21`, `compileSdk >= 34` |

## Usage

```kotlin
GuideSessionStore.start(
    sessionId = "app.onboarding.v1",
    steps = listOf(
        GuideStep("home.fab", "home.fab", "home"),
        GuideStep("chat.approve", "chat.approve", "chat"),
    ),
)

val host = GuideHost(
    pagerId = pagerId,
    pageScope = "home",
    page = { GuideFrame(0f, 0f, width, height) },
    onSkip = { GuideSessionStore.dispatch(GuideEvent.Skip) },
)

// Register anchors on the real views, then render:
GuideOverlay(
    content = GuideContent("Create a task here", "Pick an agent and describe it.", "Next", "Skip", step = 1),
    page = pageFrame,
    hole = host.hole,
    onPrimary = { GuideSessionStore.dispatch(GuideEvent.Next) },
    onSkip = { GuideSessionStore.dispatch(GuideEvent.Skip) },
)
```

See the Chinese README for the full integration guide, paged mode, progress storage, analytics and accessibility notes.

## Limitations

- No auto-scroll for targets that are not mounted.
- Circle holes use their bounding rectangle as the hit region.
- iOS / HarmonyOS / Web are not verified yet.
- Paged visuals, copy and assets are supplied by the host.

## License

[MIT](LICENSE)
