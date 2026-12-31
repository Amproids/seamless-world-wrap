function wraptest:arena
time set midnight
weather clear
difficulty normal
gamemode survival @a
effect give @a night_vision 120 0
effect give @a health_boost 120 14
effect give @a instant_health 1 5
tp @a 122.5 201 0.5 -90 -30
summon phantom -121.5 212 0.5 {Tags:["wraptest"],PersistenceRequired:1b}
tellraw @a "Test 3: Look up past the purple line. The phantom should circle over you, then dive and hit you. Give it 20 seconds."
