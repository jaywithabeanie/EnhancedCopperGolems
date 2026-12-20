# Enhanced Copper Golems

Copper golems also sort into barrels and shulker boxes, and take the same item from several slots in one go.

No new blocks, items or menus, and they still feel like vanilla.

## What changes

|                 | Vanilla                            | With this mod                                           |
| --------------- | ---------------------------------- | ------------------------------------------------------- |
| **Sorts into**  | Chests and trapped chests          | Barrels and shulker boxes too                           |
| **Takes**       | From one slot                      | The same item from several slots, until it carries enough |
| **Puts away**   | In the first slot with any room    | Onto the same item first, then in the first free slot   |

It works as you're used to: put items in a copper chest, and the golem brings them to your storage. It never puts anything into a copper chest, and never puts a shulker box into another shulker box.

## Settings

In `config/enhanced_copper_golems.json`, read again every time the world or server starts:

| Setting      | What it does                                 | Default          |
| ------------ | -------------------------------------------- | ---------------- |
| `maxCarried` | How many items a golem carries at once (1 to 64) | 16, like vanilla |

A data pack can change which containers golems sort into, with the block tag `enhanced_copper_golems:copper_golem_destinations`.

## What you need

- Minecraft 26.3 with Fabric
- [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api)
- In multiplayer, the server needs the mod.

## Beta

This mod is new, so please report anything that goes wrong on [GitHub](https://github.com/JayWithABeanie/EnhancedCopperGolems/issues). The source code is there too, under the MIT license.

## Other mods by JayWithABeanie

[![Courier Allays](https://raw.githubusercontent.com/JayWithABeanie/CourierAllays/main/curseforge/banner.png)](https://www.curseforge.com/minecraft/mc-mods/courier-allays)

Works well together: the courier drops leftovers in a copper chest, and your golem sorts them.
