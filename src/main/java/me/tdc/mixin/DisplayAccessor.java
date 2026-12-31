package me.tdc.mixin;

import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.class)
public interface DisplayAccessor {
	@Invoker("setBillboardConstraints")
	void tdc$setBillboardConstraints(Display.BillboardConstraints constraints);

	@Invoker("setBrightnessOverride")
	void tdc$setBrightnessOverride(Brightness brightness);

	@Invoker("setViewRange")
	void tdc$setViewRange(float viewRange);

	@Invoker("setShadowRadius")
	void tdc$setShadowRadius(float shadowRadius);

	@Invoker("setShadowStrength")
	void tdc$setShadowStrength(float shadowStrength);
}
