package me.tdc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import me.tdc.mixin.BlockDisplayAccessor;
import me.tdc.mixin.DisplayAccessor;
import me.tdc.mixin.TextDisplayAccessor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.util.Brightness;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class DeathChestManager {
	private static final int AIR_SEARCH_RADIUS = 6;
	private static final int AIR_SEARCH_DOWN = 2;
	private static final int AIR_SEARCH_UP = 4;
	private static final int REPLACE_SEARCH_RADIUS = 6;
	private static final double HOLOGRAM_RANGE = 5.0D;
	private static final double HOLOGRAM_RANGE_SQR = HOLOGRAM_RANGE * HOLOGRAM_RANGE;
	private static final float HOLOGRAM_VIEW_RANGE = (float) (HOLOGRAM_RANGE / 64.0D);
	private static final double GLOW_RANGE = 10.0D;
	private static final double GLOW_RANGE_SQR = GLOW_RANGE * GLOW_RANGE;
	private static final float GLOW_VIEW_RANGE = (float) (GLOW_RANGE / 64.0D);
	private static final double HOLOGRAM_Y_OFFSET = 1.55D;
	private static final int HOLOGRAM_LINE_WIDTH = 160;
	private static final String HOLOGRAM_TAG = TheDeathChest.MOD_ID + ".hologram";
	private static final Map<GlobalPos, Display.TextDisplay> HOLOGRAMS = new ConcurrentHashMap<>();
	private static final Map<GlobalPos, OwnerGlow> OWNER_GLOWS = new ConcurrentHashMap<>();

	private DeathChestManager() {
	}

	public static void createDeathChest(ServerPlayer player, ServerLevel level) {
		Inventory inventory = player.getInventory();
		List<StoredStack> storedStacks = new ArrayList<>();

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (!stack.isEmpty()) {
				storedStacks.add(new StoredStack(slot, stack.copy()));
			}
		}

		if (storedStacks.isEmpty()) {
			return;
		}

		DeathChestData data = DeathChestData.get(level.getServer());
		BlockPos pos = findPlacement(level, clampToWorld(level, player.blockPosition()), data);
		DeathChestEntry entry = new DeathChestEntry(
				player.getUUID(),
				player.getScoreboardName(),
				level.dimension(),
				pos.immutable(),
				List.copyOf(storedStacks)
		);

		data.put(entry);
		placeBarrel(level, pos);

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			inventory.setItem(slot, ItemStack.EMPTY);
		}
		inventory.setChanged();
		player.containerMenu.broadcastChanges();
		saveDeathChestData(level.getServer());
	}

	public static InteractionResult useBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}

		return interact(serverPlayer, serverLevel, hitResult.getBlockPos());
	}

	public static InteractionResult attackBlock(Player player, Level level, InteractionHand hand, BlockPos pos, net.minecraft.core.Direction direction) {
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}

		return interact(serverPlayer, serverLevel, pos);
	}

	public static boolean beforeBlockBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return true;
		}

		DeathChestData data = DeathChestData.get(serverLevel.getServer());
		return data.get(serverLevel.dimension(), pos) == null;
	}

	public static void repairDeathChests(MinecraftServer server) {
		DeathChestData data = DeathChestData.get(server);
		Set<GlobalPos> activeEntries = new HashSet<>();
		for (DeathChestEntry entry : List.copyOf(data.entries())) {
			activeEntries.add(entry.globalPos());
			ServerLevel level = server.getLevel(entry.dimension());
			if (level == null) {
				removeHologram(entry.globalPos());
				removeOwnerGlow(server, entry.globalPos());
				continue;
			}

			if (!level.isInWorldBounds(entry.pos())) {
				entry = relocateOutOfBoundsEntry(level, data, entry);
				activeEntries.add(entry.globalPos());
			}

			if (!level.isLoaded(entry.pos())) {
				removeHologram(entry.globalPos());
				removeOwnerGlow(server, entry.globalPos());
				continue;
			}

			BlockState state = level.getBlockState(entry.pos());
			if (!state.is(Blocks.BARREL)) {
				placeBarrel(level, entry.pos());
			} else {
				clearBackingContainer(level, entry.pos());
			}
			updateHologram(level, entry);
			updateOwnerGlow(level, entry);
		}
		removeStaleHolograms(activeEntries);
		removeStaleOwnerGlows(server, activeEntries);
	}

	public static boolean isDeathChest(ServerLevel level, BlockPos pos) {
		DeathChestData data = DeathChestData.get(level.getServer());
		return data.get(level.dimension(), pos) != null;
	}

	public static boolean isHologram(Entity entity) {
		return entity.getTags().contains(HOLOGRAM_TAG);
	}

	public static void removeAllHolograms(MinecraftServer server) {
		for (GlobalPos globalPos : List.copyOf(HOLOGRAMS.keySet())) {
			removeHologram(globalPos);
		}
		for (GlobalPos globalPos : List.copyOf(OWNER_GLOWS.keySet())) {
			removeOwnerGlow(server, globalPos);
		}
	}

	private static InteractionResult interact(ServerPlayer player, ServerLevel level, BlockPos pos) {
		DeathChestData data = DeathChestData.get(level.getServer());
		DeathChestEntry entry = data.get(level.dimension(), pos);
		if (entry == null) {
			return InteractionResult.PASS;
		}

		if (!entry.owner().equals(player.getUUID())) {
			player.displayClientMessage(Component.literal("This death chest is locked."), true);
			return InteractionResult.FAIL;
		}

		restoreItems(player, entry);
		removeHologram(entry.globalPos());
		removeOwnerGlow(level.getServer(), entry.globalPos());
		data.remove(entry);
		level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
		saveDeathChestData(level.getServer());
		player.displayClientMessage(Component.literal("Death chest restored."), true);
		return InteractionResult.SUCCESS;
	}

	private static void restoreItems(ServerPlayer player, DeathChestEntry entry) {
		Inventory inventory = player.getInventory();

		for (StoredStack storedStack : entry.items()) {
			ItemStack stored = storedStack.stack().copy();
			int slot = storedStack.slot();

			if (slot < 0 || slot >= inventory.getContainerSize()) {
				player.drop(stored, true, false);
				continue;
			}

			ItemStack current = inventory.getItem(slot);
			if (!current.isEmpty()) {
				player.drop(current.copy(), true, false);
			}
			inventory.setItem(slot, stored);
		}

		inventory.setChanged();
		player.containerMenu.broadcastChanges();
	}

	private static BlockPos findPlacement(ServerLevel level, BlockPos origin, DeathChestData data) {
		origin = clampToWorld(level, origin);
		BlockPos airPos = findAirPlacement(level, origin, data);
		if (airPos != null) {
			return airPos;
		}

		BlockPos replacePos = findReplacePlacement(level, origin, data);
		return replacePos != null ? replacePos : clampToWorld(level, origin).immutable();
	}

	private static DeathChestEntry relocateOutOfBoundsEntry(ServerLevel level, DeathChestData data, DeathChestEntry entry) {
		BlockPos safeOrigin = clampToWorld(level, entry.pos());
		BlockPos safePos = findPlacement(level, safeOrigin, data);
		DeathChestEntry relocated = new DeathChestEntry(
				entry.owner(),
				entry.ownerName(),
				entry.dimension(),
				safePos.immutable(),
				entry.items()
		);

		removeHologram(entry.globalPos());
		removeOwnerGlow(level.getServer(), entry.globalPos());
		data.replace(entry, relocated);
		saveDeathChestData(level.getServer());
		TheDeathChest.LOGGER.warn(
				"Relocated out-of-bounds death chest for {} from {} to {} in {}",
				entry.ownerName(),
				entry.pos(),
				safePos,
				entry.dimension().location()
		);
		return relocated;
	}

	private static BlockPos clampToWorld(ServerLevel level, BlockPos pos) {
		int minY = level.getMinBuildHeight();
		int maxY = level.getMaxBuildHeight() - 1;
		int y = pos.getY();
		if (y < minY) {
			y = Math.min(minY + 1, maxY);
		} else if (y > maxY) {
			y = maxY;
		}
		return new BlockPos(pos.getX(), y, pos.getZ());
	}

	private static void saveDeathChestData(MinecraftServer server) {
		server.overworld().getDataStorage().save();
	}

	private static BlockPos findAirPlacement(ServerLevel level, BlockPos origin, DeathChestData data) {
		for (int radius = 0; radius <= AIR_SEARCH_RADIUS; radius++) {
			BlockPos sameY = findAirPlacementAtY(level, origin, data, radius, 0);
			if (sameY != null) {
				return sameY;
			}

			for (int y = 1; y <= AIR_SEARCH_UP; y++) {
				BlockPos above = findAirPlacementAtY(level, origin, data, radius, y);
				if (above != null) {
					return above;
				}
			}

			for (int y = -1; y >= -AIR_SEARCH_DOWN; y--) {
				BlockPos below = findAirPlacementAtY(level, origin, data, radius, y);
				if (below != null) {
					return below;
				}
			}
		}

		return null;
	}

	private static BlockPos findAirPlacementAtY(ServerLevel level, BlockPos origin, DeathChestData data, int radius, int y) {
		for (int x = -radius; x <= radius; x++) {
			for (int z = -radius; z <= radius; z++) {
				if (Math.max(Math.abs(x), Math.abs(z)) != radius) {
					continue;
				}

				BlockPos candidate = origin.offset(x, y, z);
				if (canUseAir(level, candidate, data)) {
					return candidate.immutable();
				}
			}
		}

		return null;
	}

	private static BlockPos findReplacePlacement(ServerLevel level, BlockPos origin, DeathChestData data) {
		if (canReplace(level, origin, data)) {
			return origin.immutable();
		}

		for (int radius = 1; radius <= REPLACE_SEARCH_RADIUS; radius++) {
			for (int y = 0; y <= AIR_SEARCH_UP; y++) {
				for (int x = -radius; x <= radius; x++) {
					for (int z = -radius; z <= radius; z++) {
						if (Math.max(Math.abs(x), Math.abs(z)) != radius) {
							continue;
						}

						BlockPos candidate = origin.offset(x, y, z);
						if (canReplace(level, candidate, data)) {
							return candidate.immutable();
						}
					}
				}
			}

			for (int y = -1; y >= -AIR_SEARCH_DOWN; y--) {
				for (int x = -radius; x <= radius; x++) {
					for (int z = -radius; z <= radius; z++) {
						if (Math.max(Math.abs(x), Math.abs(z)) != radius) {
							continue;
						}

						BlockPos candidate = origin.offset(x, y, z);
						if (canReplace(level, candidate, data)) {
							return candidate.immutable();
						}
					}
				}
			}
		}

		return null;
	}

	private static boolean canUseAir(ServerLevel level, BlockPos pos, DeathChestData data) {
		return level.isInWorldBounds(pos)
				&& !data.contains(level.dimension(), pos)
				&& level.getBlockState(pos).isAir();
	}

	private static boolean canReplace(ServerLevel level, BlockPos pos, DeathChestData data) {
		return level.isInWorldBounds(pos)
				&& !data.contains(level.dimension(), pos);
	}

	private static void placeBarrel(ServerLevel level, BlockPos pos) {
		level.setBlockAndUpdate(pos, Blocks.BARREL.defaultBlockState());
		clearBackingContainer(level, pos);
	}

	private static void clearBackingContainer(ServerLevel level, BlockPos pos) {
		if (level.getBlockEntity(pos) instanceof Container container) {
			container.clearContent();
			container.setChanged();
		}
	}

	private static void updateHologram(ServerLevel level, DeathChestEntry entry) {
		if (!hasNearbyPlayer(level, entry.pos())) {
			removeHologram(entry.globalPos());
			return;
		}

		Display.TextDisplay hologram = HOLOGRAMS.get(entry.globalPos());
		if (hologram == null || hologram.isRemoved() || hologram.level() != level) {
			hologram = EntityType.TEXT_DISPLAY.create(level);
			if (hologram == null) {
				return;
			}

			configureHologram(hologram, entry);
			hologram.addTag(HOLOGRAM_TAG);
			level.addFreshEntity(hologram);
			HOLOGRAMS.put(entry.globalPos(), hologram);
		}

		moveHologram(hologram, entry.pos());
	}

	private static boolean hasNearbyPlayer(ServerLevel level, BlockPos pos) {
		double x = pos.getX() + 0.5D;
		double y = pos.getY() + HOLOGRAM_Y_OFFSET;
		double z = pos.getZ() + 0.5D;
		return !level.getPlayers(player -> player.distanceToSqr(x, y, z) <= HOLOGRAM_RANGE_SQR).isEmpty();
	}

	private static void configureHologram(Display.TextDisplay hologram, DeathChestEntry entry) {
		TextDisplayAccessor textDisplay = (TextDisplayAccessor) hologram;
		DisplayAccessor display = (DisplayAccessor) hologram;
		textDisplay.tdc$setText(Component.literal(entry.ownerName()));
		display.tdc$setBillboardConstraints(Display.BillboardConstraints.CENTER);
		display.tdc$setBrightnessOverride(Brightness.FULL_BRIGHT);
		display.tdc$setViewRange(HOLOGRAM_VIEW_RANGE);
		display.tdc$setShadowRadius(0.0F);
		display.tdc$setShadowStrength(0.0F);
		textDisplay.tdc$setLineWidth(HOLOGRAM_LINE_WIDTH);
		textDisplay.tdc$setBackgroundColor(0x60000000);
		textDisplay.tdc$setFlags(Display.TextDisplay.FLAG_SHADOW);
		hologram.setNoGravity(true);
		moveHologram(hologram, entry.pos());
	}

	private static void moveHologram(Display.TextDisplay hologram, BlockPos pos) {
		hologram.setPos(pos.getX() + 0.5D, pos.getY() + HOLOGRAM_Y_OFFSET, pos.getZ() + 0.5D);
	}

	private static void removeHologram(GlobalPos globalPos) {
		Display.TextDisplay hologram = HOLOGRAMS.remove(globalPos);
		if (hologram != null && !hologram.isRemoved()) {
			hologram.discard();
		}
	}

	private static void removeStaleHolograms(Set<GlobalPos> activeEntries) {
		for (GlobalPos globalPos : List.copyOf(HOLOGRAMS.keySet())) {
			if (!activeEntries.contains(globalPos)) {
				removeHologram(globalPos);
			}
		}
	}

	private static void updateOwnerGlow(ServerLevel level, DeathChestEntry entry) {
		ServerPlayer owner = findOwner(level, entry);
		if (owner == null || owner.distanceToSqr(entry.pos().getX() + 0.5D, entry.pos().getY() + 0.5D, entry.pos().getZ() + 0.5D) > GLOW_RANGE_SQR) {
			removeOwnerGlow(level.getServer(), entry.globalPos());
			return;
		}

		OwnerGlow ownerGlow = OWNER_GLOWS.get(entry.globalPos());
		Display.BlockDisplay glow = ownerGlow == null ? null : ownerGlow.entity();
		if (ownerGlow != null && !ownerGlow.viewer().equals(owner.getUUID())) {
			removeOwnerGlow(level.getServer(), entry.globalPos());
			glow = null;
		}

		if (glow == null || glow.isRemoved() || glow.level() != level) {
			glow = EntityType.BLOCK_DISPLAY.create(level);
			if (glow == null) {
				return;
			}

			configureOwnerGlow(glow, entry.pos());
			OWNER_GLOWS.put(entry.globalPos(), new OwnerGlow(glow, owner.getUUID()));
			sendOwnerGlow(owner, glow, entry.pos());
		} else {
			moveOwnerGlow(glow, entry.pos());
		}
	}

	private static ServerPlayer findOwner(ServerLevel level, DeathChestEntry entry) {
		List<ServerPlayer> owners = level.getPlayers(player -> player.getUUID().equals(entry.owner()));
		return owners.isEmpty() ? null : owners.get(0);
	}

	private static void configureOwnerGlow(Display.BlockDisplay glow, BlockPos pos) {
		BlockDisplayAccessor blockDisplay = (BlockDisplayAccessor) glow;
		DisplayAccessor display = (DisplayAccessor) glow;
		blockDisplay.tdc$setBlockState(Blocks.BARREL.defaultBlockState());
		display.tdc$setBrightnessOverride(Brightness.FULL_BRIGHT);
		display.tdc$setViewRange(GLOW_VIEW_RANGE);
		display.tdc$setShadowRadius(0.0F);
		display.tdc$setShadowStrength(0.0F);
		glow.setGlowingTag(true);
		glow.setInvisible(true);
		glow.setNoGravity(true);
		moveOwnerGlow(glow, pos);
	}

	private static void moveOwnerGlow(Display.BlockDisplay glow, BlockPos pos) {
		glow.setPos(pos.getX(), pos.getY(), pos.getZ());
	}

	private static void sendOwnerGlow(ServerPlayer owner, Display.BlockDisplay glow, BlockPos pos) {
		owner.connection.send(new ClientboundAddEntityPacket(glow, 0, pos));
		List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> data = glow.getEntityData().getNonDefaultValues();
		if (data != null && !data.isEmpty()) {
			owner.connection.send(new ClientboundSetEntityDataPacket(glow.getId(), data));
		}
	}

	private static void removeOwnerGlow(MinecraftServer server, GlobalPos globalPos) {
		OwnerGlow ownerGlow = OWNER_GLOWS.remove(globalPos);
		if (ownerGlow == null) {
			return;
		}

		ServerPlayer viewer = server.getPlayerList().getPlayer(ownerGlow.viewer());
		if (viewer != null) {
			viewer.connection.send(new ClientboundRemoveEntitiesPacket(ownerGlow.entity().getId()));
		}
		ownerGlow.entity().discard();
	}

	private static void removeStaleOwnerGlows(MinecraftServer server, Set<GlobalPos> activeEntries) {
		for (GlobalPos globalPos : List.copyOf(OWNER_GLOWS.keySet())) {
			if (!activeEntries.contains(globalPos)) {
				removeOwnerGlow(server, globalPos);
			}
		}
	}

	private record OwnerGlow(Display.BlockDisplay entity, java.util.UUID viewer) {
	}
}
