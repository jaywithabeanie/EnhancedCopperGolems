# Enhanced Copper Golems

Copper golems also sort into barrels and shulker boxes, and take the same item from several slots in one go. They still
feel like vanilla. No new blocks, items or menus. For Minecraft 26.3 with Fabric and Fabric API.

- Put items in a copper chest, and the golem brings them to your chests, barrels and shulker boxes. It never puts
  anything into a copper chest.
- It fills up stacks of the same item first, and then uses the first free slot, like shift-clicking.
- `config/enhanced_copper_golems.json` sets how many items it carries at once: 16 like vanilla, or up to 64.
- A data pack can change which containers it sorts into, with the block tag
  `enhanced_copper_golems:copper_golem_destinations`.

Goes well with [Courier Allays](https://github.com/JayWithABeanie/CourierAllays): the allay brings leftovers to a copper
chest, and the golem sorts them. Neither needs the other.

Download it from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-copper-golems).

_In beta:_ please report what goes wrong on the [issues page](https://github.com/JayWithABeanie/EnhancedCopperGolems/issues).
How it works inside: [docs/README.md](docs/README.md).
