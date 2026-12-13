package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.math.SmoothOrient;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class WhirlSlashBit extends AnimBit {
   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      boolean rightHanded = data.getPlayer().getMainArm() == HumanoidArm.RIGHT;
      float handDirMtp = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      BendsPart offForeArm = rightHanded ? data.leftForeArm : data.rightForeArm;
      SmoothOrient mainItemRotation = rightHanded ? data.renderRightItemRotation : data.renderLeftItemRotation;
      float attackState = data.getTicksAfterAttack() / 10.0F;
      float armSwing = Math.min(attackState * 2.0F, 1.0F);
      float spin = Math.clamp(attackState * 1.6F, 0.0F, 1.0F);
      float bodyRotX = 20.0F - attackState * 20.0F;
      float bodyRotY = 20.0F * attackState * handDirMtp;
      data.body.rotation.setSmoothness(0.9F).orientX(bodyRotX).orientY(bodyRotY);
      data.head.rotation.orientX(Mth.wrapDegrees(data.headPitch) - bodyRotX).rotateY(Mth.wrapDegrees(data.headYaw) - bodyRotY - 30.0F * handDirMtp);
      offArm.rotation.setSmoothness(0.3F).orientZ(-80.0F * handDirMtp);
      mainArm.rotation.setSmoothness(0.3F).orientZ(-(-10.0F - spin * 120.0F) * handDirMtp).rotateInstantY((-20.0F + armSwing * 70.0F) * handDirMtp);
      mainForeArm.rotation.setSmoothness(0.3F).orientX(-20.0F);
      offForeArm.rotation.setSmoothness(0.3F).orientX(-60.0F);
      if (data.isStillHorizontally()) {
         data.rightLeg.rotation.setSmoothness(0.3F).orientX(-30.0F).rotateZ(10.0F).rotateY(25.0F);
         data.leftLeg.rotation.setSmoothness(0.3F).orientX(-30.0F).rotateZ(-10.0F).rotateY(-25.0F);
         data.rightForeLeg.rotation.setSmoothness(0.3F).orientX(30.0F);
         data.leftForeLeg.rotation.setSmoothness(0.3F).orientX(30.0F);
      }

      data.globalOffset.slideY(-2.0F);
      mainItemRotation.setSmoothness(0.9F).orientX(90.0F * attackState);
      float renderRotationY = 30.0F + 360.0F * spin;
      data.renderRotation.orientInstantY(Mth.wrapDegrees(-renderRotationY * handDirMtp));
   }
}
