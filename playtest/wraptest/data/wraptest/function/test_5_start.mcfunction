function wraptest:arena
time set noon
weather clear
difficulty normal
gamemode survival @a
effect give @a health_boost 120 14
effect give @a instant_health 1 5
effect give @a fire_resistance 120 0
tp @a 122.5 201 0.5 -90 0
summon blaze -120.5 201 -4.5 {Tags:["wraptest"],PersistenceRequired:1b}
summon pillager -121.5 201 4.5 {Tags:["wraptest"],PersistenceRequired:1b,HandItems:[{id:"minecraft:crossbow",count:1},{}]}
tellraw @a "Test 5: A blaze and a pillager across the purple line. Fireballs and arrows should come straight at you, not away from you. You don't burn."
