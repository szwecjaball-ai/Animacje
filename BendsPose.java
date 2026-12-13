package me.skaffy.mobends.render;

import me.skaffy.mobends.anim.BendsPart;
import me.skaffy.mobends.anim.PlayerBendsData;
import me.skaffy.mobends.math.Quat;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BendsPose {
   private static final String RIGHT_SLEEVE = "right_sleeve";
   private static final String LEFT_SLEEVE = "left_sleeve";
   private static final String RIGHT_PANTS = "right_pants";
   private static final String LEFT_PANTS = "left_pants";

   private BendsPose() {
   }

   public static void apply(HumanoidModel<?> model, PlayerBendsData data) {
      PartPose hip = model.body.getInitialPose();
      Quat bodyRotation = data.body.rotation.getSmooth();
      setPose(model.body, hip.x(), hip.y(), hip.z(), bodyRotation);
      applyTorsoChild(model.head, hip, bodyRotation, data.head);
      applyTorsoChild(model.rightArm, hip, bodyRotation, data.rightArm);
      applyTorsoChild(model.leftArm, hip, bodyRotation, data.leftArm);
      applyDirect(model.rightLeg, data.rightLeg);
      applyDirect(model.leftLeg, data.leftLeg);
      applyDirect(childOrNull(model.rightArm, "mobends_right_fore_arm"), data.rightForeArm);
      applyDirect(childOrNull(model.leftArm, "mobends_left_fore_arm"), data.leftForeArm);
      applyDirect(childOrNull(model.rightLeg, "mobends_right_fore_leg"), data.rightForeLeg);
      applyDirect(childOrNull(model.leftLeg, "mobends_left_fore_leg"), data.leftForeLeg);
      syncOverlayVisibility(model);
   }

   public static void resetJoints(HumanoidModel<?> model) {
      resetJoint(childOrNull(model.rightArm, "mobends_right_fore_arm"));
      resetJoint(childOrNull(model.leftArm, "mobends_left_fore_arm"));
      resetJoint(childOrNull(model.rightLeg, "mobends_right_fore_leg"));
      resetJoint(childOrNull(model.leftLeg, "mobends_left_fore_leg"));
      syncOverlayVisibility(model);
   }

   private static void syncOverlayVisibility(HumanoidModel<?> model) {
      syncOverlay(model.rightArm, "mobends_right_fore_arm", "right_sleeve");
      syncOverlay(model.leftArm, "mobends_left_fore_arm", "left_sleeve");
      syncOverlay(model.rightLeg, "mobends_right_fore_leg", "right_pants");
      syncOverlay(model.leftLeg, "mobends_left_fore_leg", "left_pants");
   }

   private static void syncOverlay(ModelPart limb, String foreName, String overlayName) {
      ModelPart fore = childOrNull(limb, foreName);
      if (fore != null) {
         ModelPart upper = childOrNull(limb, overlayName);
         ModelPart lower = childOrNull(fore, "mobends_fore_" + overlayName);
         if (upper != null && lower != null) {
            lower.visible = upper.visible;
         }
      }
   }

   private static void resetJoint(@Nullable ModelPart fore) {
      if (fore != null) {
         fore.resetPose();
      }
   }

   public static void applyTorsoAnchored(ModelPart part, PlayerBendsData data) {
      PartPose hip = PartPose.offset(0.0F, 12.0F, 0.0F);
      applyTorsoChild(part, hip, data.body.rotation.getSmooth(), data.body, false);
   }

   private static void applyTorsoChild(ModelPart part, PartPose hip, Quat bodyRotation, BendsPart rigPart) {
      applyTorsoChild(part, hip, bodyRotation, rigPart, true);
   }

   private static void applyTorsoChild(ModelPart part, PartPose hip, Quat bodyRotation, BendsPart rigPart, boolean composeRigRotation) {
      PartPose initial = part.getInitialPose();
      Vector3f local = new Vector3f(initial.x() - hip.x(), initial.y() - hip.y(), initial.z() - hip.z());
      new Quaternionf(bodyRotation.x, bodyRotation.y, bodyRotation.z, bodyRotation.w).transform(local);
      Quat composed = bodyRotation;
      if (composeRigRotation) {
         composed = new Quat();
         Quat.mul(bodyRotation, rigPart.rotation.getSmooth(), composed);
      }

      setPose(part, hip.x() + local.x, hip.y() + local.y, hip.z() + local.z, composed);
   }

   private static void applyDirect(@Nullable ModelPart part, BendsPart rigPart) {
      if (part != null) {
         PartPose initial = part.getInitialPose();
         setPose(part, initial.x(), initial.y(), initial.z(), rigPart.rotation.getSmooth());
      }
   }

   private static void setPose(ModelPart part, float x, float y, float z, Quat rotation) {
      part.setPos(x, y, z);
      Quaternionf q = new Quaternionf(rotation.x, rotation.y, rotation.z, rotation.w);
      Vector3f angles = new Matrix3f().set(q).getEulerAnglesZYX(new Vector3f());
      part.setRotation(angles.x, angles.y, angles.z);
   }

   @Nullable
   private static ModelPart childOrNull(ModelPart parent, String name) {
      return parent.hasChild(name) ? parent.getChild(name) : null;
   }
}
