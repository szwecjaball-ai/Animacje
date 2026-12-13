package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class FlyingBit extends AnimBit {
   private static final double STILL_MOTION_THRESHOLD = 0.1;
   private static final float SPRINT_CADENCE = 1.6F;
   private static final float HOVER_ELBOW = 18.0F;
   private static final float MOVE_SHOULDER = 55.0F;
   private static final float MOVE_LEAN = 30.0F;

   @Override
   public void perform(PlayerBendsData data) {
      double magnitude = data.getInterpolatedMotionMagnitude();
      boolean sprinting = data.getPlayer().isSprinting();
      float ticks = BendsTicker.getTicks() * (sprinting ? 1.6F : 1.0F);
      float forwardMomentum = Math.clamp((float)data.getForwardMomentum(), -1.0F, 1.0F);
      float sideMomentum = Math.clamp((float)data.getSidewaysMomentum(), -1.0F, 1.0F);
      float headPitch = data.headPitch;
      float headYaw = data.headYaw;
      if (magnitude < 0.1) {
         float armSway = (Mth.cos(ticks * 0.0825F) + 1.0F) / 2.0F;
         float armSway2 = (-Mth.sin(ticks * 0.0825F) + 1.0F) / 2.0F;
         float legFlap = Mth.cos(ticks * 0.125F);
         float legFlap2 = Mth.sin(ticks * 0.125F);
         data.leftArm.rotation.setSmoothness(0.3F).orientX(armSway2 * 20.0F - 10.0F).rotateZ(-armSway * 25.0F);
         data.rightArm.rotation.setSmoothness(0.3F).orientX(armSway2 * 20.0F - 10.0F).rotateZ(armSway * 25.0F);
         data.leftForeArm.rotation.setSmoothness(0.3F).orientX(armSway2 * -18.0F);
         data.rightForeArm.rotation.setSmoothness(0.3F).orientX(armSway2 * -18.0F);
         data.leftLeg.rotation.setSmoothness(0.3F).orientZ(-5.0F + legFlap * 3.0F).rotateX(-20.0F + legFlap2 * 5.0F);
         data.rightLeg.rotation.setSmoothness(0.3F).orientZ(5.0F - legFlap * 3.0F).rotateX(-5.0F + legFlap2 * 5.0F);
         data.leftForeLeg.rotation.setSmoothness(0.4F).orientX(15.0F - legFlap2 * 10.0F);
         data.rightForeLeg.rotation.setSmoothness(0.4F).orientX(5.0F);
         data.body.rotation.setSmoothness(0.5F).orientX(armSway * 5.0F);
         data.centerRotation.setSmoothness(0.5F).orientZero();
         data.head.rotation.setSmoothness(1.0F).orientX(headPitch).rotateY(headYaw);
      } else {
         data.centerRotation.setSmoothness(0.5F).orientZero();
         data.centerRotation.rotateX(forwardMomentum * 30.0F);
         data.body.rotation.setSmoothness(0.5F).orientZero();
         data.leftArm.rotation.setSmoothness(0.5F).orientX(forwardMomentum * 55.0F).localRotateZ(sideMomentum * -50.0F - 15.0F);
         data.rightArm.rotation.setSmoothness(0.5F).orientX(forwardMomentum * 55.0F).localRotateZ(sideMomentum * -50.0F + 15.0F);
         data.leftForeArm.rotation.setSmoothness(0.5F).orientX(-10.0F);
         data.rightForeArm.rotation.setSmoothness(0.5F).orientX(-10.0F);
         data.leftLeg.rotation.setSmoothness(0.5F).orientX(-30.0F).localRotateZ(sideMomentum * -25.0F - 5.0F);
         data.rightLeg.rotation.setSmoothness(0.5F).orientX(-5.0F).localRotateZ(sideMomentum * -25.0F + 5.0F);
         data.leftForeLeg.rotation.setSmoothness(0.5F).orientX(20.0F);
         data.rightForeLeg.rotation.setSmoothness(0.5F).orientX(8.0F);
         data.head.rotation.setSmoothness(1.0F).orientX(headPitch).rotateX(-forwardMomentum * 30.0F);
         if (!data.isDrawingBow()) {
            data.centerRotation.localRotateY(-headYaw);
         }
      }

      data.renderRotation.setSmoothness(0.7F).orientX(0.0F);
      data.globalOffset.slideToZero(0.7F);
   }
}
