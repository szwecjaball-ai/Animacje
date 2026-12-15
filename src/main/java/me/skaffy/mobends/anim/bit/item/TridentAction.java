package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class TridentAction extends AnimBit {
   private static final int MAX_DRAW_TICKS = 10;
   private final HumanoidArm actionHand;

   public TridentAction(HumanoidArm actionHand) {
      this.actionHand = actionHand;
   }

   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      boolean rightHanded = this.actionHand == HumanoidArm.RIGHT;
      float dir = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      BendsPart offForeArm = rightHanded ? data.leftForeArm : data.rightForeArm;

      float draw = Math.min(data.getPlayer().getTicksUsingItem(), MAX_DRAW_TICKS) / (float) MAX_DRAW_TICKS;
      float pitch = Math.clamp(data.headPitch, -60.0F, 60.0F);

      float bodyY = -35.0F * draw * dir;
      float bodyX = -6.0F * draw;
      data.body.rotation.setSmoothness(0.6F).orientY(bodyY).rotateX(bodyX);
      data.head.rotation.setSmoothness(0.5F).orientX(data.headPitch - bodyX).rotateY(Mth.wrapDegrees(data.headYaw - bodyY));

      mainArm.rotation.setSmoothness(0.5F).orientX(-110.0F - 40.0F * draw + pitch * 0.4F).rotateZ(15.0F * dir).rotateY(20.0F * dir * draw);
      mainForeArm.rotation.setSmoothness(0.5F).orientX(-30.0F - 60.0F * draw);

      offArm.rotation.setSmoothness(0.6F).orientX(-80.0F + pitch * 0.5F).rotateZ(-25.0F * dir);
      offForeArm.rotation.setSmoothness(0.6F).orientX(-10.0F);

      if (data.isStillHorizontally() && !data.getPlayer().isPassenger()) {
         data.rightLeg.rotation.setSmoothness(0.4F).orientX(rightHanded ? 18.0F : -22.0F).rotateZ(6.0F);
         data.leftLeg.rotation.setSmoothness(0.4F).orientX(rightHanded ? -22.0F : 18.0F).rotateZ(-6.0F);
         data.rightForeLeg.rotation.setSmoothness(0.4F).orientX(rightHanded ? 10.0F : 20.0F);
         data.leftForeLeg.rotation.setSmoothness(0.4F).orientX(rightHanded ? 20.0F : 10.0F);
         data.globalOffset.slideY(-1.0F * draw);
      }
   }
}
