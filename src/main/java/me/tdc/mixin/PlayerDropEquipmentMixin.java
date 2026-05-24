package me.tdc.mixin;

import me.tdc.DeathChestManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerDropEquipmentMixin {
	@Inject(method = "dropEquipment", at = @At("HEAD"), cancellable = true)
	private void theDeathChest$captureDrops(ServerLevel level, CallbackInfo ci) {
		Player player = (Player) (Object) this;
		if (player instanceof ServerPlayer serverPlayer && !level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			DeathChestManager.createDeathChest(serverPlayer, level);
			ci.cancel();
		}
	}
}
