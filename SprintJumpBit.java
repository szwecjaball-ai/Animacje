package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class SprintJumpBit extends AnimBit {
   private float relax;

   @Override
   public void onPlay(PlayerBendsData data) {
      this.relax = 0.0F;
   }

   @Override
   public void perform(PlayerBendsData data) {
      if (data.getPrevMotionY() < 0.0 && data.getMotionY() > 0.0) {
         this.onPlay(data);
      }

      boolean legSwitch = data.getSprintJumpLeg();
      float legSwitchMtp = legSwitch ? 1.0F : -1.0F;
      BendsPart mainArm = legSwitch ? data.rightArm : data.leftArm;
      BendsPart offArm = legSwitch ? data.leftArm : data.rightArm;
      BendsPart mainLeg = legSwitch ? data.rightLeg : data.leftLeg;
      BendsPart offLeg = legSwitch ? data.leftLeg : data.rightLeg;
      BendsPart mainForeLeg = legSwitch ? data.rightForeLeg : data.leftForeLeg;
      BendsPart offForeLeg = legSwitch ? data.leftForeLeg : data.rightForeLeg;
      float bodyRotationY = 20.0F * legSwitchMtp;
      float bodyLean = Math.clamp((float)data.getMotionY(), -0.2F, 0.2F) * -100.0F + 20.0F;
      if (this.relax < 1.0F) {
         this.relax = Math.min(this.relax + BendsTicker.ticksPerFrame * 0.1F, 1.0F);
      }

      float relaxAngle = Mth.sqrt(Mth.sqrt(this.relax));
      data.centerRotation.setSmoothness(0.3F).orientZero();
      data.globalOffset.slideToZero(0.5F);
      data.body.rotation.setSmoothness(0.3F).orientX(bodyLean).rotateY(bodyRotationY);
      data.rightLeg.rotation.setSmoothness(0.8F).orientZ(5.0F);
      data.leftLeg.rotation.setSmoothness(0.8F).orientZ(-5.0F);
      data.rightArm.rotation.setSmoothness(0.3F).orientZ(10.0F);
      data.leftArm.rotation.setSmoothness(0.3F).orientZ(-10.0F);
      mainLeg.rotation.rotateX(-45.0F);
      offLeg.rotation.rotateX(45.0F);
      mainArm.rotation.rotateX(50.0F);
      offArm.rotation.rotateX(-50.0F);
      mainForeLeg.rotation.orientX(80.0F - relaxAngle * 80.0F);
      offForeLeg.rotation.orientX(relaxAngle * 70.0F);
      data.head.rotation.orientX(data.headPitch - 20.0F);
      data.head.rotation.rotateY(data.headYaw - bodyRotationY);
   }
}
