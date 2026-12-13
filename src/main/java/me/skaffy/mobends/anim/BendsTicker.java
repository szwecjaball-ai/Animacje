package me.skaffy.mobends.anim;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.jetbrains.annotations.Nullable;

public final class BendsTicker {
   private static final Map<Integer, PlayerBendsData> DATA = new HashMap<>();
   public static float partialTicks;
   public static float ticksPerFrame;
   private static float ticks;

   private BendsTicker() {
   }

   public static float getTicks() {
      return ticks;
   }

   @Nullable
   public static PlayerBendsData get(int entityId) {
      return DATA.get(entityId);
   }

   public static void onRenderFrame(float newPartialTicks) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.player != null) {
         float newTicks = mc.player.tickCount + newPartialTicks;
         if (newTicks < ticks) {
            clear();
            ticks = newTicks;
            ticksPerFrame = 0.0F;
         } else {
            partialTicks = newPartialTicks;
            ticksPerFrame = Math.min(newTicks - ticks, 1.0F);
            ticks = newTicks;

            for (PlayerBendsData data : DATA.values()) {
               data.updateRender();
            }
         }
      }
   }

   public static void onClientTick() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         clear();
      } else {
         Set<Integer> present = new HashSet<>();

         for (AbstractClientPlayer player : mc.level.players()) {
            present.add(player.getId());
            PlayerBendsData data = DATA.get(player.getId());
            if (data == null || data.getPlayer() != player) {
               data = new PlayerBendsData(player);
               DATA.put(player.getId(), data);
            }

            data.updateClient();
         }

         DATA.keySet().retainAll(present);
      }
   }

   public static void clear() {
      DATA.clear();
   }
}
