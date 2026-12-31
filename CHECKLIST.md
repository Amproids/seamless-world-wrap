# Checklist

What to do, in order. Top unchecked box is next. [TESTING.md](TESTING.md) says what was really checked on
which loader; a box here is only ticked when its TESTING.md squares are ✅. [ROADMAP.md](ROADMAP.md) says why.

## 0.2.0: Nether size and mobs across edges

### Nether size (code done)
- [ ] NeoForge: World Wrap tab looks right (Andrew)
- [ ] NeoForge: play a custom Nether size, terrain blends (Andrew)
- [ ] NeoForge: portals there and back (Andrew)
- [ ] Load a world made with the 0.1.0 release jar

### Mobs across an edge
- [x] Notice a target across an edge
- [x] Chase across it without stopping at the edge
- [x] Hit it, with knockback the right way
- [x] Skeletons, drowned, witches, snow golems and illusioners aim the right way
- [ ] Leads and fishing rods pull the right way
- [ ] Andrew plays it: zombie, skeleton, spider and creeper, both loaders
- [ ] Andrew plays test_4 (light) and test_5 (blaze and pillager)
- [x] Blaze, ghast, wither, llama, evoker, breeze, shulker and pillager shoot the right way
- [ ] Guardian, vex and piglin crossbows (no test yet)
- [x] Endermen notice being stared at across an edge, and teleport toward a target the right way
- [x] Creeper and other explosions hurt and push across an edge
- [x] Phantoms notice and dive across an edge
- [x] Brain mobs notice across an edge (zoglin and breeze tested, the rest share the code)
- [x] Animals breed, follow parents and flee the right way across an edge
- [x] Animals follow food across an edge
- [x] Tamed pets follow and teleport
- [ ] Iron golems defend across an edge
- [x] Villagers take a job across an edge
- [x] Villagers walk home and sleep across an edge
- [ ] Villagers: bells and gossip
- [x] Mob spawning, despawning and crops near an edge (distances)
- [x] Loyalty tridents, eyes of ender and potion clouds

### Other bugs
- [x] Find out why a test server got stuck closing (chunk unloading loop)
- [x] Entity searches across an edge, pushing, standing on boats
- [x] Player hits and item pickup right at an edge
- [x] A portal just across an edge is found, no second one built
- [x] Light carries across an edge
- [x] World border on a direction that doesn't wrap
- [ ] Andrew looks at the border in a new world with only East-West on, both loaders
- [ ] Find out why the server falls behind 2-4 s at times
- [x] Sounds, particles and block cracks across an edge

### Never tested yet
- [ ] Two or more players see and reach each other across an edge
- [ ] A player without the mod joins and crosses (if it works: "Optional on client" on Modrinth)
- [ ] A real dedicated server uses its config file (the test server does)
- [ ] World from before the mod doesn't wrap
- [ ] Play with wrapping off, and with one direction only (automated checks pass)
- [ ] Village across an edge is whole
- [x] Boats and minecarts keep their speed and a mob rider
- [ ] Steer a boat across an edge yourself (Andrew)
- [ ] End settings: same, custom, off
- [ ] Every 🟡 in TESTING.md, on both loaders

### 6 builds: 1.20.1 and 1.21.1, each on Fabric, NeoForge and Forge
1.21.1 Fabric and NeoForge are the two we have.

1.21.1:
- [ ] Empty jars build on Forge
- [ ] Shared code and patches moved over
- [ ] Automated tests run and pass
- [ ] Columns in TESTING.md filled in
- [ ] Andrew plays it: tab, crossing, Nether, mobs

1.20.1 (TheWolf54 on CurseForge asked for Forge):
- [ ] Check that one jar works on both Forge and NeoForge, which are nearly the same on 1.20.1
- [ ] Empty jars build on all three loaders
- [ ] Shared code and patches moved over
- [ ] Automated tests run and pass
- [ ] Columns in TESTING.md filled in
- [ ] Andrew plays it: tab, crossing, Nether, mobs

### Testing tools (workflow in TESTING.md)
- [x] One command runs every test and records what passed (`tools/test.py`)
- [x] A green square needs a passing test or Andrew (`tools/proof.json`)
- [ ] Save and reopen test: nothing lost or doubled at an edge
- [ ] Long run: fake players cross edges for hours, with saves
- [ ] Start the real jars by themselves, alone and with each must-work mod
- [ ] Robot player in the real game: walks across an edge and compares screenshots for a jump or flicker
- [ ] Two players on one server, automated

### Mods that must work (on every build where they exist)
- [ ] Sodium and Embeddium: no chunk rebuild after crossing
- [ ] Distant Horizons: far land is the wrapped world, crossing doesn't disturb it
- [ ] Distant Horizons: see your own builds past the edge (the marketing shot)
- [ ] Lithium and Radium
- [ ] Iris and Oculus
- [ ] C2ME
- [ ] ScalableLux

### Release 0.2.0
- [ ] Every square in TESTING.md rechecked with the release jars
- [ ] Version number, changelog, page text and known limitations updated
- [ ] Clean install of each jar starts and makes a wrapped world
- [ ] Tag, then upload to Modrinth and CurseForge (Andrew)
- [ ] Answer Helimyne and TheWolf54 on CurseForge (Andrew)

## Next release after 0.2.0: Minecraft 26.3 and 26.4.1, on Fabric, NeoForge and Forge

26.3:
- [ ] Empty jars build on all three loaders
- [ ] Shared code and patches moved over
- [ ] Automated tests run and pass
- [ ] Columns in TESTING.md filled in
- [ ] Andrew plays it: tab, crossing, Nether, mobs

26.4.1:
- [ ] Check that the 26.4.1 jars also start on 26.4
- [ ] Empty jars build on all three loaders
- [ ] Shared code and patches moved over
- [ ] Automated tests run and pass
- [ ] Columns in TESTING.md filled in
- [ ] Andrew plays it: tab, crossing, Nether, mobs

## World generation
- [ ] Sizes past 2048 x 2048
- [ ] Polar ice caps
- [ ] Climate bands by latitude
- [ ] Realistic continents
- [ ] Try terrain mods, fix the ones that don't blend

## Mods
- [ ] FerriteCore and ModernFix
- [ ] The two 1:1 Nether mods, played
- [ ] Portal CornerLink and Portals: Relinked
- [ ] GeoGradient
- [ ] Immersive Portals
- [ ] Xaero's maps
