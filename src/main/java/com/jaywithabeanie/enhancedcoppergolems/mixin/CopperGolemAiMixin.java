package com.jaywithabeanie.enhancedcoppergolems.mixin;

import com.jaywithabeanie.enhancedcoppergolems.EnhancedCopperGolems;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.animal.golem.CopperGolemAi;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CopperGolemAi.class)
public abstract class CopperGolemAiMixin {
	/** Golems put items into every container in the destinations tag, not only chests and trapped chests. */
	@ModifyArg(
		method = "initIdleActivity",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers;<init>(FLjava/util/function/Predicate;Ljava/util/function/Predicate;IILjava/util/Map;Ljava/util/function/Consumer;Ljava/util/function/Predicate;)V"),
		index = 2
	)
	private static Predicate<BlockState> enhancedCopperGolems$destinations(Predicate<BlockState> vanilla) {
		return state -> state.is(EnhancedCopperGolems.DESTINATIONS);
	}

	/** Wait in line for any container someone has open, like vanilla does for chests. */
	@Inject(method = "shouldQueueForTarget", at = @At("RETURN"), cancellable = true)
	private static void enhancedCopperGolems$queueForAnyContainer(
		CallbackInfoReturnable<Predicate<TransportItemsBetweenContainers.TransportItemTarget>> cir
	) {
		cir.setReturnValue(target -> target.blockEntity() instanceof Container container
			&& !container.getEntitiesWithContainerOpen().isEmpty());
	}
}
