package me.tdc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record DeathChestEntry(
		UUID owner,
		String ownerName,
		ResourceKey<Level> dimension,
		BlockPos pos,
		List<StoredStack> items
) {
	public static final Codec<DeathChestEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			UUIDUtil.CODEC.fieldOf("owner").forGetter(DeathChestEntry::owner),
			Codec.STRING.fieldOf("owner_name").forGetter(DeathChestEntry::ownerName),
			Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(DeathChestEntry::dimension),
			BlockPos.CODEC.fieldOf("pos").forGetter(DeathChestEntry::pos),
			StoredStack.CODEC.listOf().fieldOf("items").forGetter(DeathChestEntry::items)
	).apply(instance, DeathChestEntry::new));

	public GlobalPos globalPos() {
		return GlobalPos.of(dimension, pos);
	}

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.putUUID("owner", owner);
		tag.putString("owner_name", ownerName);
		tag.putString("dimension", dimension.location().toString());
		tag.putLong("pos", pos.asLong());

		ListTag itemTags = new ListTag();
		for (StoredStack item : items) {
			itemTags.add(item.save());
		}
		tag.put("items", itemTags);
		return tag;
	}

	public static DeathChestEntry load(CompoundTag tag) {
		ResourceLocation dimensionId = ResourceLocation.tryParse(tag.getString("dimension"));
		ResourceKey<Level> dimension = dimensionId == null
				? Level.OVERWORLD
				: ResourceKey.create(Registries.DIMENSION, dimensionId);

		List<StoredStack> loadedItems = new ArrayList<>();
		ListTag itemTags = tag.getList("items", 10);
		for (int i = 0; i < itemTags.size(); i++) {
			StoredStack item = StoredStack.load(itemTags.getCompound(i));
			if (!item.stack().isEmpty()) {
				loadedItems.add(item);
			}
		}

		return new DeathChestEntry(
				tag.getUUID("owner"),
				tag.getString("owner_name"),
				dimension,
				BlockPos.of(tag.getLong("pos")),
				List.copyOf(loadedItems)
		);
	}
}
