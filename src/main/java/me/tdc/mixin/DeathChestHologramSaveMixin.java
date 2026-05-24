package me.tdc.mixin;

import me.tdc.DeathChestManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class DeathChestHologramSaveMixin {
	@Inject(method = "save", at = @At("HEAD"), cancellable = true)
	private void theDeathChest$skipHologramSave(ValueOutput output, CallbackInfoReturnable<Boolean> cir) {
		if (DeathChestManager.isHologram((Entity) (Object) this)) {
			cir.setReturnValue(false);
		}
	}
}
