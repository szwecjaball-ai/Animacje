package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.math.SmoothOrient;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class AttackStanceBit extends AnimBit {
   private static final float PI = (float) Math.PI;
   private static final float KNEEL_DURATION = 0.15F;

   @Override
   public void perform(PlayerBendsData data) {
      boolean rightHanded = data.getPlayer().getMainArm() == HumanoidArm.RIGHT;
      float handDirMtp = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      BendsPart offForeArm = rightHanded ? data.leftForeArm : data.rightForeArm;
      SmoothOrient mainItemRotation = rightHanded ? data.renderRightItemRotation : data.renderLeftItemRotation;
      float breath0 = (float)Math.sin(BendsTicker.getTicks() / 5.0);
      float breath1 = (float)Math.cos(BendsTicker.getTicks() / 5.7);
      data.renderRotation.setSmoothness(0.3F).orientY(-30.0F * handDirMtp);
      float bodyRotationX = 20.0F + breath0 * 2.0F;
      data.body.rotation.setSmoothness(0.3F).orientX(bodyRotationX);
      data.head.rotation.rotateY(-30.0F * handDirMtp);
      data.head.rotation.rotateX(-bodyRotationX);
      data.rightLeg.rotation.setSmoothness(0.3F).orientX(-30.0F).rotateZ(10.0F).rotateY(25.0F);
      data.leftLeg.rotation.setSmoothness(0.3F).orientX(-30.0F).rotateZ(-10.0F).rotateY(-25.0F);
      data.rightForeLeg.rotation.setSmoothness(0.3F).orientX(30.0F);
      data.leftForeLeg.rotation.setSmoothness(0.3F).orientX(30.0F);
      mainArm.rotation.setSmoothness(0.3F).orientZ(60.0F * handDirMtp + breath0 * 5.0F).rotateY(breath1 * 5.0F);
      offArm.rotation.setSmoothness(0.3F).orientZ(-60.0F * handDirMtp + breath1 * 5.0F);
      mainForeArm.rotation.setSmoothness(0.3F).orientX(-20.0F);
      offForeArm.rotation.setSmoothness(0.3F).orientX(-60.0F);
      mainItemRotation.setSmoothness(0.3F).orientX(65.0F);
      data.globalOffset.slideY(-2.0F);
      float touchdown = Math.min(data.getTicksAfterTouchdown() * 0.15F, 1.0F);
      if (touchdown < 1.0F) {
         data.body.rotation.setSmoothness(1.0F);
         data.body.rotation.orientX(5.0F * (1.0F - touchdown) + 15.0F);
         data.globalOffset.setY(-Mth.sin(touchdown * (float) Math.PI) * 2.0F - 2.0F);
      }
   }
}
