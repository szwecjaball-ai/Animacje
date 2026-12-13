package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class ElytraBit extends AnimBit {
   private static final float FULL_SPEED = 0.2F;
   private static final float BUFFET = 2.5F;

   @Override
   public void perform(PlayerBendsData data) {
      double magnitude = data.getInterpolatedMotionMagnitude();
      float ticks = BendsTicker.getTicks();
      float headYaw = data.headYaw;
      float headYawAbs = Mth.abs(headYaw);
      float speedFactor = Math.clamp((float)magnitude, 0.0F, 0.2F) / 0.2F;
      float buffet = Mth.cos(ticks * 0.31F) * 2.5F;
      float buffet2 = Mth.sin(ticks * 0.23F) * 2.5F;
      float breath = Mth.cos(ticks * 0.11F) * 1.5F;
      float boost = data.getRocketBoost();
      data.head.rotation.setSmoothness(1.0F).orientY(headYaw).rotateX(-90.0F + breath);
      data.body.rotation.setSmoothness(0.7F).orientX(breath - boost * 8.0F);
      float armSweep = -60.0F + 55.0F * speedFactor - headYawAbs * 0.5F - boost * 20.0F;
      data.leftArm.rotation.setSmoothness(0.7F).orientX(buffet).rotateZ(armSweep);
      data.rightArm.rotation.setSmoothness(0.7F).orientX(buffet).rotateZ(-armSweep);
      data.leftForeArm.rotation.setSmoothness(0.7F).orientX(-buffet2 - boost * 25.0F);
      data.rightForeArm.rotation.setSmoothness(0.7F).orientX(-buffet2 - boost * 25.0F);
      data.leftLeg.rotation.setSmoothness(0.7F).orientX(buffet2 * 1.5F).rotateZ(-5.0F);
      data.rightLeg.rotation.setSmoothness(0.7F).orientX(-buffet2 * 1.5F).rotateZ(5.0F);
      data.leftForeLeg.rotation.setSmoothness(0.7F).orientX(buffet + boost * 20.0F);
      data.rightForeLeg.rotation.setSmoothness(0.7F).orientX(-buffet + boost * 20.0F);
      data.centerRotation.setSmoothness(1.0F).orientZero();
      data.renderRotation.setSmoothness(0.7F).orientX(0.0F);
      data.globalOffset.slideToZero(0.7F);
   }
}
