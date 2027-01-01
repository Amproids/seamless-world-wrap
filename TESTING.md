# Testing grid

Rows are features, bug fixes and supported mods. Columns are the versions we support.
An empty square is a hole we know about.

**Release 0.2.0 is locked** (Andrew, 2026-12-28): the features and bug fixes below, on Minecraft 1.20.1 and 1.21.1,
each on Fabric, NeoForge and Forge: 6 builds. The mods under "Mods that must work" are part of it too; the other mods come
later, and so do 26.3 and 26.4.1 (next release). This file is wide, so browse it as
a page instead: `python3 tools/matrix.py` makes `build/matrix.html`, with a tab per loader.

**Now working on:** Mobs across an edge (test_4 and test_5 are next to play). Nether size still needs its NeoForge squares played.
The full to-do list is the 0.2.0 milestone in the
[GitHub issues](https://github.com/Amproids/seamless-world-wrap/milestones).

## Marks

| Mark | Meaning |
|---|---|
| ✅ 0.1.0 | Works, checked in that mod version ("auto" = by an automated test) |
| ⚠️ | Works with a known problem (see the note) |
| ❌ | Broken or missing |
| 🟡 | Partly checked: the note says what's missing. No note means we saw it work but didn't write down which loader |
| ⬜ | Not tested |
| – | N/A: doesn't apply, or that mod has no build there |

- Only mark ✅ after a real check: Andrew saw it in game, or an automated test passed. Code that
  compiles, or that Claude says should work, stays ⬜.
- A ✅ from an older mod version has to be rechecked before the next release.
- "0.1.0" below means development builds just before the release, not the release jars themselves.

## The workflow

Players rarely report a problem, they just leave. So the rule is: **a square turns green only when a test or Andrew
proves it, never because the code looks right.** A green square says "Auto" (a test passed) or "Played" (Andrew saw it).
`tools/proof.json` says which tests prove which row, and `tools/matrix.py` turns a square back to "Partly" if one of them
didn't pass on that build.

### What matters most

1. Damage to a world or lost items. Always stops a release.
2. A crash, or a game that won't start. Always stops a release.
3. A feature that doesn't work. Stops a release if it's a row below.
4. Something that looks wrong. Fix it, or list it as a known issue if Andrew agrees.

### Every change

1. **Add the row first**, with what "working" means.
2. **Write the test, and see it fail** without the fix. A test that never failed proves nothing.
3. **Fix it** in `common/` where possible, so every build gets it.
4. **`python3 tools/test.py`**: all builds, about a minute and a half. Anything red gets fixed before anything new starts.
5. **Update the row and `tools/proof.json`**, then make the page again.

A test is never loosened to make it pass. If the test itself was wrong, say why in the commit.
A bug that a player or Andrew finds always gets a test, and keeps it for good.

### Before calling something finished

- `python3 tools/test.py --all`: also wrapping off, one direction and 1 x 1 chunk, and builds the jars.
- `python3 tools/test.py --times 5` after touching mobs, chunks or timing. A test that fails one time in five is a bug
  until shown otherwise.
- Look at it from the player's side: what would they try next? Add what's missing as ⬜ rows.

### Andrew's part

Only what needs eyes or feel, in lists of five or fewer, each with the exact command and what should happen. On each build:
the World Wrap tab, crossing an edge, the Nether and back, and the must-work mods.

### Before a release

1. Every square green on every build, from one run on the final code. Older results don't count.
2. The real jars, not the development setup: start each one clean, then with each must-work mod, then with all of them.
3. A long run: hours of crossing edges with saves in between, then check that nothing was lost, doubled or logged as an error.
4. Open copies of worlds made with older versions of the mod.
5. A separate review of all changed code, looking only for bugs.
6. Upload it marked as a **beta** first. After about a week without a serious report, mark the same jars as the release.
7. Anything left goes in the changelog as a known issue.

A new version gets a column when work on it starts, with every square ⬜. A column is one Minecraft version on one loader.
Porting order: finish 1.21.1 first, then port. A port starts with the tests, because they show what's still broken.

## Features, in build order

Each stage needs the ones above it. To support a new version, go top to bottom:

1. Get a stage working and fill in its squares before starting the next one.
2. Run the automated tests after every stage, so a later stage can't quietly break an earlier one.
3. After the last stage, go through the bugs and mods below.
4. Then check every square again from the top, using the release jar. That's the pass that counts.

A new feature goes in the stage it depends on, not at the bottom.

### 1. Starts, and keeps its settings

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| World Wrap tab | Settings apply to the new world | ⬜ | ⬜ | ⬜ | ✅ 0.1.0 | ⬜ | ⬜ |
| Type the exact world size | Named sizes, or any whole number of chunks typed in; a bad number shows the limit; portals line up at sizes that don't divide by 8 | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Dedicated server config | New world uses the file's settings | ⬜ | 🟡 0.2.0 dev: passes auto on the test server, a real dedicated server not tried | ⬜ | 🟡 0.2.0 dev: passes auto on the test server, a real dedicated server not tried | ⬜ | ⬜ |
| World from an older mod version | Loads with the same settings (0.1.0 worlds keep a 1/8 Nether: automated check passes; a real 0.1.0 world not tried) | – | 🟡 0.2.0 dev: old 1 x 1 development world "Tiny" played fine, a world from the 0.1.0 release not tried | – | ⬜ | – | – |
| One-direction world from 0.1.0 | Stays endless in the other direction, no border (Andrew, 2026-12-31: the border is only for new worlds) | – | ⬜ | – | ⬜ | – | – |
| Old world switched to the new border | Only when the owner asks; nothing is deleted, and it can be switched back | – | ⬜ | – | ⬜ | – | – |
| World moved from 1.20.1 to 1.21.1 | Keeps its wrap settings, loses nothing | – | ⬜ | – | ⬜ | – | ⬜ |
| World from before the mod | Loads and doesn't wrap | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Wrapping turned off | Plays like vanilla | ⬜ | 🟡 0.2.0 dev: nothing wraps (auto), not played | ⬜ | 🟡 0.2.0 dev: nothing wraps (auto), not played | ⬜ | ⬜ |
| Save and open again near an edge | Builds, chests, mobs and pets are all still there, once each | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Damaged settings file | A lost or damaged file is repaired from the second copy; with both damaged the world refuses to open and says why, never opens with wrapping off | ⬜ | ✅ 0.2.0 dev, auto + real servers and the real game started by Claude | ⬜ | ✅ 0.2.0 dev, auto + real servers and the real game started by Claude | ⬜ | ⬜ |
| A long run | Hours of crossing and saving: nothing lost, doubled or logged as an error | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Speed | With the mod on, server tick time and frame rate are close to the same world without it | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |

### 2. The world loops

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Blocks, chests, redstone across an edge | Same as anywhere else | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |
| Water, lava, pistons and hoppers across an edge | Same as anywhere else | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Wrap one direction only | The other direction ends at Minecraft's world border; you can see it and can't walk through it | ⬜ | 🟡 0.2.0 dev: passes auto (stops mobs, portals, gateways and spawn stay inside), not played or seen | ⬜ | 🟡 0.2.0 dev: passes auto (stops mobs, portals, gateways and spawn stay inside), not played or seen | ⬜ | ⬜ |
| Border or endless | A switch for the direction that doesn't wrap, border by default; /worldborder works with both | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |

### 3. Terrain

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Terrain blending | No cliff or line at an edge | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |
| Start in a Forest | Spawn on dry, forested land | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |
| Village across an edge | Whole village, not cut in half | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |

### 4. Crossing and what you see

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Cross an edge | No loading, flicker or jump | ⬜ | ✅ 0.1.0 | ⬜ | ✅ 0.1.0 | ⬜ | ⬜ |
| Copies of players and mobs | Drawn past every edge in view | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |

### 5. Things that move

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Arrows across an edge | Hit things on the other side | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |
| Minecarts across an edge | Keeps speed and rider | ⬜ | ✅ 0.2.0 dev, auto (mob rider) | ⬜ | ✅ 0.2.0 dev, auto (mob rider) | ⬜ | ⬜ |
| Boats across an edge | Keeps speed and rider | ⬜ | ✅ 0.2.0 dev, auto (mob rider; steering one yourself not tried) | ⬜ | ✅ 0.2.0 dev, auto (mob rider; steering one yourself not tried) | ⬜ | ⬜ |
| Players getting around across an edge | Ender pearls, elytra, horses, steering a boat, sword sweep, and respawning at a bed near an edge | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Sounds, particles and block cracks across an edge | Players across the edge get them | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Light in a 1 x 1 chunk world | Spreads and goes away like anywhere else | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Mobs notice targets across an edge | Same range as anywhere, walls still block sight | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Mobs chase across an edge | Shortest way, no stop at the edge; east-west, north-south and corners | ⬜ | ✅ 0.2.0 dev, auto + zombie played | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Mobs hit across an edge | Hit lands, knockback goes away from the mob | ⬜ | ✅ 0.2.0 dev, auto + zombie knockback played | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Bow, trident, potion and snowball mobs | Aim at the near copy (skeletons, drowned, witches, snow golems, illusioners) | ⬜ | ✅ 0.2.0 dev, auto + skeleton played | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Other shooters | Shots go toward the near copy: blaze, ghast, wither, llama, evoker fangs, pillager crossbow, breeze, shulker bullet | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Shooters with no test of their own | Guardian, vex, piglin crossbow (same code as pillager) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Entity searches across an edge | Everything that looks for entities in an area finds each one once, also across an edge | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Pushing and standing across an edge | Mobs and minecarts push apart, you can stand on a boat | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Potion clouds, eyes of ender, loyalty tridents | Affect, fly and return across an edge | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Animals across an edge | Breed, babies follow parents, flee and approach the right way | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Villagers across an edge | Find a job site and take the job | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Villagers go home and to bed across an edge | Walk straight there and get in | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Villagers: bells and gossip | Same as anywhere else | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Pets across an edge | Walk when near their owner, teleport to them when far | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Animals follow food across an edge | Walk the short way to whoever holds it | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Iron golems across an edge | Defend villagers and players | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Sculk sensors across an edge | Hear things there (wardens use the same code, not tested) | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Mob spawning, despawning and crops near an edge | Chunks and mobs across an edge count as near the player | ⬜ | ✅ 0.2.0 dev, auto (distances only) | ⬜ | ✅ 0.2.0 dev, auto (distances only) | ⬜ | ⬜ |
| Special moves with no test | Fox pounce, frog tongue, goat ram, squid flee, parrot shoulder, turtle and bee home, ravager roar, fireworks, llama caravan, wind charge jump | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Leads across an edge | Holds, and pulls the right way | ⬜ | 🟡 0.2.0 dev: pull passes auto, holding on not tried | ⬜ | 🟡 0.2.0 dev: pull passes auto, holding on not tried | ⬜ | ⬜ |
| Fishing rod across an edge | Pulls the right way | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |

### 6. Nether and End

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Nether portals | Come out at the matching spot, both ways | ⬜ | ✅ 0.2.0 dev, played on Auto (1/8) | ⬜ | ⬜ | ⬜ | ⬜ |
| Nether size: sizes are right | Auto follows the portal scale, Custom from the config file, saved per world | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Nether size: portals | Follow the two sizes (same size = 1:1), and come back to the same portal | ⬜ | ✅ 0.2.0 dev, auto + played at 64 x 64 | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Nether size: World Wrap tab | Auto and Custom work, fits small and big windows | ⬜ | ✅ 0.2.0 dev, played | ⬜ | ⬜ | ⬜ | ⬜ |
| Nether size: in game | Custom size wraps seamlessly, terrain blends | ⬜ | ✅ 0.2.0 dev, played at 16 x 16 and on Auto (8 x 8) | ⬜ | ⬜ | ⬜ | ⬜ |
| End settings | Same, custom and off all work | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |

### 7. Small worlds

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| End portal room (small worlds) | Room generates, portal opens | ⬜ | ✅ 0.1.0 | ⬜ | ✅ 0.1.0 | ⬜ | ⬜ |
| Blaze spawner room (small worlds) | Room generates, blazes spawn | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |
| Dragon fight in a small End | Can be won | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |

### 8. Multiplayer

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Multiplayer, 2+ players | See and reach each other across an edge | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Player without the mod joins | Can join and cross an edge | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Different mod versions | A 0.1.0 player on a 0.2.0 server, and the other way around: can join and cross, or gets a clear message | – | ⬜ | – | ⬜ | – | – |

### 9. Release

| Feature | Working means | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Release jar in a clean install | Starts and makes a wrapped world | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |

## Bugs

A fixed bug keeps its row, so we notice if it comes back.

| Bug | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|
| Mobs don't see, chase or pathfind across an edge (rows in stage 5) | ⬜ | 🟡 passes auto; zombie, skeleton, creeper, enderman and phantom played | ⬜ | 🟡 passes auto, not played | ⬜ | ⬜ |
| Fixed: mobs just across an edge counted as far from the player, so they could despawn in front of you | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: chunks just across an edge counted as far from the player, so no mobs spawned and no crops grew there | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: villagers couldn't find or claim a job site across an edge | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: light didn't carry across an edge, block or sky (land made before the fix keeps its old light until something changes there) | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: no border on a direction that doesn't wrap | ⬜ | 🟡 passes auto, not played | ⬜ | 🟡 passes auto, not played | ⬜ | ⬜ |
| Fixed: collisions and searches right at an edge could miss | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: a player's hits and item pickup right at an edge could miss (sword sweep not tested) | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: sounds, particles and block cracks across an edge weren't sent | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Server falls behind 2-4 s at times (2026-12-23: 5 times in 20 minutes on Fabric, once in a world that wasn't wrapping, so it may not be ours) | ⬜ | ❌ | ⬜ | ⬜ | ⬜ | ⬜ |
| Brief freeze, seen once on 2026-10-13 | – | ⬜ | – | – | – | – |
| Fixed: a portal just across an edge wasn't found, so a second one was built | ⬜ | ✅ 0.2.0 dev, auto (the search; not played) | ⬜ | ✅ 0.2.0 dev, auto (the search; not played) | ⬜ | ⬜ |
| Fixed: brain mobs didn't notice anyone across an edge | ⬜ | ✅ 0.2.0 dev, auto: zoglin and breeze; hoglin, piglin and warden share the code | ⬜ | ✅ 0.2.0 dev, auto: zoglin and breeze; hoglin, piglin and warden share the code | ⬜ | ⬜ |
| Fixed: a server could get stuck while closing (about 1 in 6 test runs). A chunk's unload job kept restarting itself when the chunk was needed again meanwhile. The looping code is the game's own; whether the mod makes it likelier isn't known | ⬜ | ✅ 0.2.0 dev, auto + 24 of 24 repeated runs closed | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: explosions didn't hurt or push anything across an edge, so creepers did no damage | ⬜ | ✅ 0.2.0 dev, auto + creeper damage played | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: endermen ignored a stare from across an edge, and teleported away from a target there | ⬜ | ✅ 0.2.0 dev, auto + stare played | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: phantoms didn't notice players across an edge, and dived the wrong way | ⬜ | ✅ 0.2.0 dev, auto + played | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: mobs and items placed past an edge from the near side freeze: no AI, no knockback (Andrew, 2026-12-25) | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ✅ 0.2.0 dev, auto | ⬜ | ⬜ |
| Fixed: one-chunk world hangs while generating | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |
| Fixed: crash when crossing during a chunk rebuild | ⬜ | 🟡 | ⬜ | 🟡 | ⬜ | ⬜ |

## Mods

Each supported mod gets the core checks: the game starts, a wrapped world is created, crossing an
edge, a Nether trip and back, save and reload. Then whatever that mod is likely to break. Write the
mod's version in the square. A bug that needs a certain mod also gets its own row under Bugs.

Use – where a mod has no build for that version and loader (checked on Modrinth, 2026-12-28; GeoGradient is only on
CurseForge). NeoForge 1.20.1 also runs mods made for Forge 1.20.1, marked "Forge build".

The automated checks for the two 1:1 Nether mods cover worlds that wrap in all directions and
north-south only.

### Mods that must work

Part of 0.2.0 (Andrew, 2026-12-28): a bad first impression with any of these is a deal breaker.

| Mod | Also check | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Sodium | Chunks shouldn't rebuild after crossing | ⬜ | ⬜ rebuild expected | – | ⬜ rebuild expected | – | – |
| Embeddium (Sodium for Forge) | Same as Sodium | ⬜ | – | ⬜ | ⬜ | ⬜ | – |
| Lithium | Mobs and collisions at an edge | ⬜ | ⬜ | – | ⬜ | – | – |
| Radium (Lithium for Forge) | Same as Lithium | – | – | ⬜ | ⬜ | ⬜ | – |
| Distant Horizons | Far terrain is the wrapped world, no line where real land ends, and nothing jumps when you cross. Goal: see your own builds past the edge | ⬜ | ⬜ | ⬜ Forge build | ⬜ | ⬜ | – |
| Iris (shaders) | Crossing with shaders on | ⬜ | ⬜ | – | ⬜ | – | – |
| Oculus (Iris for Forge) | Same as Iris | – | – | ⬜ | – | ⬜ | – |
| C2ME | Terrain and structures at an edge | ⬜ | ⬜ | – | ⬜ | – | – |
| ScalableLux | Light carries across an edge, starts with our light changes | – | ⬜ | – | ⬜ | – | – |
| FerriteCore | Core checks only | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | – |
| ModernFix | Core checks only | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | – |
| ImmediatelyFast | Core checks, and copies of players and mobs show | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| Entity Culling | Core checks, and copies of players and mobs across an edge are not hidden | ⬜ | ⬜ | ⬜ Forge build | ⬜ | ⬜ | ⬜ |
| All of them together | The mods above that exist for this build, in one game: core checks | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |

### Other mods

After 0.2.0.

| Mod | Also check | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| Nether Portal Coordinate Scale 1.0.2 | Auto picks full size, portals line up | ⬜ | 🟡 auto passes, not played | ⬜ | 🟡 auto passes, not played | ⬜ | ⬜ |
| 1 to 1 Nether 0.1 | Auto picks full size, portals line up | – | 🟡 auto passes, not played | – | 🟡 auto passes, not played | – | ⬜ |
| Portal CornerLink | Linked portals find each other, also past an edge | – | ⬜ | – | ⬜ | – | – |
| Portals: Relinked | Linked portals find each other, also past an edge | ⬜ | ⬜ | ⬜ Forge build | ⬜ | ⬜ | ⬜ |
| GeoGradient (Helimyne uses it) | Climate with north-south wrapping | ⬜ build not confirmed | ⬜ build not confirmed | ⬜ Forge build | ⬜ | ⬜ | – |
| Immersive Portals | Portals near an edge | ⬜ | ⬜ | ⬜ Forge build | ⬜ | ⬜ | – |
| Xaero's maps (in our dev setup) | Map after crossing | ⬜ | ⬜ | ⬜ Forge build | ⬜ | ⬜ | ⬜ |

## Numbered play-tests

One command sets up the place, time and mobs for a check. A number always means the same test, on every
loader and Minecraft version; each new version gets a column. New tests take the next number, and numbers aren't reused.

Copy `playtest/wraptest` into the `datapacks` folder of a 16 x 16 chunk test world with cheats on, then type
`/function wraptest:test_1`. `/reload` picks up changes.

| Test | What should happen | 1.20.1 Fabric | 1.21.1 Fabric | 1.20.1 NeoForge | 1.21.1 NeoForge | 1.20.1 Forge | 1.21.1 Forge |
|---|---|---|---|---|---|---|---|
| test_1 | A creeper crosses the edge, blows up, hurts you and pushes you back | ⬜ | 🟡 hurt played, push not confirmed | ⬜ | ⬜ | ⬜ | ⬜ |
| test_2 | An enderman across the edge notices your stare, then comes at you the short way (runs, or teleports to your side) | ⬜ | ✅ 0.2.0 dev, played: ran; teleport is auto only | ⬜ | ⬜ | ⬜ | ⬜ |
| test_3 | A phantom across the edge notices you, dives over the edge and hits you | ⬜ | ✅ 0.2.0 dev, played | ⬜ | ⬜ | ⬜ | ⬜ |
| test_4 | A lamp just before the edge lights both sides evenly, and both go dark when you break it | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |
| test_5 | A blaze and a pillager across the edge shoot straight at you | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ |

## Automated tests

Run them all with `python3 tools/test.py` (see the workflow above). It records what passed and complains if a test that
used to pass is gone. By hand:

    ./gradlew :fabric:runGametest :neoforge:runGameTestServer --parallel --continue

Worlds with other settings have their own small set of tests. Add `-PwrapProfile=off`, `eastwest` or `tiny`
(1 x 1 chunk) to one loader's task:

    ./gradlew :fabric:runGametest -PwrapProfile=tiny

A test that fails only sometimes can be run 25 times in a row by starting the test server with
`-Dseamless_test.repeat=<test name>`.

They run inside a real Minecraft server using its built-in GameTest system. The checks are one shared
list in `common/src/gametest`, so a new one runs on every loader. They aren't in the release jars.

Before trusting a new test, see it fail with the fix switched off. A mob that stops dead with the same speed
every tick is in a chunk that isn't active; that's the test's fault, not a bug at the edge.

Next candidates: block changes and redstone across an edge, guardians, vexes, piglin crossbows, iron golems.
