package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class WalkBit extends AnimBit {
   private static final float PI = (float) Math.PI;
   private static final float KNEEL_DURATION = 0.15F;

   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      data.globalOffset.slideToZero(0.3F);
      data.centerRotation.setSmoothness(0.3F).orientZero();
      data.renderRotation.setSmoothness(0.3F).orientZero();
      data.renderRightItemRotation.setSmoothness(0.3F).orientZero();
      data.renderLeftItemRotation.setSmoothness(0.3F).orientZero();
      float limbSwing = data.limbSwing * 0.6662F;
      float armSwingAmount = data.limbSwingAmount * 0.5F / (float) Math.PI * 180.0F;
      data.rightArm.rotation.setSmoothness(0.8F).orientX(Mth.cos(limbSwing + (float) Math.PI) * armSwingAmount).rotateZ(5.0F);
      data.leftArm.rotation.setSmoothness(0.8F).orientX(Mth.cos(limbSwing) * armSwingAmount).rotateZ(-5.0F);
      float legSwingAmount = 0.7F * data.limbSwingAmount / (float) Math.PI * 180.0F;
      data.rightLeg.rotation.setSmoothness(1.0F).orientX(-5.0F + Mth.cos(limbSwing) * legSwingAmount).rotateZ(2.0F);
      data.leftLeg.rotation.setSmoothness(1.0F).orientX(-5.0F + Mth.cos(limbSwing + (float) Math.PI) * legSwingAmount).rotateZ(-2.0F);
      float var = limbSwing / (float) Math.PI % 2.0F;
      data.leftForeLeg.rotation.setSmoothness(0.5F).orientX(var > 1.0F ? 45.0F : 0.0F);
      data.rightForeLeg.rotation.setSmoothness(0.5F).orientX(var > 1.0F ? 0.0F : 45.0F);
      data.leftForeArm.rotation.setSmoothness(0.8F).orientX(Mth.cos(limbSwing + (float) (Math.PI / 2)) * -10.0F - 10.0F);
      data.rightForeArm.rotation.setSmoothness(0.8F).orientX(Mth.cos(limbSwing) * -10.0F - 10.0F);
      float bodyRotationY = Mth.cos(limbSwing) * -20.0F;
      float bodyRotationX = Mth.cos(limbSwing * 2.0F) * 5.0F + 3.0F;
      float lean = Math.clamp(data.headYaw * 0.1F, -10.0F, 10.0F);
      data.body.rotation.setSmoothness(0.5F).orientY(bodyRotationY).rotateX(bodyRotationX).rotateZ(-lean);
      data.head.rotation.setSmoothness(0.5F).orientX(data.headPitch - bodyRotationX).rotateY(data.headYaw - bodyRotationY);
      data.globalOffset.slideY(Mth.cos(limbSwing * 2.0F) * 0.6F);
      float touchdown = Math.min(data.getTicksAfterTouchdown() * 0.15F, 1.0F);
      if (touchdown < 1.0F) {
         data.body.rotation.setSmoothness(1.0F);
         data.body.rotation.orient(20.0F * (1.0F - touchdown), 1.0F, 0.0F, 0.0F);
         data.globalOffset.setY((float)(-Math.sin(touchdown * Math.PI)) * 2.0F);
      }

      if (data.getTicksAfterAttack() < 10.0F) {
         data.head.rotation.setSmoothness(0.5F).orientX(data.headPitch).rotateY(data.headYaw);
      }
   }
}
