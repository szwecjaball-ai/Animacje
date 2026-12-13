package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class StandBit extends AnimBit {
   private static final float PI = (float) Math.PI;
   private static final float KNEEL_DURATION = 0.15F;

   @Override
   public void onPlay(PlayerBendsData data) {
      float touchdown = Math.min(data.getTicksAfterTouchdown() * 0.15F, 1.0F);
      if (touchdown < 0.5F) {
         data.body.rotation.orientInstant(20.0F, 1.0F, 0.0F, 0.0F);
         data.rightLeg.rotation.orient(-20.0F, 1.0F, 0.0F, 0.0F);
         data.leftLeg.rotation.orient(-45.0F, 1.0F, 0.0F, 0.0F);
         data.rightForeLeg.rotation.orient(60.0F, 1.0F, 0.0F, 0.0F);
         data.leftForeLeg.rotation.orient(60.0F, 1.0F, 0.0F, 0.0F);
      }
   }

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
      data.head.rotation.orientX(data.headPitch).rotateY(data.headYaw);
      float phase = BendsTicker.getTicks() / 10.0F;
      data.body.rotation.setSmoothness(1.0F).orientX((Mth.cos(phase) - 1.0F) / 2.0F * -3.0F);
      data.rightArm.rotation.setSmoothness(0.4F).orientX(0.0F).rotateZ(Mth.cos(phase + (float) (Math.PI / 2)) * -2.5F + 2.5F);
      data.leftArm.rotation.setSmoothness(0.4F).orientX(0.0F).rotateZ(Mth.cos(phase + (float) (Math.PI / 2)) * 2.5F - 2.5F);
      float touchdown = Math.min(data.getTicksAfterTouchdown() * 0.15F, 1.0F);
      if (touchdown < 1.0F) {
         data.body.rotation.setSmoothness(1.0F);
         data.body.rotation.orient(20.0F * (1.0F - touchdown), 1.0F, 0.0F, 0.0F);
         data.globalOffset.setY((float)(-Math.sin(touchdown * Math.PI)) * 2.0F);
      }
   }
}
