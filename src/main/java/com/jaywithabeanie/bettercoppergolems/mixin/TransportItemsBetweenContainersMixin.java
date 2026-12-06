package com.jaywithabeanie.bettercoppergolems.mixin;

import com.jaywithabeanie.bettercoppergolems.GolemConfig;
import com.jaywithabeanie.bettercoppergolems.SlotTaking;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The copper golem's sorting behaviour, extended to every container in the destinations tag (barrels and shulker boxes)
 * and to taking the same item from several slots, one slot at a time like a player.
 */
@Mixin(TransportItemsBetweenContainers.class)
public abstract class TransportItemsBetweenContainersMixin {
	/** Vanilla's tick at which the golem takes or places its items and closes the container. */
	@Unique
	private static final int INTERACTION_TICK = 60;

	@Shadow
	private int ticksSinceReachingTarget;
	@Shadow
	private TransportItemsBetweenContainers.@Nullable TransportItemTarget target;

	/** Whether the golem is still taking more slots after tick 60. */
	@Unique
	private boolean betterCopperGolems$taking;
	@Unique
	private int betterCopperGolems$nextSlotTick;
	/** The tick at which the container closes, or -1 while there's more to take. */
	@Unique
	private int betterCopperGolems$closeTick = -1;

	@Shadow
	private TransportItemsBetweenContainers.@Nullable TransportItemTarget isTargetValidToPick(
		PathfinderMob body, Level level, BlockEntity blockEntity, Set<GlobalPos> visitedPositions,
		Set<GlobalPos> unreachablePositions, AABB targetBlockSearchArea
	) {
		throw new AssertionError();
	}

	@Shadow
	private AABB getTargetSearchArea(PathfinderMob mob) {
		throw new AssertionError();
	}

	@Shadow
	private int getHorizontalSearchDistance(PathfinderMob mob) {
		throw new AssertionError();
	}

	@Shadow
	private boolean isWithinTargetDistance(
		double distance, TransportItemsBetweenContainers.TransportItemTarget target, Level level, PathfinderMob body, Vec3 fromPos
	) {
		throw new AssertionError();
	}

	@Shadow
	private Vec3 getCenterPos(PathfinderMob body) {
		throw new AssertionError();
	}

	@Shadow
	private void onTargetInteraction(TransportItemsBetweenContainers.TransportItemTarget target, PathfinderMob body) {
		throw new AssertionError();
	}

	@Shadow
	private void onStartTravelling(PathfinderMob body) {
		throw new AssertionError();
	}

	@Shadow
	protected abstract void clearMemoriesAfterMatchingTargetFound(PathfinderMob body);

	// ------------------------------------------------------------------ finding containers

