function wraptest:arena
time set midnight
weather clear
difficulty normal
gamemode survival @a
effect give @a night_vision 120 0
effect give @a health_boost 120 14
effect give @a instant_health 1 5
tp @a 117.5 201 0.5 -90 0
summon enderman -114.5 201 0.5 {Tags:["wraptest"],PersistenceRequired:1b,Rotation:[90f,0f]}
tellraw @a "Test 2: Stare at the enderman's head across the purple line until it opens its mouth, then look away. It should come straight over the line."
