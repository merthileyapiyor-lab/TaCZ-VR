# Fabric 1.20.1 port

The 1.20.1 Forge version, moved to Fabric with TaCZ: Refabricated. Class layout, config names, ids and behaviour are the same.

- `com.taczvr.forge` holds small stand-ins for the Forge classes the mod uses (events, `SimpleChannel`, registries), under the same names, so the rest of the source stays the same. `FabricEvents`, `FabricClientEvents` and the mixins in `mixin/fabric` send the events.
- The config goes through Forge Config API Port.
- LesRaisins Tactical has no Fabric 1.20.1 version, that code does nothing here and its checks are skipped.

Bringing changes over from 1.20.1: a three-way merge with the 1.20.1 commit the port was made from.

Tests: `gradlew runClient -Pselftest` (the whole in-game self-test), `-Ptestonly=<part>`, `-Prundir=run-nullvr` for Vivecraft's simulated headset. `gradlew runServer` starts a dedicated server.

`gradlew prodClient -Pselftest` runs the same test on the built jar with the mods as players have them, without dev names. Do that before a release.

Self-test differences: Fabric's fake players have no scoreboard team, so the test gives them one; Carry On goes by sneaking when its key isn't set.

Not tested: EnhancedVisuals, shader packs, a real headset.
