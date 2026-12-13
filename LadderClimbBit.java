package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class LadderClimbBit extends AnimBit {
   private static final float LEDGE_CLIMB_START = 0.6F;

   @Override
   public void perform(PlayerBendsData data) {
      data.centerRotation.setSmoothness(0.3F).orientZero();
      float legAnimationOffset = (float) Math.PI;
      float progress = data.getClimbingCycle();
      float armSwingRight = (float)Math.sin(progress) * 0.5F + 0.5F;
      float armSwingLeft = (float)Math.sin(progress + Math.PI) * 0.5F + 0.5F;
      float armSwingRight2 = (float)Math.sin(progress - 0.3F) * 0.5F + 0.5F;
      float armSwingLeft2 = (float)Math.sin(progress + Math.PI - 0.3F) * 0.5F + 0.5F;
      float armSwingDouble = (float)Math.sin(progress * 2.0F) * 0.5F + 0.5F;
      float armSwingDouble2 = (float)Math.sin(progress * 2.0F - 1.8F) * 0.5F + 0.5F;
      float legSwingRight = (float)Math.sin(progress + (float) Math.PI) * 0.5F + 0.5F;
      float legSwingLeft = (float)Math.sin(progress + (float) Math.PI + Math.PI) * 0.5F + 0.5F;
      float legSwingRight2 = (float)Math.sin(progress + (float) Math.PI + 0.3F) * 0.5F + 0.5F;
      float legSwingLeft2 = (float)Math.sin(progress + (float) Math.PI + Math.PI + 0.3F) * 0.5F + 0.5F;
      float armOrientX = -45.0F;
      float climbingRotation = data.getClimbingRotation();
      float renderRotationY = Mth.wrapDegrees(data.getPlayer().getYRot() - data.headYaw - climbingRotation);
      data.renderRotation.setSmoothness(0.6F).orientY(renderRotationY);
      data.localOffset.slideZ(armSwingDouble2, 0.6F);
      data.body.rotation.setSmoothness(0.5F).orientX(armSwingDouble * 10.0F);
      data.rightArm.rotation.setSmoothness(0.5F).orientX(-135.0F + armSwingRight * 70.0F);
      data.leftArm.rotation.setSmoothness(0.5F).orientX(-135.0F + armSwingLeft * 70.0F);
      data.rightForeArm.rotation.setSmoothness(0.5F).orientX(armSwingRight2 * -80.0F);
      data.leftForeArm.rotation.setSmoothness(0.5F).orientX(armSwingLeft2 * -80.0F);
      data.rightLeg.rotation.setSmoothness(0.5F).orientX(-45.0F - legSwingRight * 50.0F);
      data.leftLeg.rotation.setSmoothness(0.5F).orientX(-45.0F - legSwingLeft * 50.0F);
      data.rightForeLeg.rotation.setSmoothness(0.5F).orientX(20.0F + legSwingRight2 * 90.0F);
      data.leftForeLeg.rotation.setSmoothness(0.5F).orientX(20.0F + legSwingLeft2 * 90.0F);
      data.head.rotation.orientX(data.headPitch).rotateY(Math.clamp(Mth.wrapDegrees(data.headYaw + renderRotationY), -90.0F, 90.0F));
      float ledgeHeight = data.getLedgeHeight();
      if (ledgeHeight >= 0.6F) {
         float armRotX = ledgeHeight - 0.6F;
         data.body.rotation.setSmoothness(0.5F).orientX(armRotX * 50.0F);
         data.rightArm.rotation.setSmoothness(0.5F).orientX(-100.0F + armRotX * 40.0F);
         data.leftArm.rotation.setSmoothness(0.5F).orientX(-100.0F + armRotX * 40.0F);
         data.rightForeArm.rotation.setSmoothness(0.5F).orientX(-10.0F);
         data.leftForeArm.rotation.setSmoothness(0.5F).orientX(-10.0F);
      }
   }
}
