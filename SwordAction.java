package me.skaffy.mobends.anim.bit.item;

import java.util.List;
import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.AnimLayer;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.anim.bit.AttackStanceBit;
import me.skaffy.mobends.anim.bit.AttackStanceSprintBit;
import me.skaffy.mobends.anim.bit.SlashInwardBit;
import me.skaffy.mobends.anim.bit.SlashSweepBit;
import me.skaffy.mobends.anim.bit.SlashUpBit;
import me.skaffy.mobends.anim.bit.WhirlSlashBit;

public final class SwordAction extends AnimBit {
   private static final int COMBO_CLEAR_TICKS = 20;
   private static final int SLASH_TICKS = 10;
   private static final int STANCE_TICKS = 60;
   private final List<AnimBit> moves = List.of(new SlashUpBit(), SlashSweepBit.down(), new SlashInwardBit(), SlashSweepBit.outward(), new WhirlSlashBit());
   private final AnimLayer layerBase = new AnimLayer();
   private final AttackStanceBit bitAttackStance = new AttackStanceBit();
   private final AttackStanceSprintBit bitAttackStanceSprint = new AttackStanceSprintBit();
   private float lastTicksAfterAttack;
   private int moveId;

   @Override
   public void perform(PlayerBendsData data) {
      float ticksAfterAttack = data.getTicksAfterAttack();
      if (ticksAfterAttack < this.lastTicksAfterAttack) {
         this.nextMove(data);
      }

      this.lastTicksAfterAttack = ticksAfterAttack;
      if (ticksAfterAttack > 20.0F) {
         this.moveId = 0;
      }

      if (ticksAfterAttack >= 10.0F) {
         if (!(ticksAfterAttack < 60.0F) || !data.isOnGround()) {
            this.layerBase.clearAnimation();
         } else if (data.getPlayer().isSprinting()) {
            this.layerBase.playOrContinueBit(this.bitAttackStanceSprint, data);
         } else if (data.isStillHorizontally()) {
            this.layerBase.playOrContinueBit(this.bitAttackStance, data);
         } else {
            this.layerBase.clearAnimation();
         }
      }

      this.layerBase.perform(data);
   }

   private void nextMove(PlayerBendsData data) {
      this.layerBase.playBit(this.moves.get(this.moveId), data);
      this.moveId = (this.moveId + 1) % this.moves.size();
   }
}
