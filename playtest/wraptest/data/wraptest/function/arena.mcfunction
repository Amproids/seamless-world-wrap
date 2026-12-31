# Blast-proof floor with invisible walls, high above the ground. The edge is the crying obsidian line.
fill 112 201 -8 127 204 8 air
fill -128 201 -8 -113 204 8 air
fill 112 200 -8 127 200 8 obsidian
fill -128 200 -8 -113 200 8 obsidian
fill 127 200 -8 127 200 8 crying_obsidian
fill -128 200 -8 -128 200 8 crying_obsidian
fill 112 201 -8 127 203 -8 barrier
fill 112 201 8 127 203 8 barrier
fill -128 201 -8 -113 203 -8 barrier
fill -128 201 8 -113 203 8 barrier
fill 112 201 -8 112 203 8 barrier
fill -113 201 -8 -113 203 8 barrier
forceload remove 112 -8 127 8
forceload remove -128 -8 -113 8
