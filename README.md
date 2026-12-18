# Ember Drift: Better Smoke (UNOFFICIAL) — Minecraft 1.20.1 Fabric

An unofficial backport of [Better Smoke](https://modrinth.com/mod/better-smoke) by Marlilo for Minecraft 1.20.1 Fabric. It replaces the client-side campfire smoke effect with configurable, wind-driven plumes.

## Features

- Smoke drifts with changing wind; rain and thunderstorms can strengthen it.
- Neighboring lit campfires form a shared, wider plume.
- Hay bales affect the plume, beehives above a fire suppress it, and smoke follows vanilla sky-visibility checks.
- Configure wind strength and direction, gusts, turbulence, rain/thunder multipliers, smoke spread and rise, particle lifetime and size, and soul-campfire tint.
- The Mod Menu config screen is available when Mod Menu is installed.

This is a client-side visual mod. Install it on the client with Fabric Loader and Fabric API for Minecraft 1.20.1. Mod Menu is optional. Settings are stored in `config/bettersmoke.json`.

The original project's MIT license and attribution are included in `LICENSE` and `NOTICE.md`. This unofficial port is not endorsed by the upstream author.

The settings screen groups controls into General, Wind and weather, and Plume details. Configuration loading validates settings and bounds. Unknown or unreadable settings and files changed externally are left untouched.

An isolated Fabric client probe verified mixin application, configuration round trips, bounds and protection of unsupported or externally changed files. Smoke appearance, GUI layout and performance still require a visual in-game check.

AI tools assisted with reverse-engineering the released 1.21.1 binary, adapting the source to Minecraft 1.20.1, and preparing this documentation.
