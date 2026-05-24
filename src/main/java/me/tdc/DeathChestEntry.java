package me.tdc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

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
}
