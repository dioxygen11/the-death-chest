package me.tdc.mixin;

import me.tdc.DeathChestManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(BlockBehaviour.class)
public class BlockBehaviourExplosionMixin {
	@Inject(method = "onExplosionHit", at = @At("HEAD"), cancellable = true)
	private void theDeathChest$ignoreExplosion(
			BlockState state,
			ServerLevel level,
			BlockPos pos,
			Explosion explosion,
			BiConsumer<ItemStack, BlockPos> dropConsumer,
			CallbackInfo ci
	) {
		if (DeathChestManager.isDeathChest(level, pos)) {
			ci.cancel();
		}
	}
}
