# NeoForge 1.21.1 port

The 1.20.1 Forge version, moved to NeoForge 1.21.1. Class layout, config names, ids and behaviour are the same.

- Packets: the old `SimpleChannel` shape is kept by small classes in `network`, on top of NeoForge payloads.
- Item data sits in components instead of NBT (`StackTag`).
- TaCZ 1.2.0 for NeoForge draws muzzle flashes differently: `MuzzleFx` and the two `*MuzzleMixin`s.
- Recipes and tags are in the 1.21 folders (`recipe`, `tags/item`).

Bringing changes over from 1.20.1: a three-way merge with the 1.20.1 commit the port was made from.

Tests: `gradlew runClient -Pselftest` (the whole in-game self-test), `-Ptestonly=<part>`, `-Prundir=run-nullvr` for Vivecraft's simulated headset. `gradlew runServer` starts a dedicated server.

Not tested: EnhancedVisuals, shader packs, a real headset.
