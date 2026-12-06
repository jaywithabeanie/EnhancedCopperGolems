package com.jaywithabeanie.enhancedcoppergolems.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CopperGolem.class)
public interface CopperGolemAccessor {
	/** The container the golem has open right now, or null. */
	@Accessor("openedChestPos")
	@Nullable BlockPos enhancedCopperGolems$getOpenedChestPos();
}
