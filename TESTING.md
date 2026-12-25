# Testing grid

Rows are features, bug fixes and supported mods. Columns are the versions we support.
An empty square is a hole we know about.

**Now working on:** Nether size setting (asked for by Helimyne on CurseForge)

## Marks

| Mark | Meaning |
|---|---|
| ✅ 0.1.0 | Works, checked in that mod version ("auto" = by an automated test) |
| ⚠️ | Works with a known problem (see the note) |
| ❌ | Broken or missing |
| 🟡 | Partly checked: the note says what's missing. No note means we saw it work but didn't write down which loader |
| ⬜ | Not tested |
| – | Doesn't apply |

- Only mark ✅ after a real check: Andrew saw it in game, or an automated test passed. Code that
  compiles, or that Claude says should work, stays ⬜.
- A ✅ from an older mod version has to be rechecked before the next release.
- "0.1.0" below means development builds just before the release, not the release jars themselves.

## The loop

1. **Pick.** Andrew picks, or by default: ❌ first, then ⬜ and 🟡, then the next item in ROADMAP.md.
2. **Add the row first**, with what "working" means, before writing code.
3. **Build it.** Shared code goes in `common/`, so one fix covers every loader where possible.
4. **Fill in the row** for every version, plus the mods it could affect.
5. **Automate it** if a computer can check it. Things you have to look at stay manual.
6. **Release** only when every square is checked for that version. Anything left over goes in the
   changelog as a known issue.

A new version (such as 1.20.1 Forge) gets a column when work on it starts, with every square ⬜.

## Features, in build order

Each stage needs the ones above it. To support a new version, go top to bottom:

1. Get a stage working and fill in its squares before starting the next one.
2. Run the automated tests after every stage, so a later stage can't quietly break an earlier one.
3. After the last stage, go through the bugs and mods below.
4. Then check every square again from the top, using the release jar. That's the pass that counts.

A new feature goes in the stage it depends on, not at the bottom.

### 1. Starts, and keeps its settings

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| World Wrap tab | Settings apply to the new world | ⬜ | ✅ 0.1.0 |
| Dedicated server config | New world uses the file's settings | ⬜ | ⬜ |
| World from an older mod version | Loads with the same settings (0.1.0 worlds keep a 1/8 Nether: automated check passes; a real 0.1.0 world not tried) | 🟡 0.2.0 dev: old 1 x 1 development world "Tiny" played fine, a world from the 0.1.0 release not tried | ⬜ |
| World from before the mod | Loads and doesn't wrap | ⬜ | ⬜ |
| Wrapping turned off | Plays like vanilla | ⬜ | ⬜ |

### 2. The world loops

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| Blocks, chests, redstone across an edge | Same as anywhere else | 🟡 | 🟡 |
| Wrap one direction only | The other direction goes on normally | ⬜ | ⬜ |

### 3. Terrain

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| Terrain blending | No cliff or line at an edge | 🟡 | 🟡 |
| Start in a Forest | Spawn on dry, forested land | 🟡 | 🟡 |
| Village across an edge | Whole village, not cut in half | ⬜ | ⬜ |

### 4. Crossing and what you see

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| Cross an edge | No loading, flicker or jump | ✅ 0.1.0 | ✅ 0.1.0 |
| Copies of players and mobs | Drawn past every edge in view | 🟡 | 🟡 |

### 5. Things that move

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| Arrows across an edge | Hit things on the other side | 🟡 | 🟡 |
| Minecarts across an edge | Keeps speed and rider | 🟡 | 🟡 |
| Boats across an edge | Keeps speed and rider | ⬜ | ⬜ |

### 6. Nether and End

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| Nether portals | Come out at the matching spot, both ways | ✅ 0.2.0 dev, played on Auto (1/8) | ⬜ |
| Nether size: sizes are right | Auto follows the portal scale, Custom from the config file, saved per world | ✅ 0.2.0 dev, auto | ✅ 0.2.0 dev, auto |
| Nether size: portals | Follow the two sizes (same size = 1:1), and come back to the same portal | ✅ 0.2.0 dev, auto + played at 64 x 64 | ✅ 0.2.0 dev, auto |
| Nether size: World Wrap tab | Auto and Custom work, fits small and big windows | ✅ 0.2.0 dev | ⬜ |
| Nether size: in game | Custom size wraps seamlessly, terrain blends | ✅ 0.2.0 dev, played at 16 x 16 and on Auto (8 x 8) | ⬜ |
| End settings | Same, custom and off all work | ⬜ | ⬜ |

### 7. Small worlds

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| End portal room (small worlds) | Room generates, portal opens | ✅ 0.1.0 | ✅ 0.1.0 |
| Blaze spawner room (small worlds) | Room generates, blazes spawn | 🟡 | 🟡 |
| Dragon fight in a small End | Can be won | 🟡 | 🟡 |

