package me.skaffy.mobends.anim;

import org.jetbrains.annotations.Nullable;

public final class AnimLayer {
   @Nullable
   private AnimBit performedBit;

   public void playBit(AnimBit bit, PlayerBendsData data) {
      this.performedBit = bit;
      bit.onPlay(data);
   }

   public void playOrContinueBit(AnimBit bit, PlayerBendsData data) {
      if (this.performedBit != bit) {
         this.playBit(bit, data);
      }
   }

   public void perform(PlayerBendsData data) {
      if (this.performedBit != null) {
         this.performedBit.perform(data);
      }
   }

   public void clearAnimation() {
      this.performedBit = null;
   }

   public boolean isPlaying() {
      return this.performedBit != null;
   }
}
