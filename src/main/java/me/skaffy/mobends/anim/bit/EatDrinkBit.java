package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public final class EatDrinkBit extends AnimBit {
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

      float t = (float) BendsTicker.getTicks();
      if (drink) {
         float sip = (float) Math.sin(t * 0.4F) * 2.0F;
         arm.rotation.setSmoothness(0.3F).orientX(-95.0F).rotateZ(-8.0F * side);
         foreArm.rotation.setSmoothness(0.3F).orientX(-100.0F);
         data.head.rotation.rotateX(-25.0F + sip);
      } else {
         float chew = (float) Math.sin(t * 1.6F) * 3.0F;
         arm.rotation.setSmoothness(0.3F).orientX(-80.0F).rotateZ(-12.0F * side);
         foreArm.rotation.setSmoothness(0.3F).orientX(-110.0F);
         data.head.rotation.rotateX(8.0F + chew);
      }
   }
}
