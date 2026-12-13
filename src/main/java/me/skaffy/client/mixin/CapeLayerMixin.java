package me.skaffy.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Wyłącza zwykłą pelerynę, gdy rysujemy zginaną. */
@Mixin(CapeLayer.class)
abstract class CapeLayerMixin {
	@Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At("HEAD"), cancellable = true)
	private void mobends$hide(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
		PlayerBendsData data = BendsTicker.get(state.id);
		if (data != null && data.isPoseHandled()) {
			ci.cancel();
		}
	}
}
