package me.skaffy.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.math.Quat;
import me.skaffy.mobends.math.SmoothVec3;
import me.skaffy.mobends.render.BendsPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class AvatarRendererMixin {
	@Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"))
	private void mobends$rootMotion(AvatarRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
		PlayerBendsData data = BendsTicker.get(state.id);
		if (data == null || !data.isPoseHandled()) {
			return;
		}

		float pixel = 0.9375F / 16.0F;
		float center = state.boundingBoxHeight / state.scale / 2.0F;

		// układ lokalny gracza: +Z do przodu, +Y w górę
		poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
		mobends$translate(poseStack, data.globalOffset, pixel);
		poseStack.translate(0.0F, center, 0.0F);
		mobends$rotate(poseStack, data.centerRotation.getSmooth());
		poseStack.translate(0.0F, -center, 0.0F);
		mobends$rotate(poseStack, data.renderRotation.getSmooth());
		mobends$translate(poseStack, data.localOffset, pixel);
		poseStack.rotate(Axis.YP.rotationDegrees(-180.0F));
	}

	/** Ręka w pierwszej osobie nie może zostać zgięta po animacji trzeciej osoby. */
	@Inject(method = "renderHand", at = @At("HEAD"))
	private void mobends$straightHand(CallbackInfo ci) {
		BendsPose.resetJoints((HumanoidModel<?>) ((AvatarRenderer<?>) (Object) this).getModel());
	}

	@Unique
	private static void mobends$translate(PoseStack poseStack, SmoothVec3 v, float pixel) {
		poseStack.translate(v.getX() * pixel, v.getY() * pixel, v.getZ() * pixel);
	}

	@Unique
	private static void mobends$rotate(PoseStack poseStack, Quat q) {
		poseStack.rotate(new Quaternionf(q.x, q.y, q.z, q.w));
	}
}
