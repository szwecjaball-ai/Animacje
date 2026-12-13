package me.skaffy.mobends.math;

public final class SmoothOrient {
   private static final float PI = (float) Math.PI;
   private final Quat start = new Quat();
   private final Quat end = new Quat();
   private final Quat smooth = new Quat();
   private float progress = 1.0F;
   private float smoothness = 1.0F;

   public Quat getEnd() {
      return this.end;
   }

   public Quat getSmooth() {
      return this.smooth;
   }

   public void set(SmoothOrient other) {
      this.start.set(other.start);
      this.end.set(other.end);
      this.smooth.set(other.smooth);
      this.progress = other.progress;
   }

   public SmoothOrient setSmoothness(float smoothness) {
      this.smoothness = smoothness;
      return this;
   }

   public SmoothOrient orient(float angle, float x, float y, float z) {
      this.start.set(this.smooth);
      this.end.setFromAxisAngle(x, y, z, angle / 180.0F * (float) Math.PI);
      this.progress = 0.0F;
      this.updateSmooth();
      return this;
   }

   public SmoothOrient orientX(float angle) {
      return this.orient(angle, 1.0F, 0.0F, 0.0F);
   }

   public SmoothOrient orientY(float angle) {
      return this.orient(angle, 0.0F, 1.0F, 0.0F);
   }

   public SmoothOrient orientZ(float angle) {
      return this.orient(angle, 0.0F, 0.0F, 1.0F);
   }

   public SmoothOrient orientInstant(float angle, float x, float y, float z) {
      this.end.setFromAxisAngle(x, y, z, angle / 180.0F * (float) Math.PI);
      this.start.set(this.end);
      this.smooth.set(this.end);
      return this;
   }

   public SmoothOrient orientInstantX(float angle) {
      return this.orientInstant(angle, 1.0F, 0.0F, 0.0F);
   }

   public SmoothOrient orientInstantY(float angle) {
      return this.orientInstant(angle, 0.0F, 1.0F, 0.0F);
   }

   public SmoothOrient orientInstantZ(float angle) {
      return this.orientInstant(angle, 0.0F, 0.0F, 1.0F);
   }

   public SmoothOrient rotate(float angle, float x, float y, float z) {
      this.end.rotate(x, y, z, angle / 180.0F * (float) Math.PI);
      this.updateSmooth();
      return this;
   }

   public SmoothOrient rotateX(float angle) {
      return this.rotate(angle, 1.0F, 0.0F, 0.0F);
   }

   public SmoothOrient rotateY(float angle) {
      return this.rotate(angle, 0.0F, 1.0F, 0.0F);
   }

   public SmoothOrient rotateZ(float angle) {
      return this.rotate(angle, 0.0F, 0.0F, 1.0F);
   }

   public SmoothOrient rotateInstant(float angle, float x, float y, float z) {
      Quat rotation = new Quat();
      rotation.setFromAxisAngle(x, y, z, angle / 180.0F * (float) Math.PI);
      Quat.mul(rotation, this.end, this.end);
      this.start.set(this.end);
      this.smooth.set(this.end);
      return this;
   }

   public SmoothOrient rotateInstantY(float angle) {
      return this.rotateInstant(angle, 0.0F, 1.0F, 0.0F);
   }

   public SmoothOrient localRotate(float angle, float x, float y, float z) {
      Quat rotation = new Quat();
      rotation.setFromAxisAngle(x, y, z, angle / 180.0F * (float) Math.PI);
      Quat.mul(this.end, rotation, this.end);
      this.updateSmooth();
      return this;
   }

   public SmoothOrient localRotateX(float angle) {
      return this.localRotate(angle, 1.0F, 0.0F, 0.0F);
   }

   public SmoothOrient localRotateY(float angle) {
      return this.localRotate(angle, 0.0F, 1.0F, 0.0F);
   }

   public SmoothOrient localRotateZ(float angle) {
      return this.localRotate(angle, 0.0F, 0.0F, 1.0F);
   }

   public SmoothOrient orientZero() {
      this.start.set(this.smooth);
      this.end.setIdentity();
      this.progress = 0.0F;
      this.updateSmooth();
      return this;
   }

   public SmoothOrient identity() {
      this.start.setIdentity();
      this.end.setIdentity();
      this.smooth.setIdentity();
      this.progress = 1.0F;
      return this;
   }

   public SmoothOrient finish() {
      this.smooth.set(this.end);
      this.start.set(this.end);
      this.progress = 1.0F;
      this.updateSmooth();
      return this;
   }

   public void update(float ticksPerFrame) {
      this.progress = Math.min(this.progress + ticksPerFrame * this.smoothness, 1.0F);
      this.updateSmooth();
   }

   private void updateSmooth() {
      this.smooth
         .set(
            this.start.x + (this.end.x - this.start.x) * this.progress,
            this.start.y + (this.end.y - this.start.y) * this.progress,
            this.start.z + (this.end.z - this.start.z) * this.progress,
            this.start.w + (this.end.w - this.start.w) * this.progress
         );
      this.smooth.normalise();
   }
}
