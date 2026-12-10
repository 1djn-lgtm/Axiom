# Axiom Game Engine

Axiom's Windows desktop learning client uses **Godot Engine 4.4.1** (GDScript, Compatibility renderer).

## Desktop experience
- Wide 1600 × 980 dashboard with a left navigation rail, search, profile avatar and progress panel.
- Dark indigo / violet interface with glass-like cards and clear lesson actions.
- Shared anime-inspired human characters Alex and Rina, also used in the Android profile.
- Mathematics and physics lesson entry points with local progress and adaptive review.
- Review controls for mistakes saved by the GDScript learning engine.

## Why Godot
- 2D-first scene system, animation/tween tools and cross-platform exports.
- Windows desktop export from the standalone game project.
- Open-source engine; no per-install royalties.
- Lightweight Compatibility renderer.

## Integration status
The Android app remains a native Kotlin / Jetpack Compose client and uses its own compact mobile layout. The Godot project is a separate Windows desktop client; it is not embedded into the Android APK. The two clients share character artwork and learning principles, while account backend and cross-device progress merging remain future integration work.
