package me.skaffy.mobends.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import me.skaffy.mobends.anim.PlayerBendsData;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BendsCape {
   private static final int RIBS = 12;
   private static final float HALF_WIDTH = 5.0F;
   private static final float LENGTH = 16.0F;
   private static final float THICKNESS = 1.0F;
   private static final float TEX_W = 64.0F;
   private static final float TEX_H = 32.0F;
   private static final float U0 = 0.0F;
   private static final float U1 = 1.0F;
   private static final float U2 = 11.0F;
   private static final float U22 = 21.0F;
   private static final float U3 = 12.0F;
   private static final float U4 = 22.0F;
   private static final float V0 = 0.0F;
   private static final float V1 = 1.0F;
   private static final float STIFFNESS = 14.0F;
   private static final float RIPPLE_SHARE = 0.45F;
   private static final float BEND_DIRECTION = -1.0F;

   private BendsCape() {
   }

   public static void render(Pose pose, VertexConsumer buffer, PlayerBendsData data, int light, int overlay, int color) {
      BendsCape.Ribs ribs = buildRibs(data);

      for (int i = 0; i < 12; i++) {
         emitSegment(pose, buffer, ribs, i, light, overlay, color);
      }

      emitCaps(pose, buffer, ribs, light, overlay, color);
   }

   private static BendsCape.Ribs buildRibs(PlayerBendsData data) {
      Vector3f[] positions = new Vector3f[13];
      Quaternionf[] orientations = new Quaternionf[13];
      float segmentLength = 1.3333334F;
      float phase = data.getCapeWavePhase();
      float bendScale = data.getCapeBend();
      float lateralTotal = data.getCapeLateral();
      Vector3f position = new Vector3f();
      Quaternionf orientation = new Quaternionf();

      for (int i = 0; i <= 12; i++) {
         positions[i] = new Vector3f(position);
         orientations[i] = new Quaternionf(orientation);
         if (i == 12) {
            break;
         }

         float t = (i + 0.5F) / 12.0F;
         float stiffCurve = (1.0F - t) * (1.0F - t);
         float ripple = Mth.cos(phase * 0.2F + t * 3.4F);
         float bend = -1.0F * bendScale * 14.0F / 12.0F * (stiffCurve * 0.55F + ripple * 0.45F);
         float lateral = lateralTotal / 12.0F * stiffCurve * 3.0F;
         orientation.rotateX(bend * (float) (Math.PI / 180.0)).rotateZ(lateral * (float) (Math.PI / 180.0));
         position.add(orientation.transform(new Vector3f(0.0F, segmentLength, 0.0F)));
      }

      return new BendsCape.Ribs(positions, orientations);
   }

   private static void emitSegment(Pose pose, VertexConsumer buffer, BendsCape.Ribs ribs, int i, int light, int overlay, int color) {
      float vTop = vRow(i);
      float vBottom = vRow(i + 1);
      Vector3f outerTopRight = ribs.outer(i, 5.0F);
      Vector3f outerTopLeft = ribs.outer(i, -5.0F);
      Vector3f outerBottomRight = ribs.outer(i + 1, 5.0F);
      Vector3f outerBottomLeft = ribs.outer(i + 1, -5.0F);
      Vector3f innerTopRight = ribs.inner(i, 5.0F);
      Vector3f innerTopLeft = ribs.inner(i, -5.0F);
      Vector3f innerBottomRight = ribs.inner(i + 1, 5.0F);
      Vector3f innerBottomLeft = ribs.inner(i + 1, -5.0F);
      quad(
         pose,
         buffer,
         light,
         overlay,
         color,
         ribs.axis(i, 0.0F, 0.0F, -1.0F),
         outerTopRight,
         11.0F,
         vTop,
         outerTopLeft,
         1.0F,
         vTop,
         outerBottomLeft,
         1.0F,
         vBottom,
         outerBottomRight,
         11.0F,
         vBottom
      );
      quad(
         pose,
         buffer,
         light,
         overlay,
         color,
         ribs.axis(i, 0.0F, 0.0F, 1.0F),
         innerTopLeft,
         22.0F,
         vTop,
         innerTopRight,
         12.0F,
         vTop,
         innerBottomRight,
         12.0F,
         vBottom,
         innerBottomLeft,
         22.0F,
         vBottom
      );
      quad(
         pose,
         buffer,
         light,
         overlay,
         color,
         ribs.axis(i, -1.0F, 0.0F, 0.0F),
         outerTopLeft,
         1.0F,
         vTop,
         innerTopLeft,
         0.0F,
         vTop,
         innerBottomLeft,
         0.0F,
         vBottom,
         outerBottomLeft,
         1.0F,
         vBottom
      );
      quad(
         pose,
         buffer,
         light,
         overlay,
         color,
         ribs.axis(i, 1.0F, 0.0F, 0.0F),
         innerTopRight,
         12.0F,
         vTop,
         outerTopRight,
         11.0F,
         vTop,
         outerBottomRight,
         11.0F,
         vBottom,
         innerBottomRight,
         12.0F,
         vBottom
      );
   }

   private static void emitCaps(Pose pose, VertexConsumer buffer, BendsCape.Ribs ribs, int light, int overlay, int color) {
      quad(
         pose,
         buffer,
         light,
         overlay,
         color,
         ribs.axis(0, 0.0F, -1.0F, 0.0F),
         ribs.inner(0, 5.0F),
         11.0F,
         0.0F,
         ribs.inner(0, -5.0F),
         1.0F,
         0.0F,
         ribs.outer(0, -5.0F),
         1.0F,
         1.0F,
         ribs.outer(0, 5.0F),
         11.0F,
         1.0F
      );
      quad(
         pose,
         buffer,
         light,
         overlay,
         color,
         ribs.axis(12, 0.0F, 1.0F, 0.0F),
         ribs.outer(12, 5.0F),
         21.0F,
         1.0F,
         ribs.outer(12, -5.0F),
         11.0F,
         1.0F,
         ribs.inner(12, -5.0F),
         11.0F,
         0.0F,
         ribs.inner(12, 5.0F),
         21.0F,
         0.0F
      );
   }

   private static float vRow(int rib) {
      return 1.0F + 16.0F * rib / 12.0F;
   }

   private static void quad(
      Pose pose,
      VertexConsumer buffer,
      int light,
      int overlay,
      int color,
      Vector3f normal,
      Vector3f a,
      float ua,
      float va,
      Vector3f b,
      float ub,
      float vb,
      Vector3f c,
      float uc,
      float vc,
      Vector3f d,
      float ud,
      float vd
   ) {
      vertex(pose, buffer, a, ua, va, normal, light, overlay, color);
      vertex(pose, buffer, b, ub, vb, normal, light, overlay, color);
      vertex(pose, buffer, c, uc, vc, normal, light, overlay, color);
      vertex(pose, buffer, d, ud, vd, normal, light, overlay, color);
   }

   private static void vertex(Pose pose, VertexConsumer buffer, Vector3f position, float u, float v, Vector3f normal, int light, int overlay, int color) {
      buffer.addVertex(pose, position.x / 16.0F, position.y / 16.0F, position.z / 16.0F)
         .setColor(color)
         .setUv(u / 64.0F, v / 32.0F)
         .setOverlay(overlay)
         .setLight(light)
         .setNormal(pose, normal.x, normal.y, normal.z);
   }

   private record Ribs(Vector3f[] positions, Quaternionf[] orientations) {
      Vector3f outer(int i, float x) {
         return this.point(i, x, -1.0F);
      }

      Vector3f inner(int i, float x) {
         return this.point(i, x, 0.0F);
      }

      private Vector3f point(int i, float x, float depth) {
         Vector3f local = new Vector3f(x, 0.0F, depth);
         this.orientations[i].transform(local);
         return local.add(this.positions[i]);
      }

      Vector3f axis(int i, float x, float y, float z) {
         return this.orientations[i].transform(new Vector3f(x, y, z));
      }
   }
}
