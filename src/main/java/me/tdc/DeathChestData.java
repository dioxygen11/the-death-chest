package me.tdc;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DeathChestData extends SavedData {
	private static final String ID = TheDeathChest.MOD_ID + "_death_chests";
	private static final Codec<DeathChestData> CODEC = DeathChestEntry.CODEC.listOf()
			.xmap(DeathChestData::new, data -> List.copyOf(data.entries.values()));
	private static final SavedDataType<DeathChestData> TYPE = new SavedDataType<>(
			ID,
			DeathChestData::new,
			CODEC,
			DataFixTypes.SAVED_DATA_COMMAND_STORAGE
	);

	private final Map<GlobalPos, DeathChestEntry> entries = new LinkedHashMap<>();

	public DeathChestData() {
	}

	private DeathChestData(List<DeathChestEntry> loadedEntries) {
		for (DeathChestEntry entry : loadedEntries) {
			entries.put(entry.globalPos(), entry);
		}
	}

	public static DeathChestData get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	public Collection<DeathChestEntry> entries() {
		return entries.values();
	}

	public DeathChestEntry get(ResourceKey<Level> dimension, BlockPos pos) {
		return entries.get(GlobalPos.of(dimension, pos));
	}

	public boolean contains(ResourceKey<Level> dimension, BlockPos pos) {
		return entries.containsKey(GlobalPos.of(dimension, pos));
	}

	public void put(DeathChestEntry entry) {
		entries.put(entry.globalPos(), entry);
		setDirty();
	}

	public void replace(DeathChestEntry oldEntry, DeathChestEntry newEntry) {
		entries.remove(oldEntry.globalPos());
		entries.put(newEntry.globalPos(), newEntry);
		setDirty();
	}

	public void remove(DeathChestEntry entry) {
		entries.remove(entry.globalPos());
		setDirty();
	}
}
