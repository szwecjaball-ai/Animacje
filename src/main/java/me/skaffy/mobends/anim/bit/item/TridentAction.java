package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class SpearAction extends AnimBit {
   private static final float WIND_UP = 0.3F;
   private static final float EXTENDED = 0.65F;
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

   /** Bieg lub marsz z włócznią niesioną w ręce: nogi zostają z bazowej animacji, ręce i tułów dostosowane. */
   private void performRun(PlayerBendsData data) {
      boolean sprinting = data.getPlayer().isSprinting();
      boolean rightHanded = this.actionHand == HumanoidArm.RIGHT;
      float dir = rightHanded ? 1.0F : -1.0F;
      BendsPart mainArm = rightHanded ? data.rightArm : data.leftArm;
      BendsPart offArm = rightHanded ? data.leftArm : data.rightArm;
      BendsPart mainForeArm = rightHanded ? data.rightForeArm : data.leftForeArm;
      BendsPart offForeArm = rightHanded ? data.leftForeArm : data.rightForeArm;

      float limbSwing = data.limbSwing * 0.6662F * (sprinting ? 0.8F : 1.0F);
      float armAmount = data.limbSwingAmount / (float) Math.PI * 180.0F * (sprinting ? 1.1F : 0.5F);
      float step = Mth.cos(limbSwing * 2.0F);

      data.localOffset.slideToZero(0.3F);

      // tułów: lżejszy skręt niż przy zwykłym biegu i lekkie pochylenie do przodu
      float twist = Mth.cos(limbSwing) * -(sprinting ? 22.0F : 12.0F);
      float lean = (sprinting ? 16.0F : 8.0F) + step * (sprinting ? 5.0F : 3.0F);
      data.body.rotation.setSmoothness(0.6F).orientY(twist + 8.0F * dir).rotateX(lean);
      data.head.rotation.setSmoothness(0.5F)
         .orientX(data.headPitch - lean)
         .rotateY(Mth.wrapDegrees(data.headYaw - twist - 8.0F * dir));

      // ręka z włócznią: trzymana przed sobą, buja się tylko lekko w rytm kroków
      mainArm.rotation.setSmoothness(0.6F).orientX(-40.0F + step * 4.0F).rotateZ(12.0F * dir).rotateY(-10.0F * dir);
      mainForeArm.rotation.setSmoothness(0.6F).orientX(-50.0F + step * 4.0F);

      // druga ręka: normalnie macha, ale mniej, i podtrzymuje drzewce
      float offPhase = rightHanded ? 0.0F : (float) Math.PI;
      float offSwing = Mth.cos(limbSwing + offPhase) * armAmount * 0.7F;
      offArm.rotation.setSmoothness(0.7F).orientX(-15.0F + offSwing).rotateZ(-8.0F * dir);
      offForeArm.rotation.setSmoothness(0.6F).orientX(-35.0F + (sprinting ? -10.0F : 0.0F));

      // włócznia pochylona do przodu
      (rightHanded ? data.renderRightItemRotation : data.renderLeftItemRotation).setSmoothness(0.4F).orientX(sprinting ? 55.0F : 40.0F);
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
