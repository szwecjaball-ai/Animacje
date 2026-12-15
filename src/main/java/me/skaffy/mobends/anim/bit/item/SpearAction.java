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
      BendsPart
