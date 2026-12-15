package me.skaffy.mobends.anim;

import me.skaffy.client.mixin.FireworkRocketEntityAccessor;
import me.skaffy.mobends.math.SmoothOrient;
import me.skaffy.mobends.math.SmoothVec3;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PlayerBendsData {
   private static final double STILL_DEAD_ZONE = 0.0025;
   // Przy używaniu przedmiotu (łuk, trident, jedzenie) gracz idzie ~5x wolniej, więc próg "stoi" jest dużo niższy.
   private static final double STILL_DEAD_ZONE_USING_ITEM = 0.0001;
   private static final float USING_ITEM_WALK_BOOST = 2.5F;
   private static final float USING_ITEM_WALK_MAX = 0.6F;
   private final AbstractClientPlayer player;
   private final PlayerAnimator animator = new PlayerAnimator();
   public final BendsPart body = new BendsPart();
   public final BendsPart head = new BendsPart(this.body);
   public final BendsPart rightArm = new BendsPart(this.body);
   public final BendsPart leftArm = new BendsPart(this.body);
   public final BendsPart rightLeg = new BendsPart();
   public final BendsPart leftLeg = new BendsPart();
   public final BendsPart rightForeArm = new BendsPart(this.rightArm);
   public final BendsPart leftForeArm = new BendsPart(this.leftArm);
   public final BendsPart rightForeLeg = new BendsPart(this.rightLeg);
   public final BendsPart leftForeLeg = new BendsPart(this.leftLeg);
   public final BendsPart cape = new BendsPart(this.body);
   public final SmoothVec3 globalOffset = new SmoothVec3();
   public final SmoothVec3 localOffset = new SmoothVec3();
   public final SmoothOrient renderRotation = new SmoothOrient();
   public final SmoothOrient centerRotation = new SmoothOrient();
   public final SmoothOrient renderRightItemRotation = new SmoothOrient();
   public final SmoothOrient renderLeftItemRotation = new SmoothOrient();
   public float limbSwing;
   public float limbSwingAmount;
   public float swingProgress;
   public float headYaw;
   public float headPitch;
   private double positionX;
   private double positionY;
   private double positionZ;
   private double motionX;
   private double motionY;
   private double motionZ;
   private double prevMotionX;
   private double prevMotionY;
   private double prevMotionZ;
   private boolean onGround = true;
   private boolean climbing;
   private float climbingCycle;
   private float ticksInAir = 100.0F;
   private float ticksAfterTouchdown = 100.0F;
   private float ticksAfterAttack = 100.0F;
   private float ticksFalling = 100.0F;
   private boolean alreadyAttacked;
   private int currentAttack;
   private boolean fistPunchArm;
   private boolean sprintJumpLeg;
   private boolean sprintJumpLegSwitched;
   private float capeWavePhase;
   private float capeWaveSpeed;
   private float capeBend = 1.0F;
   private float capeLateral;
   private float rocketBoost;

   public PlayerBendsData(AbstractClientPlayer player) {
      this.player = player;
      this.positionX = player.getX();
      this.positionY = player.getY();
      this.motionY = this.prevMotionY = 1.0;
      this.positionZ = player.getZ();
      this.initRig();
   }

   private void initRig() {
      this.body.setPosition(0.0F, 12.0F, 0.0F);
      this.head.setPosition(0.0F, -12.0F, 0.0F);
      this.rightArm.setPosition(-5.0F, -10.0F, 0.0F);
      this.leftArm.setPosition(5.0F, -10.0F, 0.0F);
      this.rightLeg.setPosition(0.0F, 12.0F, 0.0F);
      this.leftLeg.setPosition(0.0F, 12.0F, 0.0F);
      this.rightForeArm.setPosition(0.0F, 4.0F, 2.0F);
      this.leftForeArm.setPosition(0.0F, 4.0F, 2.0F);
      this.rightForeLeg.setPosition(0.0F, 6.0F, -2.0F);
      this.leftForeLeg.setPosition(0.0F, 6.0F, -2.0F);
      this.cape.setPosition(0.0F, -12.0F, 0.0F);
   }

   public AbstractClientPlayer getPlayer() {
      return this.player;
   }

   public boolean isPoseHandled() {
      return this.animator.isHandled();
   }

   public void updateClient() {
      this.prevMotionX = this.motionX;
      this.prevMotionY = this.motionY;
      this.prevMotionZ = this.motionZ;
      this.motionX = this.player.getX() - this.positionX;
      this.motionY = this.player.getY() - this.positionY;
      this.motionZ = this.player.getZ() - this.positionZ;
      this.positionX = this.player.getX();
      this.positionY = this.player.getY();
      this.positionZ = this.player.getZ();
      boolean groundedNow = this.calcOnGround();
      if (groundedNow && !this.onGround) {
         this.onTouchdown();
         this.onGround = true;
      }

      boolean launched = this.prevMotionY <= 0.0 && this.motionY - this.prevMotionY > 0.4 && this.ticksInAir > 2.0F;
      if (!groundedNow && this.onGround || launched) {
         this.onLiftoff();
         this.onGround = false;
      }

      if (this.calcClimbing()) {
         this.climbingCycle = this.climbingCycle + (float)this.motionY * 2.6F;
         this.climbing = true;
      } else {
         this.climbing = false;
      }

      if (this.player.isSwinging()) {
         if (!this.alreadyAttacked || this.ticksAfterAttack > 5.0F) {
            this.onAttack();
            this.alreadyAttacked = true;
         }
      } else {
         this.alreadyAttacked = false;
      }
   }

   private void onTouchdown() {
      this.ticksAfterTouchdown = 0.0F;
      this.ticksFalling = 0.0F;
   }

   private void onLiftoff() {
      this.ticksInAir = 0.0F;
      if (!this.sprintJumpLegSwitched) {
         this.sprintJumpLeg = !this.sprintJumpLeg;
         this.sprintJumpLegSwitched = true;
      }
   }

   private void onAttack() {
      if (this.player.getMainHandItem().isEmpty()) {
         this.fistPunchArm = !this.fistPunchArm;
         this.ticksAfterAttack = 0.0F;
      } else if (!(this.ticksAfterAttack <= 6.0F)) {
         this.currentAttack = switch (this.currentAttack) {
            case 1 -> 2;
            case 2 -> 3;
            case 3 -> 4;
            case 4 -> this.player.isPassenger() ? 1 : 5;
            default -> 1;
         };
         this.ticksAfterAttack = 0.0F;
      }
   }

   public void updateRender() {
      float partialTicks = BendsTicker.partialTicks;
      float ticksPerFrame = BendsTicker.ticksPerFrame;
      this.sampleVanillaInputs(partialTicks);
      if (this.isOnGround()) {
         this.ticksAfterTouchdown += ticksPerFrame;
      } else {
         this.ticksInAir += ticksPerFrame;
         this.ticksFalling = this.motionY < 0.0 ? this.ticksFalling + ticksPerFrame : 0.0F;
      }

      this.ticksAfterAttack += ticksPerFrame;
      if (this.ticksAfterAttack > 20.0F) {
         this.currentAttack = 0;
      }

      if (this.motionY < 0.0) {
         this.sprintJumpLegSwitched = false;
      }

      if (!this.sprintJumpLegSwitched && this.motionY > 0.0) {
         this.sprintJumpLeg = !this.sprintJumpLeg;
         this.sprintJumpLegSwitched = true;
      }

      this.capeWavePhase = this.capeWavePhase + this.capeWaveSpeed * ticksPerFrame;
      if (this.capeWavePhase > 380.0F) {
         this.capeWavePhase -= 380.0F;
      }

      float boostTarget = this.isRocketBoosting() ? 1.0F : 0.0F;
      float boostRate = boostTarget > this.rocketBoost ? 0.3F : 0.12F;
      this.rocketBoost = Mth.approach(this.rocketBoost, boostTarget, boostRate * ticksPerFrame);
      this.advanceEasing(ticksPerFrame);
      SmoothVec3 lastGlobal = new SmoothVec3(this.globalOffset);
      SmoothVec3 lastLocal = new SmoothVec3(this.localOffset);
      this.animator.perform(this);
      this.globalOffset.limitDistanceTo(lastGlobal, 10.0F);
      this.localOffset.limitDistanceTo(lastLocal, 10.0F);
   }

   private void sampleVanillaInputs(float partialTicks) {
      this.limbSwing = this.player.walkAnimation.position(partialTicks);
      this.limbSwingAmount = this.player.walkAnimation.speed(partialTicks);
      if (this.player.isUsingItem() && !this.isStillHorizontally()) {
         // Podczas naciągania łuku / rzutu gracz jest spowolniony (~20%), więc wanilla daje
         // minimalną amplitudę kroku. Wzmacniamy ją, żeby wyszedł wolny, ale widoczny chód.
         this.limbSwingAmount = Math.min(this.limbSwingAmount * USING_ITEM_WALK_BOOST, USING_ITEM_WALK_MAX);
      }

      this.swingProgress = this.player.getSwingAnimation(partialTicks);
      float bodyRot = Mth.rotLerp(partialTicks, this.player.yBodyRotO, this.player.yBodyRot);
      float headRot = Mth.rotLerp(partialTicks, this.player.yHeadRotO, this.player.yHeadRot);
      this.headYaw = Mth.wrapDegrees(headRot - bodyRot);
      this.headPitch = Mth.lerp(partialTicks, this.player.xRotO, this.player.getXRot());
   }

   private void advanceEasing(float ticksPerFrame) {
      this.head.update(ticksPerFrame);
      this.body.update(ticksPerFrame);
      this.rightArm.update(ticksPerFrame);
      this.leftArm.update(ticksPerFrame);
      this.rightLeg.update(ticksPerFrame);
      this.leftLeg.update(ticksPerFrame);
      this.rightForeArm.update(ticksPerFrame);
      this.leftForeArm.update(ticksPerFrame);
      this.rightForeLeg.update(ticksPerFrame);
      this.leftForeLeg.update(ticksPerFrame);
      this.cape.update(ticksPerFrame);
      this.globalOffset.update(ticksPerFrame);
      this.localOffset.update(ticksPerFrame);
      this.renderRotation.update(ticksPerFrame);
      this.centerRotation.update(ticksPerFrame);
      this.renderRightItemRotation.update(ticksPerFrame);
      this.renderLeftItemRotation.update(ticksPerFrame);
   }

   public double getMotionY() {
      return this.motionY;
   }

   public float getCapeWavePhase() {
      return this.capeWavePhase;
   }

   public float getRocketBoost() {
      return this.rocketBoost;
   }

   private boolean isRocketBoosting() {
      if (!this.player.isFallFlying()) {
         return false;
      } else {
         for (FireworkRocketEntity rocket : this.player.level().getEntitiesOfClass(FireworkRocketEntity.class, this.player.getBoundingBox().inflate(2.0))) {
            if (((FireworkRocketEntityAccessor)rocket).mobends$attachedToEntity() == this.player) {
               return true;
            }
         }

         return false;
      }
   }

   public void setCapeWaveSpeed(float speed) {
      this.capeWaveSpeed = speed;
   }

   public float getCapeBend() {
      return this.capeBend;
   }

   public void setCapeBend(float bend) {
      this.capeBend = bend;
   }

   public float getCapeLateral() {
      return this.capeLateral;
   }

   public void setCapeLateral(float lateral) {
      this.capeLateral = lateral;
   }

   public double getInterpolatedMotionMagnitude() {
      return interpolate(length(this.prevMotionX, this.prevMotionY, this.prevMotionZ), length(this.motionX, this.motionY, this.motionZ));
   }

   public double getInterpolatedXZMotionMagnitude() {
      return interpolate(length(this.prevMotionX, 0.0, this.prevMotionZ), length(this.motionX, 0.0, this.motionZ));
   }

   public double getForwardMomentum() {
      if (this.isStillHorizontally()) {
         return 0.0;
      } else {
         Vec3 forward = this.horizontalLook();
         return forward.x * this.motionX + forward.z * this.motionZ;
      }
   }

   public double getSidewaysMomentum() {
      if (this.isStillHorizontally()) {
         return 0.0;
      } else {
         Vec3 forward = this.horizontalLook();
         return -forward.z * this.motionX + forward.x * this.motionZ;
      }
   }

   private Vec3 horizontalLook() {
      Vec3 look = this.player.getLookAngle();
      Vec3 flat = new Vec3(look.x, 0.0, look.z);
      return flat.lengthSqr() < 1.0E-7 ? new Vec3(0.0, 0.0, 1.0) : flat.normalize();
   }

   private static double length(double x, double y, double z) {
      return Math.sqrt(x * x + y * y + z * z);
   }

   private static double interpolate(double previous, double current) {
      return previous + (current - previous) * BendsTicker.partialTicks;
   }

   public double getPrevMotionY() {
      return this.prevMotionY;
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   public boolean isClimbing() {
      return this.climbing;
   }

   public float getClimbingCycle() {
      return this.climbingCycle;
   }

   public float getTicksInAir() {
      return this.ticksInAir;
   }

   public float getTicksAfterTouchdown() {
      return this.ticksAfterTouchdown;
   }

   public float getTicksAfterAttack() {
      return this.ticksAfterAttack;
   }

   public float getTicksFalling() {
      return this.ticksFalling;
   }

   public int getCurrentAttack() {
      return this.currentAttack;
   }

   public boolean getFistPunchArm() {
      return this.fistPunchArm;
   }

   public boolean getSprintJumpLeg() {
      return this.sprintJumpLeg;
   }

   public boolean isStillHorizontally() {
      double threshold = this.player.isUsingItem() ? STILL_DEAD_ZONE_USING_ITEM : STILL_DEAD_ZONE;
      return this.motionX * this.motionX + this.motionZ * this.motionZ < threshold;
   }

   public boolean isFlying() {
      return this.player.getAbilities().flying;
   }

   public boolean isDrawingBow() {
      if (!this.player.isUsingItem()) {
         return false;
      } else {
         ItemStack inUse = this.player.getUseItem();
         return !inUse.isEmpty() && inUse.getUseAnimation() == ItemUseAnimation.BOW;
      }
   }

   public boolean isUnderwater() {
      if (!this.player.isInWater()) {
         return false;
      } else {
         BlockPos above = BlockPos.containing(this.player.getX(), this.player.getY() + 2.0, this.player.getZ());
         return this.player.level().getFluidState(above).is(FluidTags.WATER);
      }
   }

   private boolean calcOnGround() {
      Level level = this.player.level();
      BlockPos pos = BlockPos.containing(this.player.getX(), this.player.getY(), this.player.getZ());
      if (!(this.motionY <= 0.0)
         || !(level.getBlockState(pos).getBlock() instanceof StairBlock) && !(level.getBlockState(pos.below()).getBlock() instanceof StairBlock)) {
         AABB probe = this.player.getBoundingBox().move(0.0, -0.125, 0.0);
         return !level.noCollision(this.player, probe);
      } else {
         return true;
      }
   }

   private boolean calcClimbing() {
      if (this.player.onClimbable() && !this.isOnGround()) {
         BlockPos pos = BlockPos.containing(this.player.getX(), this.player.getY(), this.player.getZ());
         Level level = this.player.level();
         return isClimbable(level.getBlockState(pos)) || isClimbable(level.getBlockState(pos.below())) || isClimbable(level.getBlockState(pos.below(2)));
      } else {
         return false;
      }
   }

   private static boolean isClimbable(BlockState state) {
      return state.is(BlockTags.CLIMBABLE);
   }

   public float getClimbingRotation() {
      return this.getLadderFacing().toYRot() + 180.0F;
   }

   private Direction getLadderFacing() {
      BlockPos pos = BlockPos.containing(this.player.getX(), this.player.getY(), this.player.getZ());
      Level level = this.player.level();
      Direction facing = climbableFacing(level.getBlockState(pos));
      if (facing == Direction.NORTH) {
         facing = climbableFacing(level.getBlockState(pos.below()));
      }

      if (facing == Direction.NORTH) {
         facing = climbableFacing(level.getBlockState(pos.below(2)));
      }

      return facing;
   }

   private static Direction climbableFacing(BlockState state) {
      return state.getBlock() instanceof LadderBlock ? (Direction)state.getValue(LadderBlock.FACING) : Direction.NORTH;
   }

   public float getLedgeHeight() {
      float clientY = (float)(this.player.getY() + (this.player.getY() - this.player.yOld) * BendsTicker.partialTicks);
      BlockPos pos = BlockPos.containing(this.player.getX(), this.player.getY(), this.player.getZ());
      Level level = this.player.level();
      if (!isClimbable(level.getBlockState(pos.above(2)))) {
         if (!isClimbable(level.getBlockState(pos.above()))) {
            return !isClimbable(level.getBlockState(pos)) ? clientY - (int)clientY + 2.0F : clientY - (int)clientY + 1.0F;
         } else {
            return clientY - (int)clientY;
         }
      } else {
         return -2.0F;
      }
   }

   public Vec3 lookVector() {
      return this.player.getLookAngle();
   }
}
