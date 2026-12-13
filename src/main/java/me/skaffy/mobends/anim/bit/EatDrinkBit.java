package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public final class EatDrinkBit extends AnimBit {
   // Maksymalne zgięcie przedramienia (stopnie). Większa liczba = dłoń wyżej.
   private static final float FORE_MIN = 60.0F;
   private static final float FORE_MAX = 85.0F;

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

      // 0 = ręka opuszczona przed brzuchem, 1 = najwyższy punkt (klatka piersiowa/policzek)
      float t = (float) BendsTicker.getTicks();
      float lift = 0.5F + 0.5F * (float) Math.sin(t * 0.4F);

      float armX = -45.0F - 2.0F * lift;
      float foreX = -(FORE_MIN + (FORE_MAX - FORE_MIN) * lift);
      arm.rotation.setSmoothness(0.3F).orientX(armX).rotateZ(3.0F * side);
      foreArm.rotation.setSmoothness(0.3F).orientX(foreX);

      if (drink) {
         data.head.rotation.rotateX(-8.0F - 12.0F * lift);
      } else {
         data.head.rotation.rotateX(3.0F + 3.0F * lift);
      }
   }
}
