package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class SwimBit extends AnimBit {
   private static final float CYCLE = 26.0F;
   private static final float SWEEP_END = 14.0F;
   private static final float RECOVER_END = 22.0F;
   private static final float SWEEP = 107.19F;
   private static final float RECOVER_FROM = 287.19F;
   private static final float RECOVER_FROM_MIRROR = 72.81F;

   @Override
   public void perform(PlayerBendsData data) {
      float swimPos = Mth.positiveModulo(data.limbSwing, 26.0F);
      float armPitch;
      float leftRoll;
      float rightRoll;
      float fold;
      if (swimPos < 14.0F) {
         float sweep = 107.19F * quadraticArmUpdate(swimPos) / quadraticArmUpdate(14.0F);
         armPitch = 0.0F;
         leftRoll = 180.0F + sweep;
         rightRoll = 180.0F - sweep;
         fold = 0.0F;
      } else if (swimPos < 22.0F) {
         float t = (swimPos - 14.0F) / 8.0F;
         armPitch = 90.0F * t;
         leftRoll = 287.19F - 107.19F * t;
         rightRoll = 72.81F + 107.19F * t;
         fold = Mth.sin(t * (float) Math.PI);
      } else {
         float t = (swimPos - 22.0F) / 4.0F;
         armPitch = 90.0F - 90.0F * t;
         leftRoll = 180.0F;
         rightRoll = 180.0F;
         fold = 1.0F - t;
      }

      data.leftArm.rotation.setSmoothness(0.6F).orientX(armPitch).rotateY(180.0F).rotateZ(leftRoll);
      data.rightArm.rotation.setSmoothness(0.6F).orientX(armPitch).rotateY(180.0F).rotateZ(rightRoll);
      data.leftForeArm.rotation.setSmoothness(0.6F).orientX(-fold * 65.0F);
      data.rightForeArm.rotation.setSmoothness(0.6F).orientX(-fold * 65.0F);
      float kickPhase = data.limbSwing * 0.33333334F;
      data.leftLeg.rotation.setSmoothness(0.5F).orientX(Mth.cos(kickPhase + (float) Math.PI) * 17.2F);
      data.rightLeg.rotation.setSmoothness(0.5F).orientX(Mth.cos(kickPhase) * 17.2F);
      data.leftForeLeg.rotation.setSmoothness(0.5F).orientX(10.0F);
      data.rightForeLeg.rotation.setSmoothness(0.5F).orientX(10.0F);
      data.body.rotation.setSmoothness(0.5F).orientZero();
      data.head.rotation.setSmoothness(0.6F).orientX(data.headPitch).rotateY(data.headYaw);
      data.renderRotation.setSmoothness(0.7F).orientZero();
      data.centerRotation.setSmoothness(0.7F).orientZero();
      data.globalOffset.slideToZero(0.7F);
      data.localOffset.slideToZero(0.3F);
   }

   private static float quadraticArmUpdate(float x) {
      return -65.0F * x + x * x;
   }
}
