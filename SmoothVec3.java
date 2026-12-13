package me.skaffy.mobends.math;

public final class SmoothVec3 {
   private float startX;
   private float startY;
   private float startZ;
   private float endX;
   private float endY;
   private float endZ;
   private float smoothX = 1.0F;
   private float smoothY = 1.0F;
   private float smoothZ = 1.0F;
   private float doneX;
   private float doneY;
   private float doneZ;

   public SmoothVec3() {
   }

   public SmoothVec3(SmoothVec3 src) {
      this.set(src);
   }

   public void slideTo(float x, float y, float z, float smoothness) {
      if (this.endX != x || this.endY != y || this.endZ != z) {
         this.startX = this.getX();
         this.startY = this.getY();
         this.startZ = this.getZ();
         this.endX = x;
         this.endY = y;
         this.endZ = z;
         this.doneX = this.doneY = this.doneZ = 0.0F;
      }

      this.smoothX = this.smoothY = this.smoothZ = smoothness;
   }

   public void slideToZero(float smoothness) {
      this.slideTo(0.0F, 0.0F, 0.0F, smoothness);
   }

   public void slideX(float x, float smoothness) {
      if (this.endX != x) {
         this.startX = this.getX();
         this.endX = x;
         this.doneX = 0.0F;
      }

      this.smoothX = smoothness;
   }

   public void slideY(float y, float smoothness) {
      if (this.endY != y) {
         this.startY = this.getY();
         this.endY = y;
         this.doneY = 0.0F;
      }

      this.smoothY = smoothness;
   }

   public void slideZ(float z, float smoothness) {
      if (this.endZ != z) {
         this.startZ = this.getZ();
         this.endZ = z;
         this.doneZ = 0.0F;
      }

      this.smoothZ = smoothness;
   }

   public void slideY(float y) {
      this.slideY(y, 0.6F);
   }

   public void slideZ(float z) {
      this.slideZ(z, 0.6F);
   }

   public void setY(float y) {
      this.startY = y;
      this.endY = y;
      this.doneY = 1.0F;
   }

   public void set(float x, float y, float z) {
      this.startX = this.endX = x;
      this.startY = this.endY = y;
      this.startZ = this.endZ = z;
      this.doneX = this.doneY = this.doneZ = 1.0F;
   }

   public void set(SmoothVec3 other) {
      this.startX = other.startX;
      this.startY = other.startY;
      this.startZ = other.startZ;
      this.endX = other.endX;
      this.endY = other.endY;
      this.endZ = other.endZ;
      this.smoothX = other.smoothX;
      this.smoothY = other.smoothY;
      this.smoothZ = other.smoothZ;
      this.doneX = other.doneX;
      this.doneY = other.doneY;
      this.doneZ = other.doneZ;
   }

   public void limitDistanceTo(SmoothVec3 other, float maxDistance) {
      float dx = this.endX - other.endX;
      float dy = this.endY - other.endY;
      float dz = this.endZ - other.endZ;
      float sqDist = dx * dx + dy * dy + dz * dz;
      if (sqDist > maxDistance * maxDistance) {
         float len = (float)Math.sqrt(sqDist);
         dx /= len;
         dy /= len;
         dz /= len;
         this.endX = other.endX + dx * maxDistance;
         this.endY = other.endY + dy * maxDistance;
         this.endZ = other.endZ + dz * maxDistance;
      }
   }

   public float getX() {
      return this.startX + (this.endX - this.startX) * this.doneX;
   }

   public float getY() {
      return this.startY + (this.endY - this.startY) * this.doneY;
   }

   public float getZ() {
      return this.startZ + (this.endZ - this.startZ) * this.doneZ;
   }

   public void update(float ticksPerFrame) {
      this.doneX = Math.min(this.doneX + ticksPerFrame * this.smoothX, 1.0F);
      this.doneY = Math.min(this.doneY + ticksPerFrame * this.smoothY, 1.0F);
      this.doneZ = Math.min(this.doneZ + ticksPerFrame * this.smoothZ, 1.0F);
   }
}
