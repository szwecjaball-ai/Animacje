package me.skaffy.mobends.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.math.Quat;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.joml.Quaternionf;

public final class BendsCapeLayer extends RenderLayer<AvatarRenderState, HumanoidModel<AvatarRenderState>> {
   private static final float CAPE_Z = 0.125F;

   public BendsCapeLayer(RenderLayerParent<AvatarRenderState, HumanoidModel<AvatarRenderState>> renderer) {
      super(renderer);
   }

   public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
      if (!state.isInvisible && state.showCape) {
         PlayerSkin skin = state.skin;
         if (skin.cape() != null) {
            if (!hasWings(state.chestEquipment)) {
               PlayerBendsData data = BendsTicker.get(state.id);
               if (data != null && data.isPoseHandled()) {
                  Identifier texture = skin.cape().texturePath();
                  poseStack.pushPose();
                  if (hasArmour(state.chestEquipment)) {
                     poseStack.translate(0.0F, -0.053125F, 0.06875F);
                  }

                  ((HumanoidModel)this.getParentModel()).root().translateAndRotate(poseStack);
                  ModelPart body = ((HumanoidModel)this.getParentModel()).body;
                  body.translateAndRotate(poseStack);
                  poseStack.translate(0.0F, -0.75F, 0.125F);
                  Quat swing = data.cape.rotation.getSmooth();
                  poseStack.rotate(new Quaternionf(swing.x, swing.y, swing.z, swing.w));
                  poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
                  collector.submitCustomGeometry(
                     poseStack,
                     RenderTypes.entitySolid(texture),
                     (pose, buffer) -> BendsCape.render(pose, buffer, data, lightCoords, OverlayTexture.NO_OVERLAY, -1)
                  );
                  poseStack.popPose();
               }
            }
         }
      }
   }

   private static boolean hasWings(ItemStack chest) {
      Equippable equippable = (Equippable)chest.get(DataComponents.EQUIPPABLE);
      return equippable != null && equippable.assetId().isPresent() && chest.has(DataComponents.GLIDER);
   }

   private static boolean hasArmour(ItemStack chest) {
      Equippable equippable = (Equippable)chest.get(DataComponents.EQUIPPABLE);
      return equippable != null && equippable.assetId().isPresent();
   }
}
