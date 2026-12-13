package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.AnimLayer;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.anim.bit.FistGuardBit;
import me.skaffy.mobends.anim.bit.PunchBit;
import net.minecraft.world.entity.HumanoidArm;

public final class PunchingAction extends AnimBit {
   private static final int PUNCH_TICKS = 10;
   private static final int GUARD_TICKS = 60;
   private final AnimLayer layerBase = new AnimLayer();
   private final FistGuardBit bitFistGuard = new FistGuardBit();
   private final PunchBit bitPunchLeft = new PunchBit(HumanoidArm.LEFT);
   private final PunchBit bitPunchRight = new PunchBit(HumanoidArm.RIGHT);
   private HumanoidArm punchingFist = HumanoidArm.LEFT;
   private float lastTicksAfterAttack;

   @Override
   public void perform(PlayerBendsData data) {
      float ticksAfterAttack = data.getTicksAfterAttack();
      if (ticksAfterAttack < this.lastTicksAfterAttack) {
         this.punchingFist = this.punchingFist == HumanoidArm.LEFT ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
      }

      this.lastTicksAfterAttack = ticksAfterAttack;
      if (ticksAfterAttack < 10.0F) {
         this.layerBase.playOrContinueBit(this.punchingFist == HumanoidArm.LEFT ? this.bitPunchLeft : this.bitPunchRight, data);
      } else if (ticksAfterAttack < 60.0F) {
         this.layerBase.playOrContinueBit(this.bitFistGuard, data);
      } else {
         this.layerBase.clearAnimation();
      }

      this.layerBase.perform(data);
   }
}
