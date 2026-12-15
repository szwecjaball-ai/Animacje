package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class CrossbowAction extends AnimBit {
   private static final float CHARGE_TICKS = 25.0F;
   private static final float CROSS_AT_START = 45.0F;
   private static final float CROSS_PULL_BACK = 15.0F;
   // Druga reka trzyma przod kuszy podczas ladowania (katy w stopniach)
   private static final float OFF_ARM_X = -72.0F;
   private static final float OFF_ARM_X_PULL = 4.0F;
   private static final float OFF_ARM_Z = 38.0F;
   private static final float OFF_ARM_Z_PULL = 4.0F;
   private static final float OFF_FORE_X = -8.0F;
   private static final float OFF_FORE_X_PULL = -12.0F;
   private final HumanoidArm actionHand;
   private final boolean charging;

   public CrossbowAction(HumanoidArm actionHand, boolean charging) {
      this.actionHand = actionHand;
      this.charging = charging;
   }

   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      float headPitch = data.headPitch;
      float headYaw = data.headYaw;
      boolean rightHanded = this.actionHand == HumanoidArm.RIGHT;
      float handDirMtp = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      BendsPart offForeArm = rightHanded ? data.leftForeArm : data.rightForeArm;
      if (this.charging) {
         float pull = Math.clamp(data.getPlayer().getTicksUsingItem() / CHARGE_TICKS, 0.0F, 1.0F);
         float bodyRotationY = 15.0F * handDirMtp;
         data.body.rotation.setSmoothness(0.6F).orientY(bodyRotationY).rotateX(12.0F);
         data.head.rotation.setSmoothness(0.5F).orientX(headPitch - 12.0F).rotateY(headYaw - bodyRotationY);
         mainArm.rotation.setSmoothness(0.5F).orientX(-60.0F);
         mainForeArm.rotation.setSmoothness(0.5F).orientX(-20.0F);
         // druga reka: wyciagnieta do przodu kuszy, nie opada i nie ciagnie do piersi
         float cross = (OFF_ARM_Z - pull * OFF_ARM_Z_PULL) * handDirMtp;
         offArm.rotation.setSmoothness(0.6F).orientX(OFF_ARM_X + pull * OFF_ARM_X_PULL).rotateZ(cross);
         offForeArm.rotation.setSmoothness(0.6F).orientX(OFF_FORE_X + pull * OFF_FORE_X_PULL);
      } else {
         float bodyRotationY = -25.0F * handDirMtp + headYaw;
         data.body.rotation.setSmoothness(0.8F).orientY(bodyRotationY);
         data.head.rotation.setSmoothness(0.5F).orientX(headPitch).rotateY(headYaw - bodyRotationY);
         mainArm.rotation.setSmoothness(0.8F).orientX(headPitch - 90.0F).rotateY(-20.0F * handDirMtp);
         mainForeArm.rotation.setSmoothness(0.8F).orientX(-10.0F);
         offArm.rotation.setSmoothness(0.8F).orientX(headPitch - 78.0F).rotateY(40.0F * handDirMtp);
         offForeArm.rotation.setSmoothness(0.8F).orientX(-30.0F);
      }
   }
}
