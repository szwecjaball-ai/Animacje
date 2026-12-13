package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class BowAction extends AnimBit {
   private static final int MAX_DRAW_TICKS = 15;
   private static final float PI = (float) Math.PI;
   private final HumanoidArm actionHand;

   public BowAction(HumanoidArm actionHand) {
      this.actionHand = actionHand;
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
      int drawTicks = Math.min(data.getPlayer().getTicksUsingItem(), 15);
      float bodyTwistY = (drawTicks - 10) / 5.0F * -25.0F * handDirMtp;
      float drawAmount = drawTicks / 10.0F;
      float offArmPitch = Math.max(headPitch - 90.0F, -160.0F);
      float bodyRotationY = -bodyTwistY + headYaw;
      if (data.isClimbing()) {
         float climbingRotation = data.getClimbingRotation();
         float renderRotationY = Mth.wrapDegrees(data.getPlayer().getYRot() - headYaw - climbingRotation);
         bodyRotationY = Mth.wrapDegrees(headYaw + renderRotationY);
         data.head.rotation.setSmoothness(0.5F).orientX(headPitch);
      } else {
         data.head.rotation.setSmoothness(0.5F).orientX(headPitch).rotateY(headYaw - bodyRotationY);
      }

      data.body.rotation.setSmoothness(0.8F).orientY(bodyRotationY);
      mainArm.rotation.setSmoothness(0.8F).orientX(headPitch - 90.0F).rotateY(bodyTwistY);
      offArm.rotation
         .setSmoothness(1.0F)
         .orientY(80.0F * handDirMtp)
         .rotateZ((-Mth.cos(headPitch / 180.0F * (float) Math.PI) * 40.0F + 40.0F) * handDirMtp)
         .rotateX(offArmPitch);
      mainForeArm.rotation.setSmoothness(1.0F).orientX(0.0F);
      offForeArm.rotation.orientX(drawAmount * -30.0F);
   }
}
