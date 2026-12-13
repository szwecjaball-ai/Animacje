package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class FallingBit extends AnimBit {
   public static final float TICKS_BEFORE_FALLING = 10.0F;
   private static final float FALLING_TRANSITION_TICKS = 80.0F;

   @Override
   public void perform(PlayerBendsData data) {
      data.centerRotation.setSmoothness(0.3F).orientZero();
      data.head.rotation.orientX(data.headPitch).rotateY(data.headYaw);
      data.body.rotation.orientY(0.0F).setSmoothness(0.5F);
      float ticks = BendsTicker.getTicks() * 0.5F;
      float rightArmDelay = 1.0F;
      float armSpan = 20.0F;
      float legSpan = 10.0F;
      float transition = Math.clamp((data.getTicksFalling() - 10.0F) / 80.0F, 0.0F, 1.0F);
      float s = transition * 0.9F;
      data.leftArm.rotation.setSmoothness(s).orientZ(-90.0F + Mth.sin(ticks) * armSpan).rotateY(Mth.cos(ticks) * armSpan);
      data.rightArm.rotation.setSmoothness(s).orientZ(90.0F + Mth.sin(ticks + rightArmDelay) * armSpan).rotateY(Mth.cos(ticks + rightArmDelay) * armSpan);
      data.leftForeArm.rotation.setSmoothness(s).orientX(-15.0F);
      data.rightForeArm.rotation.setSmoothness(s).orientX(-15.0F);
      data.leftLeg.rotation.setSmoothness(s).orientX(Mth.sin(ticks) * legSpan).rotateZ(-20.0F + Mth.cos(ticks) * legSpan);
      data.rightLeg.rotation.setSmoothness(s).orientX(Mth.sin(ticks + rightArmDelay) * legSpan).rotateZ(20.0F + Mth.cos(ticks + rightArmDelay) * legSpan);
      data.leftForeLeg.rotation.setSmoothness(s).orientX(20.0F);
      data.rightForeLeg.rotation.setSmoothness(s).orientX(20.0F);
      data.renderRotation.setSmoothness(s).orientX(20.0F);
      data.head.rotation.setSmoothness(s).rotateX(-20.0F);
   }
}
