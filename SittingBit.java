package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class SittingBit extends AnimBit {
   private static final float PI = (float) Math.PI;
   private static final float BREATH_PERIOD = 10.0F;

   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      data.globalOffset.slideToZero(0.3F);
      data.centerRotation.setSmoothness(0.3F).orientZero();
      data.renderRotation.setSmoothness(0.3F).orientZero();
      data.renderLeftItemRotation.setSmoothness(0.3F).orientZero();
      data.renderRightItemRotation.setSmoothness(0.3F).orientZero();
      float phase = BendsTicker.getTicks() / 10.0F;
      float breath = (Mth.cos(phase) - 1.0F) / 2.0F * -3.0F;
      data.body.rotation.setSmoothness(0.5F).orientY(0.0F).rotateX(breath);
      data.head.rotation.orientX(data.headPitch - breath).rotateY(data.headYaw);
      data.leftLeg.rotation.orientX(-90.0F).rotateZ(-10.0F).rotateY(-15.0F);
      data.rightLeg.rotation.orientX(-90.0F).rotateZ(10.0F).rotateY(15.0F);
      data.leftForeLeg.rotation.orientX(10.0F);
      data.rightForeLeg.rotation.orientX(10.0F);
      float armBreath = Mth.cos(phase + (float) (Math.PI / 2)) * 2.5F;
      data.leftArm.rotation.setSmoothness(0.4F).orientX(0.0F).rotateZ(-10.0F + armBreath);
      data.leftForeArm.rotation.orientX(-10.0F);
      data.rightArm.rotation.setSmoothness(0.4F).orientX(0.0F).rotateZ(10.0F - armBreath);
      data.rightForeArm.rotation.orientX(-10.0F);
   }
}