	/**
	 * Vanilla only looks at chest block entities. Look at every container block entity instead; which ones count is
	 * still decided by vanilla's source and destination checks (the destinations tag, see CopperGolemAiMixin).
	 */
	@Inject(method = "getTransportTarget", at = @At("HEAD"), cancellable = true)
	private void betterCopperGolems$findAnyContainer(
		ServerLevel level, PathfinderMob body, CallbackInfoReturnable<Optional<TransportItemsBetweenContainers.TransportItemTarget>> cir
	) {
		AABB searchArea = this.getTargetSearchArea(body);
		Set<GlobalPos> visited = body.getBrain().getMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS).orElse(Set.of());
		Set<GlobalPos> unreachable = body.getBrain().getMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS).orElse(Set.of());
		List<ChunkPos> chunks = ChunkPos.rangeClosed(ChunkPos.containing(body.blockPosition()),
			Math.floorDiv(this.getHorizontalSearchDistance(body), 16) + 1).toList();
		TransportItemsBetweenContainers.TransportItemTarget closest = null;
		double closestDistance = Float.MAX_VALUE;

		for (ChunkPos chunkPos : chunks) {
			LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
			if (chunk == null) {
				continue;
			}
			for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
				if (!(blockEntity instanceof Container)) {
					continue;
				}
				double distance = blockEntity.getBlockPos().distToCenterSqr(body.position());
				if (distance < closestDistance) {
					TransportItemsBetweenContainers.TransportItemTarget target =
						this.isTargetValidToPick(body, level, blockEntity, visited, unreachable, searchArea);
					if (target != null) {
						closest = target;
						closestDistance = distance;
					}
				}
			}
		}
		cir.setReturnValue(Optional.ofNullable(closest));
	}

	/**
	 * Vanilla treats every target like a chest: blocked by a block or cat on top. That only applies to chests. A shulker
	 * box is blocked when its lid can't open (like for a player); a barrel never is.
	 */
	@Inject(method = "isTargetBlocked", at = @At("HEAD"), cancellable = true)
	private void betterCopperGolems$isBlocked(
		Level level, TransportItemsBetweenContainers.TransportItemTarget target, CallbackInfoReturnable<Boolean> cir
	) {
		if (target.state().getBlock() instanceof ChestBlock) {
			return;
		}
		if (target.blockEntity() instanceof ShulkerBoxBlockEntity shulkerBox) {
			cir.setReturnValue(!ShulkerBoxBlockInvoker.betterCopperGolems$canOpen(target.state(), level, target.pos(), shulkerBox));
		} else {
			cir.setReturnValue(false);
		}
	}

	/** A shulker box can't take items like other shulker boxes: the golem shakes its head, like at a full chest. */
	@Inject(method = "matchesLeavingItemsRequirement", at = @At("RETURN"), cancellable = true)
	private static void betterCopperGolems$shulkerBoxRules(PathfinderMob body, Container container, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && !SlotTaking.accepts(container, body.getMainHandItem())) {
			cir.setReturnValue(false);
		}
	}

	// ------------------------------------------------------------------ taking from several slots

	/**
	 * Vanilla takes up to 16 items from the first slot at tick 60 and leaves. Instead, take up to the configured amount
	 * from the first slot, then keep taking that same item from other slots, one every {@link SlotTaking#SLOT_INTERVAL}
	 * ticks, and close the container {@link SlotTaking#CLOSE_DELAY} ticks after the last one.
	 * <p>
	 * Vanilla's interaction callback (animation, sounds, opening and closing the container) runs on tick 1, 9 and 60.
	 * While taking more slots it's shown tick 59, so it neither closes nor replays anything, and tick 60 at the end.
	 */
	@Inject(method = "onReachedTarget", at = @At("HEAD"), cancellable = true)
	private void betterCopperGolems$takeSeveralSlots(
		TransportItemsBetweenContainers.TransportItemTarget target, Level level, PathfinderMob body, CallbackInfo ci
	) {
		Container container = target.container();
		int maxCarried = GolemConfig.get().maxCarried;

		if (!this.betterCopperGolems$taking) {
			boolean pickingUpNow = this.ticksSinceReachingTarget + 1 >= INTERACTION_TICK
				&& body.getMainHandItem().isEmpty()
				&& !container.isEmpty()
				&& this.isWithinTargetDistance(2.0, target, level, body, this.getCenterPos(body));
			if (!pickingUpNow) {
				return; // vanilla: walking up, waiting for tick 60, placing items, or nothing to take
			}
			ci.cancel();
			this.ticksSinceReachingTarget++;
			ItemStack taken = SlotTaking.takeFirst(container, maxCarried);
			body.setItemSlot(EquipmentSlot.MAINHAND, taken);
			body.setGuaranteedDrop(EquipmentSlot.MAINHAND);
			container.setChanged();
			if (SlotTaking.canTakeMore(container, taken, maxCarried)) {
				this.betterCopperGolems$taking = true;
				this.betterCopperGolems$nextSlotTick = this.ticksSinceReachingTarget + SlotTaking.SLOT_INTERVAL;
				this.betterCopperGolems$closeTick = -1;
				this.betterCopperGolems$interactAt(target, body, INTERACTION_TICK - 1);
			} else {
				this.betterCopperGolems$finish(target, body);
			}
			return;
		}

		ci.cancel();
		if (!this.isWithinTargetDistance(2.0, target, level, body, this.getCenterPos(body))) {
			// Pushed away: keep what it has and bring it somewhere, like vanilla after taking items.
			this.clearMemoriesAfterMatchingTargetFound(body);
			this.onStartTravelling(body);
			return;
		}
		int ticks = ++this.ticksSinceReachingTarget;
		if (this.betterCopperGolems$closeTick < 0 && ticks >= this.betterCopperGolems$nextSlotTick) {
			ItemStack held = body.getMainHandItem().copy();
			SlotTaking.takeMore(container, held, maxCarried);
			body.setItemSlot(EquipmentSlot.MAINHAND, held);
			container.setChanged();
			if (SlotTaking.canTakeMore(container, held, maxCarried)) {
				this.betterCopperGolems$nextSlotTick = ticks + SlotTaking.SLOT_INTERVAL;
			} else {
				this.betterCopperGolems$closeTick = ticks + SlotTaking.CLOSE_DELAY;
			}
		}
		if (this.betterCopperGolems$closeTick >= 0 && ticks >= this.betterCopperGolems$closeTick) {
			this.betterCopperGolems$finish(target, body);
		} else {
			this.betterCopperGolems$interactAt(target, body, INTERACTION_TICK - 1);
		}
	}

	/**
	 * Once the golem holds an item, vanilla only accepts destinations as its target, so it would walk away from the copper
	 * chest after the first slot. While taking more slots, the copper chest stays the target as long as it's still there.
	 */
	@Inject(method = "hasValidTarget", at = @At("HEAD"), cancellable = true)
	private void betterCopperGolems$keepSourceWhileTaking(Level level, PathfinderMob body, CallbackInfoReturnable<Boolean> cir) {
		if (this.betterCopperGolems$taking) {
			cir.setReturnValue(this.target != null && this.target.blockEntity().equals(level.getBlockEntity(this.target.pos())));
		}
	}

	/** Whenever vanilla drops its target, the slot taking ends too. */
	@Inject(method = "stopTargetingCurrentTarget", at = @At("HEAD"))
	private void betterCopperGolems$stopTaking(PathfinderMob body, CallbackInfo ci) {
		this.betterCopperGolems$taking = false;
		this.betterCopperGolems$closeTick = -1;
	}

	/** Runs vanilla's per-tick interaction callback as if it were the given tick. */
	@Unique
	private void betterCopperGolems$interactAt(TransportItemsBetweenContainers.TransportItemTarget target, PathfinderMob body, int tick) {
		int real = this.ticksSinceReachingTarget;
		this.ticksSinceReachingTarget = tick;
		this.onTargetInteraction(target, body);
		this.ticksSinceReachingTarget = real;
	}

	/** Done taking: close the container and go find where the items belong, like vanilla after picking up. */
	@Unique
	private void betterCopperGolems$finish(TransportItemsBetweenContainers.TransportItemTarget target, PathfinderMob body) {
		this.betterCopperGolems$interactAt(target, body, INTERACTION_TICK);
		this.clearMemoriesAfterMatchingTargetFound(body);
		this.onStartTravelling(body);
	}

	/**
	 * Every interaction ends here (also when the golem panics or is leashed mid-way). Reset the slot taking, and close a
	 * shulker box the golem still has open: unlike chests and barrels, shulker boxes don't recheck their openers.
	 */
	@Inject(method = "onStartTravelling", at = @At("HEAD"))
	private void betterCopperGolems$reset(PathfinderMob body, CallbackInfo ci) {
		this.betterCopperGolems$taking = false;
		this.betterCopperGolems$closeTick = -1;
		if (body instanceof CopperGolem golem) {
			BlockPos open = ((CopperGolemAccessor) golem).betterCopperGolems$getOpenedChestPos();
			if (open != null && golem.level().getBlockEntity(open) instanceof ShulkerBoxBlockEntity shulkerBox) {
				shulkerBox.stopOpen(golem);
			}
		}
	}
}
