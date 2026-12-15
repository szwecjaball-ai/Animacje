package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class CrossbowAction extends AnimBit {
   private static final float CHARGE_TICKS = 25.0F;
   // Pozycje z animacji Minecrafta przy ladowaniu kuszy (stopnie)
   private static final float MAIN_ARM_X = -55.6F;
   private static final float MAIN_ARM_Y = -45.8F;
   private static final float OFF_ARM_X_START = -55.6F;
   private static final float OFF_ARM_X_END = -90.0F;
   private static final float OFF_ARM_Y_START = 22.9F;
   private static final float OFF_ARM_Y_END = 48.7F;
   // Lokcie (w oryginale proste)
   private static final float MAIN_FORE_X = -5.0F;
   private static final float OFF_FORE_X = -5.0F;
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
         // reka z kusza: pozycja z oryginalu
         mainArm.rotation.setSmoothness(0.4F).orientX(MAIN_ARM_X).rotateY(MAIN_ARM_Y * handDirMtp);
         mainForeArm.rotation.setSmoothness(0.4F).orientX(MAIN_FORE_X);
         // druga reka: idzie do przodu i do srodka pod kusze, im dluzszy naciag, tym blizej
         float offX = Mth.lerp(pull, OFF_ARM_X_START, OFF_ARM_X_END);
         float offY = Mth.lerp(pull, OFF_ARM_Y_START, OFF_ARM_Y_END);
         offArm.rotation.setSmoothness(0.4F).orientX(offX).rotateY(offY * handDirMtp);
         offForeArm.rotation.setSmoothness(0.4F).orientX(OFF_FORE_X);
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
