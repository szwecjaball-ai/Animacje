package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.world.entity.HumanoidArm;

public final class AttackStanceSprintBit extends AnimBit {
   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      boolean rightHanded = data.getPlayer().getMainArm() == HumanoidArm.RIGHT;
      float handDirMtp = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      data.body.rotation.rotateY(20.0F * handDirMtp);
      data.head.rotation.rotateY(-20.0F * handDirMtp);
      mainArm.rotation.orientZ(60.0F * handDirMtp);
      mainArm.rotation.rotateY(60.0F * handDirMtp);
      offArm.rotation.rotateZ(-30.0F * handDirMtp);
      if (rightHanded) {
         data.renderRightItemRotation.setSmoothness(0.3F).orientX(45.0F);
      } else {
         data.renderLeftItemRotation.setSmoothness(0.3F).orientX(45.0F);
      }
   }
}
