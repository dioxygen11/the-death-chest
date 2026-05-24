package me.tdc;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheDeathChest implements ModInitializer {
	public static final String MOD_ID = "the-death-chest";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		UseBlockCallback.EVENT.register(DeathChestManager::useBlock);
		AttackBlockCallback.EVENT.register(DeathChestManager::attackBlock);
		PlayerBlockBreakEvents.BEFORE.register(DeathChestManager::beforeBlockBreak);
		ServerTickEvents.END_SERVER_TICK.register(DeathChestManager::repairDeathChests);
		ServerLifecycleEvents.SERVER_STOPPING.register(DeathChestManager::removeAllHolograms);

		LOGGER.info("The Death Chest is guarding player drops.");
	}
}
