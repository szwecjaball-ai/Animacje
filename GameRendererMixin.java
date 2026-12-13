package me.skaffy.client.mixin;

import me.skaffy.mobends.anim.BendsTicker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Inject(method = "extract", at = @At("HEAD"))
	private void mobends$frame(CallbackInfo ci) {
		BendsTicker.onRenderFrame(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
	}
}
