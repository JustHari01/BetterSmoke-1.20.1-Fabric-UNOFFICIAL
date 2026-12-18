# Isolated configuration probe

Build the mod first with `./gradlew remapJar`, then run `../gradlew -p . runClient -x downloadAssets` from this directory. The probe exits before opening a game window. It checks configuration round trips, bounds, unknown settings, external edits and loading of mixin targets. It writes only to the isolated client's config directory. The expected marker is `BETTERSMOKE_PROBE_PASS`.
