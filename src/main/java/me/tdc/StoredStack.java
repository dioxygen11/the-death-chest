package me.tdc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public record StoredStack(int slot, ItemStack stack) {
	public static final Codec<StoredStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.fieldOf("slot").forGetter(StoredStack::slot),
			ItemStack.CODEC.fieldOf("stack").forGetter(StoredStack::stack)
	).apply(instance, StoredStack::new));

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.putInt("slot", slot);
		tag.put("stack", stack.save(new CompoundTag()));
		return tag;
	}

	public static StoredStack load(CompoundTag tag) {
		return new StoredStack(tag.getInt("slot"), ItemStack.of(tag.getCompound("stack")));
	}
}
