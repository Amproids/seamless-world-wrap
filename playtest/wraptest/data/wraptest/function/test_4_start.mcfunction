function wraptest:arena
time set midnight
weather clear
difficulty peaceful
gamemode survival @a
effect clear @a night_vision
fill 117 201 -2 127 204 2 stone
fill -128 201 -2 -118 204 2 stone
fill 117 201 -1 127 203 1 air
fill -128 201 -1 -118 203 1 air
setblock 126 203 0 glowstone
tp @a 118.5 201 0.5 -90 0
tellraw @a "Test 4: One lamp hangs just before the purple line. The light on the floor should fade evenly on both sides of the line, with no sudden dark. Then break the lamp: both sides should go dark."
