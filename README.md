# Enhanced Copper Golems

A Fabric mod for Minecraft 26.3 that lets copper golems sort into more than just chests, while still behaving like vanilla. No new blocks, items or UI.

- **More containers:** besides chests and trapped chests, copper golems also put items into **barrels** and **shulker boxes**. They still only take items out of copper chests, and never put items into a copper chest.
- **Like a player would:** a barrel with a block on top is fine (barrels open anyway), a shulker box whose lid can't open is skipped, and a shulker box never gets another shulker box put inside it. Containers open and close with their normal sounds and animations.
- **Grabs the same item from several slots:** after taking from the first slot, the golem keeps taking that same item from other slots until it carries a full load, one slot at a time, a little slower than a courier allay. Other items stay where they are.
- **Puts items away like shift-clicking:** onto stacks of the same item first, then into the first free slot, instead of vanilla's "first free slot, even if the item is already further down".
- **Configurable load:** `config/enhanced_copper_golems.json` sets how many items a golem carries per trip (`maxCarried`, default 16 like vanilla, 1 to 64, never more than the item stacks to).
- **Datapack friendly:** the containers golems sort into are the block tag `enhanced_copper_golems:copper_golem_destinations`.

Pairs nicely with [Courier Allays](https://github.com/jaywithabeanie/CourierAllays): the allay drops leftovers in a copper chest on its note block, and the golem sorts them into your barrels and shulker boxes. Neither mod needs the other.

*Work in progress.*
