package me.skaffy.mobends.anim.bit.item;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.AnimLayer;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public final class ActionController {
   private final AnimLayer layerAction = new AnimLayer();
   @Nullable
   private ActionController.ActionType currentType;
   @Nullable
   private HumanoidArm currentHand;

   public void perform(PlayerBendsData data) {
      AbstractClientPlayer player = data.getPlayer();
      HumanoidArm mainArm = player.getMainArm();
      HumanoidArm offArm = mainArm == HumanoidArm.RIGHT ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
      HumanoidArm usingArm = player.getUsedItemHand() == InteractionHand.MAIN_HAND ? mainArm : offArm;
      ActionController.ActionType useType = useActionFor(player);
      ActionController.ActionType type = useType != null ? useType : attackActionFor(player.getMainHandItem());
      HumanoidArm hand = useType != null ? usingArm : mainArm;
      if (type != this.currentType || hand != this.currentHand) {
         this.currentType = type;
         this.currentHand = hand;
         this.layerAction.playBit(create(type, hand), data);
      }

      this.layerAction.perform(data);
   }

   public void clearAction() {
      this.layerAction.clearAnimation();
      this.currentType = null;
      this.currentHand = null;
   }

   private static AnimBit create(ActionController.ActionType type, HumanoidArm hand) {
      return (AnimBit)(switch (type) {
         case BOW -> new BowAction(hand);
         case CROSSBOW_CHARGE -> new CrossbowAction(hand, true);
         case CROSSBOW_HOLD -> new CrossbowAction(hand, false);
         case SHIELD -> new ShieldAction(hand);
         case SPEAR -> new SpearAction(hand);
         case SWORD -> new SwordAction();
         case FISTS -> new PunchingAction();
         case TOOL -> new ToolAction(hand);
      });
   }

   @Nullable
   private static ActionController.ActionType useActionFor(AbstractClientPlayer player) {
      if (player.isUsingItem()) {
         ItemStack inUse = player.getUseItem();
         if (!inUse.isEmpty()) {
            switch (inUse.getUseAnimation()) {
               case BOW:
                  return ActionController.ActionType.BOW;
               case CROSSBOW:
                  return ActionController.ActionType.CROSSBOW_CHARGE;
               case BLOCK:
                  return ActionController.ActionType.SHIELD;
            }
         }
      }

      ItemStack mainHand = player.getMainHandItem();
      return mainHand.is(Items.CROSSBOW) && CrossbowItem.isCharged(mainHand) ? ActionController.ActionType.CROSSBOW_HOLD : null;
   }

   private static ActionController.ActionType attackActionFor(ItemStack mainHand) {
      if (mainHand.isEmpty()) {
         return ActionController.ActionType.FISTS;
      } else if (mainHand.is(ItemTags.SWORDS)) {
         return ActionController.ActionType.SWORD;
      } else if (mainHand.is(ItemTags.SPEARS)) {
         return ActionController.ActionType.SPEAR;
      } else {
         return mainHand.is(Items.CROSSBOW) ? ActionController.ActionType.CROSSBOW_HOLD : ActionController.ActionType.TOOL;
      }
   }

   private static enum ActionType {
      BOW,
      CROSSBOW_CHARGE,
      CROSSBOW_HOLD,
      SHIELD,
      SPEAR,
      SWORD,
      FISTS,
      TOOL;
   }
}
