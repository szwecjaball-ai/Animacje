package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class JumpBit extends AnimBit {
   private static final float PI = (float) Math.PI;

   @Override
   public void onPlay(PlayerBendsData data) {
      data.renderRotation.identity();
      data.centerRotation.identity();
      data.body.rotation.orientInstantX(20.0F);
      data.rightLeg.rotation.orientInstantX(0.0F);
      data.leftLeg.rotation.orientInstantX(0.0F);
      data.rightForeLeg.rotation.orientInstantX(0.0F);
      data.leftForeLeg.rotation.orientInstantX(0.0F);
      data.rightArm.rotation.orientInstantZ(2.0F);
      data.leftArm.rotation.orientInstantZ(-2.0F);
      data.rightForeArm.rotation.orientInstantX(-20.0F);
      data.leftForeArm.rotation.orientInstantX(-20.0F);
   }

   @Override
   public void perform(PlayerBendsData data) {
      if (data.getPrevMotionY() < 0.0 && data.getMotionY() > 0.0) {
         this.onPlay(data);
      }

      data.globalOffset.slideToZero(0.3F);
      data.renderRotation.setSmoothness(0.3F).orientZero();
      data.centerRotation.setSmoothness(0.7F).orientZero();
      data.renderRightItemRotation.setSmoothness(0.3F).orientZero();
      data.renderLeftItemRotation.setSmoothness(0.3F).orientZero();
      float bodyRotationX = Math.max(1.0F - data.getTicksInAir() * 0.1F, 0.0F);
      data.body.rotation.setSmoothness(0.2F).orientX(bodyRotationX);
      data.rightArm.rotation.setSmoothness(0.05F).orientZ(45.0F);
      data.leftArm.rotation.setSmoothness(0.05F).orientZ(-45.0F);
      data.rightForeArm.rotation.setSmoothness(0.3F).orientX(0.0F);
      data.leftForeArm.rotation.setSmoothness(0.3F).orientX(0.0F);
      data.head.rotation.orientX(data.headPitch - bodyRotationX).rotateY(data.headYaw);
      if (!data.isStillHorizontally()) {
         float limbSwing = data.limbSwing * 0.6662F;
         float limbSwingAmount = 0.7F * data.limbSwingAmount / (float) Math.PI * 180.0F;
         data.rightLeg.rotation.setSmoothness(1.0F).orientX(-5.0F + Mth.cos(limbSwing) * limbSwingAmount);
         data.leftLeg.rotation.setSmoothness(1.0F).orientX(-5.0F + Mth.cos(limbSwing + (float) Math.PI) * limbSwingAmount);
         float limbSwingVar = limbSwing / (float) Math.PI % 2.0F;
         data.leftForeLeg.rotation.setSmoothness(0.3F).orientX(limbSwingVar > 1.0F ? 45.0F : 0.0F);
         data.rightForeLeg.rotation.setSmoothness(0.3F).orientX(limbSwingVar > 1.0F ? 0.0F : 45.0F);
         data.leftForeArm.rotation.setSmoothness(0.3F).orientX((Mth.cos(limbSwing + (float) (Math.PI / 2)) / 2.0F + 0.5F) * -20.0F);
         data.rightForeArm.rotation.setSmoothness(0.3F).orientX((Mth.cos(limbSwing) / 2.0F + 0.5F) * -20.0F);
      } else {
         data.rightLeg.rotation.setSmoothness(0.1F).orientZ(10.0F);
         data.rightLeg.rotation.setSmoothness(0.3F).rotateX(-45.0F);
         data.leftLeg.rotation.setSmoothness(0.1F).orientZ(-10.0F);
         data.leftLeg.rotation.setSmoothness(0.3F).rotateX(-17.0F);
         data.rightForeLeg.rotation.setSmoothness(0.3F).orientX(70.0F);
         data.leftForeLeg.rotation.setSmoothness(0.3F).orientX(17.0F);
      }
   }
}
