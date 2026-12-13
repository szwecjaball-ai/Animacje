package me.skaffy.mobends.anim;

import me.skaffy.mobends.math.SmoothOrient;

public final class BendsPart {
   public float posX;
   public float posY;
   public float posZ;
   public final SmoothOrient rotation = new SmoothOrient();
   public final BendsPart parent;

   public BendsPart(BendsPart parent) {
      this.parent = parent;
   }

   public BendsPart() {
      this(null);
   }

   public void setPosition(float x, float y, float z) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
   }

   public void update(float ticksPerFrame) {
      this.rotation.update(ticksPerFrame);
   }
}
