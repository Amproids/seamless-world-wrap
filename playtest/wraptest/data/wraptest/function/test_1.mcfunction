# You stand on the west side of the edge, a creeper on the east side. Its blast should hurt and push you.
kill @e[tag=wraptest]
forceload add 112 -8 127 8
forceload add -128 -8 -113 8
schedule function wraptest:test_1_start 40t replace
