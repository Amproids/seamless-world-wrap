function wraptest:arena
time set noon
weather clear
difficulty normal
gamemode survival @a
effect give @a health_boost 120 14
effect give @a instant_health 1 5
tp @a 123.5 201 0.5 -90 0
summon creeper -122.5 201 0.5 {Tags:["wraptest"],PersistenceRequired:1b}
tellraw @a "Test 1: The dark purple line is the edge. Stand still and let the creeper come."
