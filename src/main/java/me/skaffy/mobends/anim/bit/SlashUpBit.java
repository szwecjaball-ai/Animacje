package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.math.SmoothOrient;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class SlashUpBit extends AnimBit {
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
      float armSwing = Math.min(attackState * 3.0F, 1.0F);
      float bodyRotX = 20.0F - armSwing * 20.0F;
      float bodyRotY = -70.0F * armSwing * handDirMtp;
      data.body.rotation.setSmoothness(0.9F).orientX(bodyRotX).orientY(bodyRotY);
      data.head.rotation.setSmoothness(0.9F).orientX(Mth.wrapDegrees(data.headPitch) - bodyRotX).rotateY(Mth.wrapDegrees(data.headYaw) - bodyRotY);
      mainArm.rotation.setSmoothness(0.9F).orientZ(110.0F * armSwing * handDirMtp).rotateY((60.0F - armSwing * 180.0F) * handDirMtp);
      offArm.rotation.setSmoothness(0.3F).orientZ(-20.0F * handDirMtp);
      mainForeArm.rotation.setSmoothness(0.3F).orientX(-20.0F);
      offForeArm.rotation.setSmoothness(0.3F).orientX(-60.0F);
      if (data.isStillHorizontally() && !data.getPlayer().isPassenger()) {
         data.rightLeg.rotation.orientZ(5.0F).rotateY(15.0F).rotateX(-20.0F);
         data.leftLeg.rotation.orientZ(-5.0F).rotateY(-15.0F).rotateX(-20.0F);
         data.rightForeLeg.rotation.orientX(25.0F);
         data.renderRotation.setSmoothness(0.3F).orientY(0.0F);
         data.globalOffset.slideY(-1.0F);
      }

      mainItemRotation.setSmoothness(0.9F).orientInstantX(180.0F);
   }
}
