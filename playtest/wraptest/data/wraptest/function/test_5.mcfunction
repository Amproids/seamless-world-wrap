# A blaze and a pillager across the edge. Their shots should come straight at you over the line.
kill @e[tag=wraptest]
forceload add 112 -8 127 8
forceload add -128 -8 -113 8
schedule function wraptest:test_5_start 40t replace
