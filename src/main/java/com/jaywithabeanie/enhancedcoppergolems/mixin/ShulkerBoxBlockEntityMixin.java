package com.jaywithabeanie.enhancedcoppergolems.mixin;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Shulker boxes don't track who has them open (they only count), so vanilla's copper golem code, which closes a
 * container only when the golem is in its list of openers, would leave a shulker box open forever. List the copper
 * golems that have this box open.
 */
@Mixin(ShulkerBoxBlockEntity.class)
public abstract class ShulkerBoxBlockEntityMixin extends BlockEntity {
	private ShulkerBoxBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public List<ContainerUser> getEntitiesWithContainerOpen() {
		if (this.level == null) {
			return List.of();
		}
		BlockPos pos = this.getBlockPos();
		return List.copyOf(this.level.getEntitiesOfClass(CopperGolem.class, new AABB(pos).inflate(5.0),
			golem -> pos.equals(((CopperGolemAccessor) golem).enhancedCopperGolems$getOpenedChestPos())));
	}
}
