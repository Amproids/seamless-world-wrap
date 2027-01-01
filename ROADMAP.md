# Seamless World Wrap: roadmap

Released: **0.1.0-alpha** (2026-10-13), Minecraft 1.21.1, Fabric + NeoForge.
Order below is Andrew's priority: a few bugs first, then world generation, then compatibility,
then other Minecraft versions.

## 1. Version 0.2.0 (now)
Every task is a [GitHub issue](https://github.com/Amproids/seamless-world-wrap/milestones) under the 0.2.0 milestone.
[TESTING.md](TESTING.md) says what was really checked on which version and loader.

## 2. World generation
- **Polar ice caps**: frozen biomes and ice at the north/south edges of a cylinder world.
- **Realistic continents**: Earth-like oceans and land masses; climate bands by latitude.
- **Bigger size limits**: beyond 2048 x 2048 chunks (up to the vanilla 30M-block border).
  Example target: 2048 x 1024 chunks is Earth at about 1 block = 1 km (2:1, equirectangular).
- Work with continental/terrain worldgen mods (blending is built on vanilla density functions,
  so most should mostly work; test and patch the ones that don't).

## 3. Compatibility (in this order)
Sodium, Lithium, Iris, C2ME, ScalableLux and Distant Horizons are part of 0.2.0 now (Andrew, 2026-12-28).
1. **Optimization mods**: Sodium (needs its own seam-jump renderer fix; vanilla's is done),
   Lithium, C2ME (parallel chunk generation vs. our generation hooks), FerriteCore, ModernFix. All in 0.2.0.
2. **Immersive Portals** (the "famous portal mod").
3. **Distant Horizons**: far-away LODs should show the wrapped world.
   - Optimization (Andrew's idea, 2026-12-28): the land repeats, so far-away land only has to be made and stored once per
     world and can be drawn again for every repeat. A 64 x 64 world is 4,096 chunks; a 256-chunk view without repeats is
     about 206,000, some 50 times more. Still to find out: whether Distant Horizons lets us share one copy between
     places, or only lets us fill each place from the same data (which saves the generating, not the memory).
4. **Shaders**: Iris / Oculus (in 0.2.0).
5. **After 0.2.0**: play the two 1:1 Nether mods (Nether Portal Coordinate Scale, 1 to 1 Nether), Portal CornerLink,
   Portals: Relinked, GeoGradient, and Xaero's maps.

## 4. Other Minecraft versions
- In 0.2.0: 1.20.1 and 1.21.1, each on Fabric, NeoForge and Forge.
- Next release: 26.3 and 26.4.1, each on Fabric, NeoForge and Forge. Check whether the 26.4.1 jars also start on 26.4.
- More versions after that.

## Ideas parked along the way
- Pole crossing ("over the top" lands you half the world away) with a polar whiteout to hide
  the mirroring (see PLAN.md).
- Show the real (wrapped) position somewhere for players.
- `/worldwrap map` is a dev tool; maybe a nicer in-game map of the whole planet.
- Separate mod: Nether portals that remember their partner, so you always come back to the one you
  left. Not part of world wrapping. Here we keep Minecraft's own search distance (128 blocks in the
  Overworld, 16 in the Nether) at every Nether size.
