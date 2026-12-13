package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

public final class CapeBit extends AnimBit {
   private static final float SNEAK_LIFT = 25.0F;
   private static final float FLIGHT_WAVE_SPEED = 4.0F;
   private static final float NORMAL_WAVE_SPEED = 1.0F;
   private static final float FLIGHT_TRAIL = 82.0F;
   private static final float SPRINT_SPEED = 0.28F;
   private static final float BEND_AT_REST = 0.5F;
   private static final float BEND_AT_SPEED = 1.1F;
   private static final float LATERAL_GAIN = 0.35F;
   private static final float LATERAL_LIMIT = 12.0F;

   @Override
   public void perform(PlayerBendsData data) {
      AbstractClientPlayer player = data.getPlayer();
      ClientAvatarState cloak = player.avatarState();
      float partialTicks = BendsTicker.partialTicks;
      data.cape.rotation.orientX(0.0F);
      double lagX = cloak.getInterpolatedCloakX(partialTicks) - Mth.lerp(partialTicks, player.xo, player.getX());
      double lagY = cloak.getInterpolatedCloakY(partialTicks) - Mth.lerp(partialTicks, player.yo, player.getY());
      double lagZ = cloak.getInterpolatedCloakZ(partialTicks) - Mth.lerp(partialTicks, player.zo, player.getZ());
      float bodyRot = Mth.rotLerp(partialTicks, player.yBodyRotO, player.yBodyRot);
      double forwardX = Math.sin(bodyRot * (float) (Math.PI / 180.0));
      double forwardZ = -Math.cos(bodyRot * (float) (Math.PI / 180.0));
      float flap = (float)Math.clamp(lagY * 10.0, -6.0, 32.0);
      float lean = Math.max((float)(lagX * forwardX + lagZ * forwardZ) * 100.0F, 0.0F);
      float sway = (float)(lagX * forwardZ - lagZ * forwardX) * 100.0F;
      float bob = cloak.getInterpolatedBob(partialTicks);
      float walkDistance = cloak.getInterpolatedWalkDistance(partialTicks);
      flap += Mth.sin(walkDistance * 6.0F) * 32.0F * bob;
      if (player.isCrouching()) {
         flap += 25.0F;
      }

      updateBend(data, sway);
      if (data.isFlying() && player.isSprinting()) {
         data.cape.rotation.setSmoothness(0.5F).orientX(82.0F);
         data.cape.rotation.rotateZ(sway / 2.0F);
         data.setCapeWaveSpeed(4.0F);
      } else {
         data.cape.rotation.setSmoothness(0.5F).orientX(6.0F + lean / 2.0F + flap);
         data.cape.rotation.rotateZ(sway / 2.0F);
         data.cape.rotation.rotateY(-sway / 2.0F);
         data.setCapeWaveSpeed(1.0F);
      }
   }

   private static void updateBend(PlayerBendsData data, float sway) {
      float speed = (float)data.getInterpolatedXZMotionMagnitude();
      float speedFactor = Math.clamp(speed / 0.28F, 0.0F, 1.0F);
      data.setCapeBend(Mth.lerp(speedFactor, 0.5F, 1.1F));
      float lateral = sway * 0.35F * (0.4F + 0.6F * speedFactor);
      data.setCapeLateral(Math.clamp(lateral, -12.0F, 12.0F));
   }
}
