package me.skaffy.mobends.anim.bit;

import me.skaffy.mobends.anim.AnimBit;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;

public final class SneakBit extends AnimBit {
   private static final float PI = (float) Math.PI;

   @Override
   public void perform(PlayerBendsData data) {
      data.localOffset.slideToZero(0.3F);
      data.globalOffset.slideY(-1.3F);
      float limbSwing = data.limbSwing * 0.6662F;
      float limbSwingAmount = data.limbSwingAmount * 1.4F * 1.1F / (float) Math.PI * 180.0F;
      float var = limbSwing / (float) Math.PI % 2.0F;
      data.rightLeg.rotation.setSmoothness(1.0F).orientX(Mth.cos(limbSwing) * limbSwingAmount - 5.0F).rotateZ(10.0F);
      data.leftLeg.rotation.setSmoothness(1.0F).orientX(Mth.cos(limbSwing + (float) Math.PI) * limbSwingAmount - 5.0F).rotateZ(-10.0F);
      data.rightArm.rotation.setSmoothness(0.8F).orientX(20.0F * Mth.cos(limbSwing + (float) Math.PI) - 20.0F).rotateZ(10.0F);
      data.leftArm.rotation.setSmoothness(0.8F).orientX(20.0F * Mth.cos(limbSwing) - 20.0F).rotateZ(-10.0F);
      data.leftForeLeg.rotation.setSmoothness(0.3F).orientX(var > 1.0F ? 45.0F : 10.0F);
      data.rightForeLeg.rotation.setSmoothness(0.3F).orientX(var > 1.0F ? 10.0F : 45.0F);
      float hunch = 25.0F + Mth.cos(limbSwing * 2.0F) * 5.0F;
      data.body.rotation.localRotateX(hunch);
      data.head.rotation.rotateX(-hunch);
   }
}
