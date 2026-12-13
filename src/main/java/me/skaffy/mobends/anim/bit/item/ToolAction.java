package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class ToolAction extends AnimBit {
   private static final float TAU = (float) (Math.PI * 2);
   private final HumanoidArm actionHand;

   public ToolAction(HumanoidArm actionHand) {
      this.actionHand = actionHand;
   }

   @Override
   public void perform(PlayerBendsData data) {
      if (data.getPlayer().isSwinging()) {
         boolean rightHanded = this.actionHand == HumanoidArm.RIGHT;
         float sideMultiplier = rightHanded ? 1.0F : -1.0F;
         BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
         data.localOffset.slideToZero(0.3F);
         data.centerRotation.setSmoothness(0.3F).orientZero();
         float swingProgress = data.swingProgress;
         float swingPhase = Mth.sqrt(swingProgress) * (float) (Math.PI * 2);
         float bodyYaw = Mth.sin(swingPhase) * 30.0F * sideMultiplier;
         data.body.rotation.setSmoothness(0.8F).orientY(bodyYaw);
         float bodyPitch = 0.0F;
         if (data.getPlayer().isCrouching()) {
            data.body.rotation.rotateX(20.0F);
            bodyPitch = 20.0F;
         }

         data.head.rotation.setSmoothness(0.8F).orientX(data.headPitch - bodyPitch).rotateY(data.headYaw - bodyYaw);
         mainArm.rotation.orientInstantX(Mth.sin(swingPhase) * 50.0F - 30.0F);
         mainArm.rotation.localRotateZ(Mth.cos(swingPhase) * -20.0F + 10.0F).finish();
      }
   }
}
