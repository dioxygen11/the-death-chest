package me.tdc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DeathChestData extends SavedData {
	private static final String ID = TheDeathChest.MOD_ID + "_death_chests";

	private final Map<GlobalPos, DeathChestEntry> entries = new LinkedHashMap<>();

	public DeathChestData() {
	}

	private DeathChestData(List<DeathChestEntry> loadedEntries) {
		for (DeathChestEntry entry : loadedEntries) {
			entries.put(entry.globalPos(), entry);
		}
	}

	public static DeathChestData get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(DeathChestData::load, DeathChestData::new, ID);
	}

	public static DeathChestData load(CompoundTag tag) {
		List<DeathChestEntry> loadedEntries = new ArrayList<>();
		ListTag entryTags = tag.getList("entries", 10);
		for (int i = 0; i < entryTags.size(); i++) {
			DeathChestEntry entry = DeathChestEntry.load(entryTags.getCompound(i));
			if (!entry.items().isEmpty()) {
				loadedEntries.add(entry);
			}
		}
		return new DeathChestData(loadedEntries);
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag entryTags = new ListTag();
		for (DeathChestEntry entry : entries.values()) {
			entryTags.add(entry.save());
		}
		tag.put("entries", entryTags);
		return tag;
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
