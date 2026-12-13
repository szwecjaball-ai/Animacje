package me.skaffy.mobends.anim;

public final class Tween {
   private Tween() {
   }

   public static double easeInOut(double a, double power) {
      if (a < 0.5) {
         a = Math.pow(a * 2.0, power) / 2.0;
      } else {
         a = 1.0 - Math.pow((1.0 - a) * 2.0, power) / 2.0;
      }

      return a;
   }
}
