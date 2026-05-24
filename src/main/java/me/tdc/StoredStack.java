package me.tdc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

public record StoredStack(int slot, ItemStack stack) {
	public static final Codec<StoredStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.fieldOf("slot").forGetter(StoredStack::slot),
			ItemStack.CODEC.fieldOf("stack").forGetter(StoredStack::stack)
	).apply(instance, StoredStack::new));
}
