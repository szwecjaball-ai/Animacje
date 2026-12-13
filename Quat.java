package me.skaffy.mobends.math;

public final class Quat {
   public float x;
   public float y;
   public float z;
   public float w;

   public Quat(float x, float y, float z, float w) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.w = w;
   }

   public Quat() {
      this(0.0F, 0.0F, 0.0F, 1.0F);
   }

   public void set(float x, float y, float z, float w) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.w = w;
   }

   public void set(Quat other) {
      this.set(other.x, other.y, other.z, other.w);
   }

   public void setIdentity() {
      this.set(0.0F, 0.0F, 0.0F, 1.0F);
   }

   public void normalise() {
      float length = (float)Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z + this.w * this.w);
      if (length != 0.0F) {
         float inv = 1.0F / length;
         this.x *= inv;
         this.y *= inv;
         this.z *= inv;
         this.w *= inv;
      }
   }

   public void setFromAxisAngle(float ax, float ay, float az, float angle) {
      float n = (float)Math.sqrt(ax * ax + ay * ay + az * az);
      float s = (float)(Math.sin(0.5 * angle) / n);
      this.x = ax * s;
      this.y = ay * s;
      this.z = az * s;
      this.w = (float)Math.cos(0.5 * angle);
   }

   public void rotate(float ax, float ay, float az, float angle) {
      float n = (float)Math.sqrt(ax * ax + ay * ay + az * az);
      float s = (float)(Math.sin(0.5 * angle) / n);
      mul(ax * s, ay * s, az * s, (float)Math.cos(0.5 * angle), this.x, this.y, this.z, this.w, this);
   }

   public static Quat mul(Quat left, Quat right, Quat dest) {
      return mul(left.x, left.y, left.z, left.w, right.x, right.y, right.z, right.w, dest);
   }

   public static Quat mul(float x1, float y1, float z1, float w1, float x2, float y2, float z2, float w2, Quat dest) {
      dest.set(
         x1 * w2 + w1 * x2 + y1 * z2 - z1 * y2,
         y1 * w2 + w1 * y2 + z1 * x2 - x1 * z2,
         z1 * w2 + w1 * z2 + x1 * y2 - y1 * x2,
         w1 * w2 - x1 * x2 - y1 * y2 - z1 * z2
      );
      return dest;
   }
}
