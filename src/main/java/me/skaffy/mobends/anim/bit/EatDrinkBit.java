package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public final class EatDrinkBit extends AnimBit {
   // Wszystkie kąty w stopniach. Większa liczba = ręka wyżej / bliżej głowy.
   private static final float ARM_X = 30.0F;
   private static final float ARM_Z = 3.0F;
   private static final float FORE_MIN = 35.0F;
   private static final float FORE_MAX = 55.0F;
   private static final float SPEED = 0.4F;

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

      // 0 = ręka opuszczona przed brzuchem, 1 = najwyższy punkt
      float t = (float) BendsTicker.getTicks();
      float lift = 0.5F + 0.5F * (float) Math.sin(t * SPEED);

      float foreX = -(FORE_MIN + (FORE_MAX - FORE_MIN) * lift);
      arm.rotation.setSmoothness(0.3F).orientX(-ARM_X).rotateZ(ARM_Z * side);
      foreArm.rotation.setSmoothness(0.3F).orientX(foreX);

      if (drink) {
         data.head.rotation.rotateX(-6.0F - 10.0F * lift);
      } else {
         data.head.rotation.rotateX(2.0F + 3.0F * lift);
      }
   }
}