### 8. Multiplayer

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| Multiplayer, 2+ players | See and reach each other across an edge | ⬜ | ⬜ |
| Player without the mod joins | Can join and cross an edge | ⬜ | ⬜ |

### 9. Release

| Feature | Working means | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| Release jar in a clean install | Starts and makes a wrapped world | ⬜ | ⬜ |

## Bugs

A fixed bug keeps its row, so we notice if it comes back.

| Bug | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|
| Mobs don't see, chase or pathfind across an edge | ❌ | ❌ |
| Light doesn't carry across an edge | ❌ | ❌ |
| No border on a direction that doesn't wrap | ❌ | ❌ |
| Melee hits and collisions right at an edge can miss | ❌ | ❌ |
| Server falls behind 2-4 s at times (2026-12-23: 5 times in 20 minutes on Fabric, once in a world that wasn't wrapping, so it may not be ours) | ❌ | ⬜ |
| Brief freeze, seen once on 2026-10-13 | ⬜ | – |
| A portal just across an edge may not be found, so a second one is built (from reading the code) | ⬜ | ⬜ |
| Fixed: one-chunk world hangs while generating | 🟡 | 🟡 |
| Fixed: crash when crossing during a chunk rebuild | 🟡 | 🟡 |

## Mods

Each supported mod gets the core checks: the game starts, a wrapped world is created, crossing an
edge, a Nether trip and back, save and reload. Then whatever that mod is likely to break. Write the
mod's version in the square. A bug that needs a certain mod also gets its own row under Bugs.

One table per loader, because a mod can exist for one and not another (or be a different port). Only list
mods that have a build for that loader. Columns are Minecraft versions; use – where the mod has no build.
Forge gets its own table when 1.20.1 starts.

The automated checks for the two 1:1 Nether mods cover worlds that wrap in all directions and
north-south only.

### Fabric

| Mod | Also check | 1.21.1 |
|---|---|---|
| Sodium | Chunks shouldn't rebuild after crossing | ⬜ rebuild expected |
| Lithium | Mobs and collisions at an edge | ⬜ |
| C2ME | Terrain and structures at an edge | ⬜ |
| FerriteCore | Core checks only | ⬜ |
| ModernFix | Core checks only | ⬜ |
| Nether Portal Coordinate Scale 1.0.2 | Auto picks full size, portals line up | 🟡 auto passes, not played |
| 1 to 1 Nether 0.1 | Auto picks full size, portals line up | 🟡 auto passes, not played |
| Portal CornerLink | Linked portals find each other, also past an edge | ⬜ |
| Portals: Relinked | Linked portals find each other, also past an edge | ⬜ |
| GeoGradient (Helimyne uses it) | Climate with north-south wrapping | ⬜ |
| Immersive Portals | Portals near an edge | ⬜ |
| Distant Horizons | Far terrain shows the wrapped world | ⬜ |
| Iris (shaders) | Crossing with shaders on | ⬜ |
| Xaero's maps (in our dev setup) | Map after crossing | ⬜ |

### NeoForge

| Mod | Also check | 1.21.1 |
|---|---|---|
| Sodium | Chunks shouldn't rebuild after crossing | ⬜ rebuild expected |
| Lithium | Mobs and collisions at an edge | ⬜ |
| C2ME | Terrain and structures at an edge | ⬜ |
| FerriteCore | Core checks only | ⬜ |
| ModernFix | Core checks only | ⬜ |
| Nether Portal Coordinate Scale 1.0.2 | Auto picks full size, portals line up | 🟡 auto passes, not played |
| 1 to 1 Nether 0.1 | Auto picks full size, portals line up | 🟡 auto passes, not played |
| Portal CornerLink | Linked portals find each other, also past an edge | ⬜ |
| Portals: Relinked | Linked portals find each other, also past an edge | ⬜ |
| GeoGradient (Helimyne uses it) | Climate with north-south wrapping | ⬜ |
| Immersive Portals for (Neo)Forge | Portals near an edge | ⬜ |
| Distant Horizons | Far terrain shows the wrapped world | ⬜ |
| Iris (shaders) | Crossing with shaders on | ⬜ |
| Xaero's maps (in our dev setup) | Map after crossing | ⬜ |

## Automated tests

Run them all, on every loader (about a minute):

    ./gradlew :fabric:runGametest :neoforge:runGameTestServer --parallel --continue

They run inside a real Minecraft server using its built-in GameTest system. The checks are one shared
list in `common/src/gametest`, so a new one runs on every loader. They aren't in the release jars.

Next candidates: position wrapping, block changes across an edge, an edge that doesn't wrap.
