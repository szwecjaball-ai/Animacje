package me.skaffy.client.mixin;

import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.render.BendsPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Modele pancerza gracza (PlayerModel obsługuje osobny mixin). */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void mobends$poseArmor(HumanoidRenderState state, CallbackInfo ci) {
		if ((Object) this instanceof PlayerModel || !(state instanceof AvatarRenderState avatar)) {
			return;
		}

		PlayerBendsData data = BendsTicker.get(avatar.id);
		if (data != null && data.isPoseHandled()) {
			BendsPose.apply((HumanoidModel<?>) (Object) this, data);
		}
	}
}
