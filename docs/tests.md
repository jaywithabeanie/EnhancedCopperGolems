# Tests

`gradlew build` runs both kinds. The in-world tests alone: `gradlew runGameTest --rerun`.

| To test                          | Add it to              |
| -------------------------------- | ---------------------- |
| Slots and amounts                | `SlotTakingTest.java`  |
| The settings                     | `GolemConfigTest.java` |
| Anything a golem does in a world | `GolemGameTests.java`  |

Rules that need no world go in a file of their own, with a unit test. Everything a player notices gets a test in a
world.

## Unit tests

A test that uses items extends `MinecraftTest.java`. Minecraft normally fills in things like stack sizes when a world
loads, and that class does it without one.

## Tests in a world

`setup` makes the same place every time: a floor, a copper chest, a golem, and the block you give it as the destination.

- To look at what a golem takes, give `setup` a block that isn't a container. The golem then keeps holding it.
- To test that something does **not** happen, wait long enough for a whole visit first, like the tests that are there.
