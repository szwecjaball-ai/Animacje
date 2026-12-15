package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class SpearAction extends AnimBit {
   private static final float WIND_UP = 0.3F;
   private static final float EXTENDED = 0.65F;
   // Ruch podczas chodzenia i biegu (stopnie)
   private static final float WALK_SWING = 10.0F;
   private static final float SPRINT_SWING = 18.0F;
   private static final float WALK_JITTER = 1.5F;
   private static final float SPRINT_JITTER = 3.0F;
   // Pozycja wlóczni w biegu: bardziej ujemny ARM_X = reka wyzej
   private static final float RUN_ARM_X = -70.0F;
   private static final float RUN_FORE_X = -45.0F;
   // Pochylenie samej wlóczni: mniejsza liczba = koniec mniej opada
   private static final float RUN_ITEM_TILT_WALK = 18.0F;
   private static final float RUN_ITEM_TILT_SPRINT = 28.0F;
   private final HumanoidArm actionHand;

   public SpearAction(HumanoidArm actionHand) {
      this.actionHand = actionHand;
   }

   @Override
   public void perform(PlayerBendsData data) {
      if (this.shouldRunWithSpear(data)) {
         this.performRun(data);
         return;
      }

      data.localOffset.slideToZero(0.3F);
      float headPitch = data.headPitch;
      float headYaw = data.headYaw;
      boolean rightHanded = this.actionHand == HumanoidArm.RIGHT;
      float handDirMtp = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      BendsPart offForeArm = rightHanded ? data.leftForeArm : data.rightForeArm;
      float thrust = thrustCurve(data.swingProgress);
      float bodyRotationY = (35.0F - thrust * 45.0F) * handDirMtp;
      data.body.rotation.setSmoothness(0.8F).orientY(bodyRotationY).rotateX(8.0F);
      data.head.rotation.setSmoothness(0.6F).orientX(headPitch - 8.0F).rotateY(Mth.wrapDegrees(headYaw - bodyRotationY));
      mainArm.rotation
         .setSmoothness(0.7F)
         .orientX(-25.0F + thrust * (headPitch - 55.0F))
         .rotateZ(20.0F * handDirMtp)
         .rotateY(-15.0F * handDirMtp * (1.0F - thrust));
      mainForeArm.rotation.setSmoothness(0.7F).orientX(-70.0F + thrust * 65.0F);
      offArm.rotation.setSmoothness(0.7F).orientX(-55.0F + thrust * 20.0F).rotateZ(-30.0F * handDirMtp);
      offForeArm.rotation.setSmoothness(0.7F).orientX(-55.0F - thrust * 20.0F);
      if (data.isStillHorizontally() && !data.getPlayer().isPassenger()) {
         data.rightLeg.rotation.setSmoothness(0.4F).orientX(-25.0F).rotateZ(8.0F).rotateY(20.0F);
         data.leftLeg.rotation.setSmoothness(0.4F).orientX(-25.0F).rotateZ(-8.0F).rotateY(-20.0F);
         data.rightForeLeg.rotation.setSmoothness(0.4F).orientX(25.0F);
         data.leftForeLeg.rotation.setSmoothness(0.4F).orientX(25.0F);
         data.globalOffset.slideY(-1.5F);
      }
   }

   private boolean shouldRunWithSpear(PlayerBendsData data) {
      return !data.isStillHorizontally()
         && data.isOnGround()
         && data.swingProgress <= 0.0F
         && !data.isClimbing()
         && !data.isFlying()
         && !data.getPlayer().isPassenger()
         && !data.getPlayer().isVisuallySwimming();
   }

   /** Bieg lub marsz z wlocznia: rece bujaja sie w rytm krokow i lekko drza. */
   private void performRun(PlayerBendsData data) {
      boolean sprinting = data.getPlayer().isSprinting();
      boolean rightHanded = this.actionHand == HumanoidArm.RIGHT;
      float dir = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      BendsPart offForeArm = rightHanded ? data.leftForeArm : data.rightForeArm;

      float limbSwing = data.limbSwing * 0.6662F * (sprinting ? 0.8F : 1.0F);
      float move = Math.min(data.limbSwingAmount, 1.0F);
      float swing = Mth.cos(limbSwing) * move * (sprinting ? SPRINT_SWING : WALK_SWING);
      float step = Mth.cos(limbSwing * 2.0F) * move;

      // drzenie: dwie fale o roznej czestotliwosci, zeby nie wygladalo mechanicznie
      float time = (float) data.getPlayer().tickCount;
      float jitterAmount = move * (sprinting ? SPRINT_JITTER : WALK_JITTER);
      float jitterX = (Mth.sin(time * 1.7F) + 0.6F * Mth.sin(time * 2.9F)) * jitterAmount;
      float jitterZ = (Mth.sin(time * 2.3F + 1.0F) + 0.6F * Mth.sin(time * 3.7F)) * jitterAmount;

      data.localOffset.slideToZero(0.3F);

      float twist = Mth.cos(limbSwing) * -(sprinting ? 22.0F : 12.0F) * move;
      float lean = (sprinting ? 16.0F : 8.0F) * move + step * (sprinting ? 5.0F : 3.0F);
      data.body.rotation.setSmoothness(0.6F).orientY(twist + 8.0F * dir).rotateX(lean);
      data.head.rotation.setSmoothness(0.5F)
         .orientX(data.headPitch - lean)
         .rotateY(Mth.wrapDegrees(data.headYaw - twist - 8.0F * dir));

      // reka z wlocznia: uniesiona przed soba, buja sie w rytm krokow i drzy
      mainArm.rotation.setSmoothness(0.5F)
         .orientX(RUN_ARM_X + swing * 0.5F + step * 4.0F + jitterX)
         .rotateZ(12.0F * dir + jitterZ)
         .rotateY(-10.0F * dir);
      mainForeArm.rotation.setSmoothness(0.5F).orientX(RUN_FORE_X + step * 5.0F + jitterX * 0.6F);

      // druga reka: macha przeciwnie do pierwszej i tez lekko drzy
      offArm.rotation.setSmoothness(0.5F)
         .orientX(-15.0F - swing + jitterX * 0.7F)
         .rotateZ(-8.0F * dir + jitterZ * 0.7F);
      offForeArm.rotation.setSmoothness(0.5F).orientX(-35.0F + (sprinting ? -10.0F : 0.0F) + jitterX * 0.5F);

      (rightHanded ? data.renderRightItemRotation : data.renderLeftItemRotation)
         .setSmoothness(0.4F)
         .orientX(sprinting ? RUN_ITEM_TILT_SPRINT : RUN_ITEM_TILT_WALK);
   }

   private static float thrustCurve(float swingProgress) {
      if (swingProgress <= 0.0F) {
         return 0.0F;
      } else if (swingProgress < 0.3F) {
         return -(swingProgress / 0.3F) * 0.35F;
      } else if (swingProgress < 0.65F) {
         float t = (swingProgress - 0.3F) / 0.34999996F;
         return Mth.lerp(t, -0.35F, 1.0F);
      } else {
         float t = (swingProgress - 0.65F) / 0.35000002F;
         return Mth.lerp(t, 1.0F, 0.0F);
      }
   }
}
