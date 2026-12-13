package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class SprintBit extends AnimBit {
   private static final float PI = (float) Math.PI;

   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      data.globalOffset.slideToZero(0.1F);
      data.centerRotation.setSmoothness(0.3F).orientZero();
      data.renderRotation.setSmoothness(0.3F).orientZero();
      data.renderRightItemRotation.setSmoothness(0.3F).orientZero();
      data.renderLeftItemRotation.setSmoothness(0.3F).orientZero();
      float headPitch = data.headPitch;
      float headYaw = data.headYaw;
      float limbSwing = data.limbSwing * 0.6662F * 0.8F;
      float armSwingAmount = data.limbSwingAmount / (float) Math.PI * 180.0F * 1.1F;
      data.rightArm.rotation.setSmoothness(0.8F).orientX(Mth.cos(limbSwing + (float) Math.PI) * armSwingAmount).rotateZ(5.0F);
      data.leftArm.rotation.setSmoothness(0.8F).orientX(Mth.cos(limbSwing) * armSwingAmount).rotateZ(-5.0F);
      float legSwingAmount = 1.26F * data.limbSwingAmount / (float) Math.PI * 180.0F;
      data.rightLeg.rotation.setSmoothness(1.0F).orientX(-5.0F + Mth.cos(limbSwing) * legSwingAmount).rotateZ(2.0F);
      data.leftLeg.rotation.setSmoothness(1.0F).orientX(-5.0F + Mth.cos(limbSwing + (float) Math.PI) * legSwingAmount).rotateZ(-2.0F);
      float foreLegSwingAmount = 0.7F * data.limbSwingAmount / (float) Math.PI * 180.0F;
      float var = limbSwing / (float) Math.PI % 2.0F;
      data.leftForeLeg.rotation.setSmoothness(0.7F).orientX(40.0F + Mth.cos(limbSwing + 1.8F) * foreLegSwingAmount);
      data.rightForeLeg.rotation.setSmoothness(0.7F).orientX(40.0F + Mth.cos(limbSwing + (float) Math.PI + 1.8F) * foreLegSwingAmount);
      data.leftForeArm.rotation.setSmoothness(0.3F).orientX(var > 1.0F ? -10.0F : -45.0F);
      data.rightForeArm.rotation.setSmoothness(0.3F).orientX(var > 1.0F ? -45.0F : -10.0F);
      float bodyRotationY = Mth.cos(limbSwing) * -40.0F;
      float bodyRotationX = Mth.cos(limbSwing * 2.0F) * 10.0F + 10.0F;
      float lean = Math.clamp(headYaw * 0.3F, -10.0F, 10.0F);
      data.body.rotation.setSmoothness(0.8F).orientY(bodyRotationY).rotateX(bodyRotationX).rotateZ(-lean);
      data.head.rotation.setSmoothness(0.5F).orientX(headPitch - bodyRotationX).rotateY(headYaw - bodyRotationY);
      data.globalOffset.slideY(Mth.cos(limbSwing * 2.0F + 0.6F) * 1.5F, 0.9F);
      if (data.getTicksAfterAttack() < 10.0F) {
         data.head.rotation.setSmoothness(0.5F).orientX(headPitch).rotateY(headYaw);
      }
   }
}
