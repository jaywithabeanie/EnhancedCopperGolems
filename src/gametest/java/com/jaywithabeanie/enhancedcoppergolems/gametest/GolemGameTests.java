package com.jaywithabeanie.enhancedcoppergolems.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * In-world tests for the copper golem changes. Each test builds a stone floor with a copper chest (the source), a
 * destination container a few blocks away and a copper golem in between. Run with {@code gradlew runGameTest}.
 */
public class GolemGameTests {
	private static final BlockPos SOURCE = new BlockPos(2, 1, 2);
	private static final BlockPos DESTINATION = new BlockPos(6, 1, 6);
	private static final Vec3 GOLEM_POS = new Vec3(4.5, 1, 4.5);

	@GameTest(maxTicks = 600)
	public void sortsIntoABarrel(GameTestHelper helper) {
		CopperGolem golem = setup(helper, Blocks.BARREL);
		helper.setBlock(DESTINATION.above(), Blocks.STONE); // stacked barrels are fine, unlike a chest with a block on top
		source(helper).setItem(0, new ItemStack(Items.STONE, 10));
		helper.succeedWhen(() -> {
			assertEquals(helper, 10, destination(helper).countItem(Items.STONE), "stone in the barrel");
			assertTrue(helper, golem.getMainHandItem().isEmpty(), "the golem put everything down");
			assertTrue(helper, !helper.getBlockState(DESTINATION).getValue(BarrelBlock.OPEN), "the barrel is closed again");
		});
	}

	@GameTest(maxTicks = 600)
	public void sortsIntoAShulkerBox(GameTestHelper helper) {
		CopperGolem golem = setup(helper, Blocks.SHULKER_BOX);
		source(helper).setItem(0, new ItemStack(Items.STONE, 10));
		helper.succeedWhen(() -> {
			assertEquals(helper, 10, destination(helper).countItem(Items.STONE), "stone in the shulker box");
			assertTrue(helper, golem.getMainHandItem().isEmpty(), "the golem put everything down");
			ShulkerBoxBlockEntity box = helper.getBlockEntity(DESTINATION, ShulkerBoxBlockEntity.class);
			assertTrue(helper, box.getAnimationStatus() == ShulkerBoxBlockEntity.AnimationStatus.CLOSED, "the shulker box is closed again");
		});
	}

	@GameTest(maxTicks = 400)
	public void shulkerBoxesDontGoIntoShulkerBoxes(GameTestHelper helper) {
		setup(helper, Blocks.SHULKER_BOX);
		source(helper).setItem(0, new ItemStack(Items.SHULKER_BOX));
		helper.runAfterDelay(300, () -> {
			assertTrue(helper, destination(helper).isEmpty(), "a shulker box can't hold another shulker box");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 400)
	public void copperChestsAreStillNotADestination(GameTestHelper helper) {
		setup(helper, Blocks.COPPER_CHEST.weathering().unaffected());
		source(helper).setItem(0, new ItemStack(Items.STONE, 10));
		helper.runAfterDelay(300, () -> {
			assertTrue(helper, destination(helper).isEmpty(), "like vanilla, golems never sort into copper chests");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 600)
	public void putsItemsOntoAMatchingStackFirst(GameTestHelper helper) {
		CopperGolem golem = setup(helper, Blocks.CHEST);
		Container chest = destination(helper);
		chest.setItem(0, new ItemStack(Items.DIRT, 1));
		chest.setItem(2, new ItemStack(Items.REDSTONE, 10));
		source(helper).setItem(0, new ItemStack(Items.REDSTONE, 10));
		helper.succeedWhen(() -> {
			assertTrue(helper, golem.getMainHandItem().isEmpty(), "the golem put everything down");
			assertEquals(helper, 20, count(chest.getItem(2), Items.REDSTONE), "redstone in the slot that had redstone");
			assertTrue(helper, chest.getItem(1).isEmpty(), "the empty slot before it stays empty, like shift-clicking");
		});
	}

	@GameTest(maxTicks = 400)
	public void takesTheSameItemFromSeveralSlots(GameTestHelper helper) {
		CopperGolem golem = setup(helper, Blocks.STONE); // nowhere to put it: it keeps holding what it took
		Container source = source(helper);
		source.setItem(0, new ItemStack(Items.STONE, 5));
		source.setItem(1, new ItemStack(Items.DIRT, 3));
		source.setItem(2, new ItemStack(Items.STONE, 5));
		source.setItem(3, new ItemStack(Items.STONE, 5));
		source.setItem(4, new ItemStack(Items.STONE, 5));
		helper.succeedWhen(() -> {
			assertEquals(helper, 16, count(golem.getMainHandItem(), Items.STONE), "stone carried (vanilla limit of 16)");
			assertEquals(helper, 4, source.countItem(Items.STONE), "stone left in the copper chest");
			assertEquals(helper, 3, source.countItem(Items.DIRT), "other items are left alone");
		});
	}

	@GameTest(maxTicks = 400)
	public void severalSlotsTakeLongerThanOne(GameTestHelper helper) {
		CopperGolem golem = setup(helper, Blocks.STONE);
		Container source = source(helper);
		source.setItem(0, new ItemStack(Items.STONE, 4));
		source.setItem(1, new ItemStack(Items.STONE, 4));
		source.setItem(2, new ItemStack(Items.STONE, 4));
		int[] firstTaken = {-1};
		helper.onEachTick(() -> {
			if (firstTaken[0] < 0 && !golem.getMainHandItem().isEmpty()) {
				firstTaken[0] = (int) helper.getTick();
			}
		});
		helper.succeedWhen(() -> {
			assertTrue(helper, firstTaken[0] >= 0, "the golem took something");
			assertEquals(helper, 12, count(golem.getMainHandItem(), Items.STONE), "stone carried");
			// The first slot is taken at once, the other two 8 ticks apart.
			assertTrue(helper, helper.getTick() - firstTaken[0] >= 16, "one slot at a time, like a player");
		});
	}

	// ------------------------------------------------------------------ setup and helpers

	private static CopperGolem setup(GameTestHelper helper, Block destination) {
		for (int x = 0; x < 9; x++) {
			for (int z = 0; z < 9; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
		helper.setBlock(SOURCE, Blocks.COPPER_CHEST.weathering().unaffected());
		helper.setBlock(DESTINATION, destination);
		return helper.spawn(EntityTypes.COPPER_GOLEM, GOLEM_POS);
	}

	private static Container source(GameTestHelper helper) {
		return (Container) helper.getBlockEntity(SOURCE, BlockEntity.class);
	}

	private static Container destination(GameTestHelper helper) {
		return (Container) helper.getBlockEntity(DESTINATION, BlockEntity.class);
	}

	private static int count(ItemStack stack, Item item) {
		return stack.is(item) ? stack.getCount() : 0;
	}

	private static void assertTrue(GameTestHelper helper, boolean condition, String message) {
		helper.assertTrue(condition, message);
	}

	private static void assertEquals(GameTestHelper helper, int expected, int actual, String what) {
		helper.assertTrue(expected == actual, what + ": expected " + expected + " but was " + actual);
	}
}
