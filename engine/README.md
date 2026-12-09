# Axiom Game Engine

Axiom's 2D gamification layer is being built with **Godot Engine 4.4.1** (GDScript, Compatibility renderer).

Why Godot:
- 2D-first scene system, animation/tween tools and cross-platform exports.
- Android and desktop export targets from one game project.
- Open-source engine; no per-install royalties.
- Lightweight Compatibility renderer for broad Android device coverage.

## Current vertical slice
- Responsive learning-adventure landing scene.
- Original animated fox guide (Finn), drawn from original vector geometry in GDScript.
- Mathematics and physics quest entry points.
- Engine CI parse/import and headless smoke test.

## Integration status
The existing Android app remains the shipping shell while this engine slice is validated. The Godot project is a separate, first-party game client foundation; it is not yet embedded into the existing Kotlin APK. Android and Windows export presets, shared account backend, and the full lesson runtime are subsequent integration tasks.
