package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.world.entity.HumanoidArm;

public final class ShieldAction extends AnimBit {
   private static final float BRING_UP_SPEED = 0.7F;
   private final HumanoidArm actionHand;
   private float bringUp;

   public ShieldAction(HumanoidArm actionHand) {
      this.actionHand = actionHand;
   }

   @Override
   public void onPlay(PlayerBendsData data) {
      this.bringUp = 0.0F;
   }

   @Override
   public void perform(PlayerBendsData data) {
      boolean rightHanded = this.actionHand == HumanoidArm.RIGHT;
      float handDirMtp = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      this.bringUp = Math.min(this.bringUp + BendsTicker.ticksPerFrame * 0.7F, 1.0F);
      mainArm.rotation.orientX(0.0F).rotateY(-45.0F * this.bringUp * handDirMtp);
      mainForeArm.rotation.orientX(this.bringUp * -45.0F);
   }
}
