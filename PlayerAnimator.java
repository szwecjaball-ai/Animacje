package me.skaffy.mobends.anim;

import me.skaffy.mobends.anim.bit.CapeBit;
import me.skaffy.mobends.anim.bit.ElytraBit;
import me.skaffy.mobends.anim.bit.FallingBit;
import me.skaffy.mobends.anim.bit.FlyingBit;
import me.skaffy.mobends.anim.bit.JumpBit;
import me.skaffy.mobends.anim.bit.LadderClimbBit;
import me.skaffy.mobends.anim.bit.SittingBit;
import me.skaffy.mobends.anim.bit.SleepingBit;
import me.skaffy.mobends.anim.bit.SneakBit;
import me.skaffy.mobends.anim.bit.SprintBit;
import me.skaffy.mobends.anim.bit.SprintJumpBit;
import me.skaffy.mobends.anim.bit.StandBit;
import me.skaffy.mobends.anim.bit.SwimBit;
import me.skaffy.mobends.anim.bit.WalkBit;
import me.skaffy.mobends.anim.bit.item.ActionController;
import net.minecraft.client.player.AbstractClientPlayer;

public final class PlayerAnimator {
   private final AnimLayer layerBase = new AnimLayer();
   private final AnimLayer layerSneak = new AnimLayer();
   private final AnimLayer layerCape = new AnimLayer();
   private final ActionController actionController = new ActionController();
   private final StandBit bitStand = new StandBit();
   private final WalkBit bitWalk = new WalkBit();
   private final SprintBit bitSprint = new SprintBit();
   private final JumpBit bitJump = new JumpBit();
   private final SprintJumpBit bitSprintJump = new SprintJumpBit();
   private final SneakBit bitSneak = new SneakBit();
   private final SwimBit bitSwimming = new SwimBit();
   private final LadderClimbBit bitLadderClimb = new LadderClimbBit();
   private final FallingBit bitFalling = new FallingBit();
   private final SleepingBit bitSleeping = new SleepingBit();
   private final SittingBit bitSitting = new SittingBit();
   private final FlyingBit bitFlying = new FlyingBit();
   private final ElytraBit bitElytra = new ElytraBit();
   private final CapeBit bitCape = new CapeBit();
   private boolean handled;

   public boolean isHandled() {
      return this.handled;
   }

   public void perform(PlayerBendsData data) {
      AbstractClientPlayer player = data.getPlayer();
      if (isUnsupportedState(player)) {
         this.handled = false;
         this.layerBase.clearAnimation();
         this.layerSneak.clearAnimation();
         this.layerCape.clearAnimation();
         this.actionController.clearAction();
      } else {
         this.handled = true;
         this.layerCape.playOrContinueBit(this.bitCape, data);
         boolean poseArms = this.selectBaseBit(data, player);
         data.renderRightItemRotation.orientZero();
         data.renderLeftItemRotation.orientZero();
         this.layerBase.perform(data);
         this.layerSneak.perform(data);
         if (poseArms) {
            this.actionController.perform(data);
         } else {
            this.actionController.clearAction();
         }

         this.layerCape.perform(data);
      }
   }

   private boolean selectBaseBit(PlayerBendsData data, AbstractClientPlayer player) {
      if (player.isSleeping()) {
         this.layerBase.playOrContinueBit(this.bitSleeping, data);
         this.layerSneak.clearAnimation();
         return false;
      } else if (player.isPassenger()) {
         this.layerBase.playOrContinueBit(this.bitSitting, data);
         this.layerSneak.clearAnimation();
         return true;
      } else if (player.isFallFlying()) {
         this.layerBase.playOrContinueBit(this.bitElytra, data);
         this.layerSneak.clearAnimation();
         return false;
      } else if (data.isFlying()) {
         this.layerBase.playOrContinueBit(this.bitFlying, data);
         this.layerSneak.clearAnimation();
         return true;
      } else if (data.isClimbing()) {
         this.layerBase.playOrContinueBit(this.bitLadderClimb, data);
         this.layerSneak.clearAnimation();
         return true;
      } else if (player.isVisuallySwimming()) {
         this.layerBase.playOrContinueBit(this.bitSwimming, data);
         this.layerSneak.clearAnimation();
         return true;
      } else {
         boolean grounded = data.isOnGround() || player.isInWater();
         if (grounded && !(data.getTicksAfterTouchdown() < 1.0F)) {
            if (data.isStillHorizontally()) {
               this.layerBase.playOrContinueBit(this.bitStand, data);
            } else if (player.isSprinting()) {
               this.layerBase.playOrContinueBit(this.bitSprint, data);
            } else {
               this.layerBase.playOrContinueBit(this.bitWalk, data);
            }

            if (player.isCrouching()) {
               this.layerSneak.playOrContinueBit(this.bitSneak, data);
            } else {
               this.layerSneak.clearAnimation();
            }

            return true;
         } else {
            if (data.getTicksFalling() > 10.0F) {
               this.layerBase.playOrContinueBit(this.bitFalling, data);
            } else if (player.isSprinting()) {
               this.layerBase.playOrContinueBit(this.bitSprintJump, data);
            } else {
               this.layerBase.playOrContinueBit(this.bitJump, data);
            }

            this.layerSneak.clearAnimation();
            return true;
         }
      }
   }

   private static boolean isUnsupportedState(AbstractClientPlayer player) {
      return player.isAutoSpinAttack() || player.isSpectator();
   }
}
