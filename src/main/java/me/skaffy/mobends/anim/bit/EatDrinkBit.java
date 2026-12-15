package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public final class EatDrinkBit extends AnimBit {
   // Wszystkie katy w stopniach. Wieksza liczba = reka wyzej / blizej glowy.
   private static final float ARM_X = 30.0F;
   private static final float ARM_Z = 3.0F;
   private static final float FORE_MIN = 35.0F;
   private static final float FORE_MAX = 55.0F;
   private static final float SPEED = 0.4F;
   // Ile tickow reka idzie do ust, zanim zacznie sie ruch jedzenia
   private static final float BRING_UP_TICKS = 7.0F;
   // Glowa przy jedzeniu
   private static final float HEAD_WIGGLE = 5.0F;
   private static final float HEAD_TURN = 15.0F;

   @Override
   public void perform(PlayerBendsData data) {
      AbstractClientPlayer player = data.getPlayer();
      if (!player.isUsingItem()) {
         return;
      }

      String use = player.getUseItem().getUseAnimation().name();
      boolean drink = use.equals("DRINK");
      if (!drink && !use.equals("EAT")) {
         return;
      }

      boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
      boolean mainHand = player.getUsedItemHand() == InteractionHand.MAIN_HAND;
      boolean useRight = mainHand == rightHanded;
      float side = useRight ? 1.0F : -1.0F;
      BendsPart arm = useRight ? data.rightArm : data.leftArm;
      BendsPart foreArm = useRight ? data.rightForeArm : data.leftForeArm;

      // 0..1: plynne podnoszenie reki na poczatku
      float bringUp = Math.min(player.getTicksUsingItem() / BRING_UP_TICKS, 1.0F);

      // 0 = reka nizej, 1 = najwyzszy punkt (ruch w gore i w dol w trakcie jedzenia)
      float t = (float) BendsTicker.getTicks();
      float lift = 0.5F + 0.5F * (float) Math.sin(t * SPEED);

      float foreX = -(FORE_MIN + (FORE_MAX - FORE_MIN) * lift);
      arm.rotation.setSmoothness(0.3F).orientX(-ARM_X * bringUp).rotateZ(ARM_Z * side * bringUp);
      foreArm.rotation.setSmoothness(0.3F).orientX(foreX * bringUp);

      if (drink) {
         data.head.rotation.rotateX((-6.0F - 10.0F * lift) * bringUp);
      } else {
         data.head.rotation.rotateX((2.0F + 3.0F * lift) * bringUp);
         if (bringUp >= 1.0F) {
            float wiggle = (float) Math.cos(t);
            data.head.rotation.rotateX(wiggle * HEAD_WIGGLE).rotateY(HEAD_TURN * side);
         }
      }
   }
}
