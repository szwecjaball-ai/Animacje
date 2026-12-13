package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class SleepingBit extends AnimBit {
   private static final float BREATH_PERIOD = 14.0F;
   private static final float BREATH_DEPTH = 1.5F;

   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      data.globalOffset.slideToZero(0.3F);
      data.renderRotation.setSmoothness(0.3F).orientZero();
      data.centerRotation.setSmoothness(0.3F).orientZero();
      data.renderRightItemRotation.setSmoothness(0.3F).orientZero();
      data.renderLeftItemRotation.setSmoothness(0.3F).orientZero();
      data.rightLeg.rotation.orient(0.0F, 1.0F, 0.0F, 0.0F).rotate(2.0F, 0.0F, 0.0F, 1.0F).rotate(5.0F, 0.0F, 1.0F, 0.0F);
      data.leftLeg.rotation.orient(0.0F, 1.0F, 0.0F, 0.0F).rotate(-2.0F, 0.0F, 0.0F, 1.0F).rotate(-5.0F, 0.0F, 1.0F, 0.0F);
      data.rightForeLeg.rotation.orient(4.0F, 1.0F, 0.0F, 0.0F);
      data.leftForeLeg.rotation.orient(4.0F, 1.0F, 0.0F, 0.0F);
      data.rightForeArm.rotation.orient(-4.0F, 1.0F, 0.0F, 0.0F);
      data.leftForeArm.rotation.orient(-4.0F, 1.0F, 0.0F, 0.0F);
      float phase = BendsTicker.getTicks() / 14.0F;
      float breath = (Mth.cos(phase) - 1.0F) / 2.0F * -1.5F;
      data.body.rotation.setSmoothness(1.0F).orientX(breath);
      data.head.rotation.setSmoothness(1.0F).orientX(-breath * 0.6F);
      data.rightArm.rotation.setSmoothness(0.4F).orientX(0.0F).rotateZ(2.5F + breath * 0.5F);
      data.leftArm.rotation.setSmoothness(0.4F).orientX(0.0F).rotateZ(-2.5F - breath * 0.5F);
   }
}
