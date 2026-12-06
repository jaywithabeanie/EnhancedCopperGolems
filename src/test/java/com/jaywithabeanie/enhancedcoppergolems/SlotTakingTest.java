package com.jaywithabeanie.enhancedcoppergolems;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.junit.jupiter.api.Test;

class SlotTakingTest extends MinecraftTest {
	@Test
	void takeFirstTakesFromTheFirstFilledSlotUpToTheLimit() {
		SimpleContainer container = new SimpleContainer(5);
		container.setItem(1, new ItemStack(Items.DIRT, 40));
		container.setItem(2, new ItemStack(Items.STONE, 10));

		ItemStack taken = SlotTaking.takeFirst(container, 16);

		assertTrue(taken.is(Items.DIRT));
		assertEquals(16, taken.getCount());
		assertEquals(24, container.getItem(1).getCount());
		assertEquals(10, container.getItem(2).getCount(), "other slots wait");
	}

	@Test
	void takeFirstUsesTheConfiguredLimit() {
		SimpleContainer container = new SimpleContainer(1);
		container.setItem(0, new ItemStack(Items.DIRT, 64));
		assertEquals(64, SlotTaking.takeFirst(container, 64).getCount());
	}

	@Test
	void takeMoreTakesOneMatchingSlotAtATime() {
		SimpleContainer container = new SimpleContainer(4);
		container.setItem(0, new ItemStack(Items.DIRT, 5));
		container.setItem(2, new ItemStack(Items.STONE, 5));
		container.setItem(3, new ItemStack(Items.STONE, 20));
		ItemStack held = new ItemStack(Items.STONE, 5);

		assertTrue(SlotTaking.canTakeMore(container, held, 16));
		assertEquals(5, SlotTaking.takeMore(container, held, 16));
		assertEquals(10, held.getCount());
		assertEquals(6, SlotTaking.takeMore(container, held, 16), "only what still fits");
		assertEquals(16, held.getCount());
		assertEquals(14, container.getItem(3).getCount());
		assertFalse(SlotTaking.canTakeMore(container, held, 16), "full");
		assertEquals(5, container.getItem(0).getCount(), "other items are left alone");
	}

	@Test
	void theItemsOwnStackSizeIsALimitToo() {
		SimpleContainer container = new SimpleContainer(3);
		container.setItem(0, new ItemStack(Items.ENDER_PEARL, 10));
		container.setItem(1, new ItemStack(Items.ENDER_PEARL, 10));
		ItemStack held = SlotTaking.takeFirst(container, 64);
		assertEquals(10, held.getCount());
		SlotTaking.takeMore(container, held, 64);
		assertEquals(16, held.getCount(), "ender pearls stack to 16");
		assertFalse(SlotTaking.canTakeMore(container, held, 64));
	}

	@Test
	void nothingMoreWithoutAMatchingSlot() {
		SimpleContainer container = new SimpleContainer(2);
		container.setItem(0, new ItemStack(Items.DIRT, 5));
		ItemStack held = new ItemStack(Items.STONE, 5);
		assertFalse(SlotTaking.canTakeMore(container, held, 16));
		assertEquals(0, SlotTaking.takeMore(container, held, 16));
		assertEquals(5, held.getCount());
	}

	@Test
	void insertingTopsUpAMatchingStackBeforeUsingAnEmptySlot() {
		SimpleContainer container = new SimpleContainer(4);
		container.setItem(2, new ItemStack(Items.REDSTONE, 10));
		ItemStack left = SlotTaking.insertLikeShiftClick(container, new ItemStack(Items.REDSTONE, 10));
		assertTrue(left.isEmpty());
		assertEquals(20, container.getItem(2).getCount());
		assertTrue(container.getItem(0).isEmpty(), "the empty slots before it stay empty");
		assertTrue(container.getItem(1).isEmpty());
	}

	@Test
	void insertingFillsEveryMatchingStackThenTheFirstEmptySlot() {
		SimpleContainer container = new SimpleContainer(5);
		container.setItem(1, new ItemStack(Items.STONE, 60));
		container.setItem(3, new ItemStack(Items.STONE, 60));
		ItemStack left = SlotTaking.insertLikeShiftClick(container, new ItemStack(Items.STONE, 16));
		assertTrue(left.isEmpty());
		assertEquals(64, container.getItem(1).getCount());
		assertEquals(64, container.getItem(3).getCount());
		assertEquals(8, container.getItem(0).getCount(), "the rest goes to the first empty slot");
		assertTrue(container.getItem(2).isEmpty());
	}

	@Test
	void insertingIntoAFullContainerReturnsEverything() {
		SimpleContainer container = new SimpleContainer(2);
		container.setItem(0, new ItemStack(Items.DIRT, 64));
		container.setItem(1, new ItemStack(Items.STONE, 64));
		ItemStack left = SlotTaking.insertLikeShiftClick(container, new ItemStack(Items.REDSTONE, 10));
		assertEquals(10, left.getCount());
		assertTrue(left.is(Items.REDSTONE));
	}

	@Test
	void insertingRespectsTheItemsStackSize() {
		SimpleContainer container = new SimpleContainer(3);
		container.setItem(1, new ItemStack(Items.ENDER_PEARL, 10));
		ItemStack left = SlotTaking.insertLikeShiftClick(container, new ItemStack(Items.ENDER_PEARL, 16));
		assertTrue(left.isEmpty());
		assertEquals(16, container.getItem(1).getCount());
		assertEquals(10, container.getItem(0).getCount());
	}

	@Test
	void shulkerBoxesDontAcceptShulkerBoxes() {
		ShulkerBoxBlockEntity box = new ShulkerBoxBlockEntity(BlockPos.ZERO, Blocks.SHULKER_BOX.defaultBlockState());
		assertFalse(SlotTaking.accepts(box, new ItemStack(Items.SHULKER_BOX)));
		assertTrue(SlotTaking.accepts(box, new ItemStack(Items.STONE)));
		assertTrue(SlotTaking.accepts(new SimpleContainer(1), new ItemStack(Items.SHULKER_BOX)));
	}
}
