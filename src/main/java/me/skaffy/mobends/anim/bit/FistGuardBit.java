package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.world.entity.HumanoidArm;

public final class FistGuardBit extends AnimBit {
   @Override
   public void perform(PlayerBendsData data) {
      if (data.isStillHorizontally()) {
         boolean rightHanded = data.getPlayer().getMainArm() == HumanoidArm.RIGHT;
         float handDirMtp = rightHanded ? 1.0F : -1.0F;
         data.globalOffset.slideY(-2.0F);
         data.renderRotation.setSmoothness(0.3F).orientY(-20.0F * handDirMtp);
         data.rightArm.rotation.setSmoothness(0.3F).orientX(-90.0F).rotateZ(20.0F);
         data.rightForeArm.rotation.setSmoothness(0.3F).orientX(-80.0F);
         data.leftArm.rotation.setSmoothness(0.3F).orientX(-90.0F).rotateZ(-20.0F);
         data.leftForeArm.rotation.setSmoothness(0.3F).orientX(-80.0F);
         data.body.rotation.rotateX(10.0F);
         data.rightLeg.rotation.setSmoothness(0.3F).orientX(-30.0F).rotateZ(10.0F);
         data.leftLeg.rotation.setSmoothness(0.3F).orientX(-30.0F).rotateY(-25.0F).rotateZ(-10.0F);
         data.rightForeLeg.rotation.setSmoothness(0.3F).orientX(30.0F);
         data.leftForeLeg.rotation.setSmoothness(0.3F).orientX(30.0F);
         data.head.rotation.rotateX(-10.0F);
         data.head.rotation.rotateY(-20.0F * handDirMtp);
      }
   }
}
