package me.tdc.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import me.tdc.DeathChestManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
public class BlockBehaviourExplosionMixin {
	@Shadow
	private Level level;

	@Shadow
	private ObjectArrayList<BlockPos> toBlow;

	@Inject(method = "finalizeExplosion", at = @At("HEAD"))
	private void theDeathChest$ignoreExplosion(boolean spawnParticles, CallbackInfo ci) {
		if (level instanceof ServerLevel serverLevel) {
			toBlow.removeIf(pos -> DeathChestManager.isDeathChest(serverLevel, pos));
		}
	}
}
