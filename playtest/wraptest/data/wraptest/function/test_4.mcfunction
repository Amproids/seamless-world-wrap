# A dark tunnel through the edge with a lamp on the near side. Its light should reach the far side with no step.
kill @e[tag=wraptest]
forceload add 112 -8 127 8
forceload add -128 -8 -113 8
schedule function wraptest:test_4_start 40t replace
