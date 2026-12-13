package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.math.SmoothOrient;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class SlashSweepBit extends AnimBit {
   private final float armBaseZ;
   private final float armSwingZ;
   private final float itemPitch;
   private float ticksPlayed;

   public static SlashSweepBit down() {
      return new SlashSweepBit(60.0F, 0.0F, 90.0F);
   }

   public static SlashSweepBit outward() {
      return new SlashSweepBit(70.0F, 40.0F, 90.0F);
   }

   private SlashSweepBit(float armBaseZ, float armSwingZ, float itemPitch) {
      this.armBaseZ = armBaseZ;
      this.armSwingZ = armSwingZ;
      this.itemPitch = itemPitch;
   }

   @Override
   public void onPlay(PlayerBendsData data) {
      this.ticksPlayed = 0.0F;
   }

   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      boolean rightHanded = data.getPlayer().getMainArm() == HumanoidArm.RIGHT;
      float handDirMtp = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      BendsPart offForeArm = rightHanded ? data.leftForeArm : data.rightForeArm;
      SmoothOrient mainItemRotation = rightHanded ? data.renderRightItemRotation : data.renderLeftItemRotation;
      float attackState = this.ticksPlayed / 10.0F;
      float armSwing = Math.clamp(attackState * 3.0F, 0.0F, 1.0F);
      float bodyRotationX = 20.0F - attackState * 20.0F;
      float bodyRotationY = (30.0F + 10.0F * attackState) * handDirMtp;
      data.body.rotation.setSmoothness(0.9F).orientX(bodyRotationX).orientY(bodyRotationY);
      data.head.rotation.setSmoothness(0.9F).orientX(Mth.wrapDegrees(data.headPitch) - bodyRotationX).rotateY(Mth.wrapDegrees(data.headYaw) - bodyRotationY);
      mainArm.rotation
         .setSmoothness(0.3F)
         .orientZ((this.armBaseZ + armSwing * this.armSwingZ) * handDirMtp)
         .rotateInstantY((-20.0F + armSwing * 70.0F) * handDirMtp);
      offArm.rotation.setSmoothness(0.3F).orientZ(-80.0F * handDirMtp);
      mainForeArm.rotation.setSmoothness(0.3F).orientX(-20.0F);
      offForeArm.rotation.setSmoothness(0.3F).orientX(-60.0F);
      if (data.isStillHorizontally() && !data.getPlayer().isPassenger()) {
         data.rightLeg.rotation.setSmoothness(0.3F).orientX(-30.0F).rotateZ(10.0F).rotateY(25.0F);
         data.leftLeg.rotation.setSmoothness(0.3F).orientX(-30.0F).rotateZ(-10.0F).rotateY(-25.0F);
         data.rightForeLeg.rotation.setSmoothness(0.3F).orientX(30.0F);
         data.leftForeLeg.rotation.setSmoothness(0.3F).orientX(30.0F);
         data.head.rotation.rotateY(-30.0F * handDirMtp);
         data.globalOffset.slideY(-2.0F);
         data.renderRotation.setSmoothness(0.3F).orientY(-30.0F * handDirMtp);
      }

      mainItemRotation.orientInstantX(this.itemPitch);
      this.ticksPlayed = this.ticksPlayed + BendsTicker.ticksPerFrame;
   }
}
