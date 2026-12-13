package me.skaffy.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.math.Quat;
import me.skaffy.mobends.render.BendsPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class PlayerModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void mobends$pose(AvatarRenderState state, CallbackInfo ci) {
		PlayerBendsData data = BendsTicker.get(state.id);
		if (data != null && data.isPoseHandled()) {
			BendsPose.apply((HumanoidModel<?>) (Object) this, data);
		}
	}

	/** Przedmiot w dłoni ma iść za przedramieniem. */
	@Inject(method = "translateToHand(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("TAIL"))
	private void mobends$hand(AvatarRenderState state, HumanoidArm arm, PoseStack poseStack, CallbackInfo ci) {
		PlayerBendsData data = BendsTicker.get(state.id);
		if (data == null || !data.isPoseHandled()) {
			return;
		}

		HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
		boolean right = arm == HumanoidArm.RIGHT;
		ModelPart limb = right ? model.rightArm : model.leftArm;
		String foreName = right ? "mobends_right_fore_arm" : "mobends_left_fore_arm";
		if (!limb.hasChild(foreName)) {
			return;
		}

		limb.getChild(foreName).translateAndRotate(poseStack);
		poseStack.translate(0.0F, -4.0F / 16.0F, -2.0F / 16.0F);

		Quat q = (right ? data.renderRightItemRotation : data.renderLeftItemRotation).getSmooth();
		poseStack.translate(0.0F, 9.0F / 16.0F, 0.0F);
		poseStack.rotate(new Quaternionf(q.x, q.y, q.z, q.w));
		poseStack.translate(0.0F, -9.0F / 16.0F, 0.0F);
	}
}
