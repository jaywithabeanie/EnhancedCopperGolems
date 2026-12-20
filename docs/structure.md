# Structure

Minecraft's own sorting stays in charge, and `mixin/` changes parts of it. Rules about slots are in a file of their own,
so they can be unit-tested.

| To change                                                        | Open                                                           |
| ---------------------------------------------------------------- | -------------------------------------------------------------- |
| From and into which slots items go, how many, and how fast       | `SlotTaking.java`                                              |
| The settings in `config/enhanced_copper_golems.json`             | `GolemConfig.java`                                             |
| What happens at startup, and the name of the tag with containers | `EnhancedCopperGolems.java`                                    |
| Which containers are in that tag                                 | `copper_golem_destinations.json` in `src/main/resources/data/` |

## Changes to Minecraft

In `mixin/`. Names of things we add start with `enhancedCopperGolems$`.

| To change                                                    | Open                                        |
| ------------------------------------------------------------ | ------------------------------------------- |
| How a golem finds containers, takes items and puts them away | `TransportItemsBetweenContainersMixin.java` |
| Which containers it may sort into, and when it waits in line | `CopperGolemAiMixin.java`                   |
| That a shulker box knows which golems have it open           | `ShulkerBoxBlockEntityMixin.java`           |

Two files only give access to something that Minecraft keeps to itself: `CopperGolemAccessor.java` (the container a
golem has open) and `ShulkerBoxBlockInvoker.java` (whether a shulker box has room to open).

## The rest

- `src/main/resources/`: the mod's details, the list of mixins, and the icon, which is made from `art/icon.svg`.
- `curseforge/`: the text and picture of the mod's page on CurseForge. Changes have to be put there by hand.
- `foundation/`: a copy of the build setup in Beanie's Foundation that `gradlew build` refreshes. Never change it here.
