package com.jaywithabeanie.enhancedcoppergolems;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

/**
 * How a copper golem takes items out of a container: like a player clicking slots one after another. It takes the
 * first item it finds, then more of that same item from other slots, until it carries {@code maxCarried} (or a full
 * stack of an item that stacks lower).
 */
public final class SlotTaking {
	/** Ticks between two slots, like a player clicking one slot after another (a courier allay uses 5). */
	public static final int SLOT_INTERVAL = 8;
	/** Ticks the container stays open after the last slot. */
	public static final int CLOSE_DELAY = 10;

	private SlotTaking() {
	}

	/** How many of this item the golem carries at most. */
	public static int limit(ItemStack stack, int maxCarried) {
		return Math.min(maxCarried, stack.getMaxStackSize());
	}

	/**
	 * Takes from the first slot that holds anything, like vanilla, but up to {@code maxCarried} instead of 16.
	 *
	 * @return what was taken, or an empty stack for an empty container
	 */
	public static ItemStack takeFirst(Container container, int maxCarried) {
		for (int slot = 0; slot < container.getContainerSize(); slot++) {
			ItemStack inSlot = container.getItem(slot);
			if (!inSlot.isEmpty()) {
				return container.removeItem(slot, Math.min(inSlot.getCount(), limit(inSlot, maxCarried)));
			}
		}
		return ItemStack.EMPTY;
	}

	/** Whether the golem has room for more of what it holds, and another slot still holds that same item. */
	public static boolean canTakeMore(Container container, ItemStack held, int maxCarried) {
		return !held.isEmpty() && held.getCount() < limit(held, maxCarried) && matchingSlot(container, held) >= 0;
	}

	/**
	 * Takes more of the held item from the next slot holding it, and adds it to the held stack.
	 *
	 * @return how many items were taken
	 */
	public static int takeMore(Container container, ItemStack held, int maxCarried) {
		int room = limit(held, maxCarried) - held.getCount();
		int slot = matchingSlot(container, held);
		if (room <= 0 || slot < 0) {
			return 0;
		}
		ItemStack taken = container.removeItem(slot, Math.min(room, container.getItem(slot).getCount()));
		held.grow(taken.getCount());
		return taken.getCount();
	}

	/**
	 * Puts a stack into a container the way shift-clicking does: first onto stacks of the same item that have room, in
	 * slot order, then into empty slots, in slot order. (Vanilla golems use the first empty slot, even when a later slot
	 * already holds the item.) The stack is shrunk by what was stored.
	 *
	 * @return the stack, holding what didn't fit
	 */
	public static ItemStack insertLikeShiftClick(Container container, ItemStack stack) {
		if (stack.isEmpty()) {
			return stack;
		}
		int max = Math.min(container.getMaxStackSize(stack), stack.getMaxStackSize());
		boolean changed = false;
		for (int slot = 0; slot < container.getContainerSize() && !stack.isEmpty(); slot++) {
			ItemStack inSlot = container.getItem(slot);
			if (!inSlot.isEmpty() && ItemStack.isSameItemSameComponents(inSlot, stack) && inSlot.getCount() < max) {
				int amount = Math.min(max - inSlot.getCount(), stack.getCount());
				inSlot.grow(amount);
				stack.shrink(amount);
				changed = true;
			}
		}
		for (int slot = 0; slot < container.getContainerSize() && !stack.isEmpty(); slot++) {
			if (container.getItem(slot).isEmpty() && container.canPlaceItem(slot, stack)) {
				container.setItem(slot, stack.split(Math.min(max, stack.getCount())));
				changed = true;
			}
		}
		if (changed) {
			container.setChanged();
		}
		return stack;
	}

	/**
	 * Whether a container can hold this item at all. Shulker boxes can't hold items that can't go inside container items
	 * (like other shulker boxes); vanilla golems would put them in anyway.
	 */
	public static boolean accepts(Container container, ItemStack stack) {
		return !(container instanceof ShulkerBoxBlockEntity) || stack.getItem().canFitInsideContainerItems();
	}

	private static int matchingSlot(Container container, ItemStack held) {
		for (int slot = 0; slot < container.getContainerSize(); slot++) {
			ItemStack inSlot = container.getItem(slot);
			if (!inSlot.isEmpty() && ItemStack.isSameItemSameComponents(inSlot, held)) {
				return slot;
			}
		}
		return -1;
	}
}
