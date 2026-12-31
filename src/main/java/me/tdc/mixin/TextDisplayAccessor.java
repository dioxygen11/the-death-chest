package me.tdc.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.TextDisplay.class)
public interface TextDisplayAccessor {
	@Invoker("setText")
	void tdc$setText(Component text);

	@Invoker("setLineWidth")
	void tdc$setLineWidth(int lineWidth);

	@Invoker("setBackgroundColor")
	void tdc$setBackgroundColor(int backgroundColor);

	@Invoker("setFlags")
	void tdc$setFlags(byte flags);
}
