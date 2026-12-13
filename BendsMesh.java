package me.skaffy.mobends.render;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import me.skaffy.client.mixin.CubeDefinitionAccessor;
import me.skaffy.client.mixin.CubeListBuilderAccessor;
import me.skaffy.client.mixin.PartDefinitionAccessor;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

public final class BendsMesh {
   public static final String RIGHT_FORE_ARM = "mobends_right_fore_arm";
   public static final String LEFT_FORE_ARM = "mobends_left_fore_arm";
   public static final String RIGHT_FORE_LEG = "mobends_right_fore_leg";
   public static final String LEFT_FORE_LEG = "mobends_left_fore_leg";
   public static final String FORE_OVERLAY_PREFIX = "mobends_fore_";
   private static final float ARM_SPLIT_Y = 4.0F;
   private static final float ARM_FORE_Z = 2.0F;
   private static final float LEG_SPLIT_Y = 6.0F;
   private static final float LEG_FORE_Z = -2.0F;
   public static final float HIP_OFFSET_Y = 12.0F;
   private static final float LEG_PIVOT_X = 1.9F;
   private static final Set<Direction> SIDE_FACES = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);

   private BendsMesh() {
   }

   public static void apply(MeshDefinition mesh) {
      PartDefinition root = mesh.getRoot();
      repivot(root, "body", 0.0F, 12.0F, 0.0F);
      repivot(root, "right_leg", 1.9F, 0.0F, 0.0F);
      repivot(root, "left_leg", -1.9F, 0.0F, 0.0F);
      splitLimb(root, "right_arm", "mobends_right_fore_arm", 4.0F, 2.0F);
      splitLimb(root, "left_arm", "mobends_left_fore_arm", 4.0F, 2.0F);
      splitLimb(root, "right_leg", "mobends_right_fore_leg", 6.0F, -2.0F);
      splitLimb(root, "left_leg", "mobends_left_fore_leg", 6.0F, -2.0F);
   }

   private static void repivot(PartDefinition parent, String name, float dx, float dy, float dz) {
      PartDefinition part = childOrNull(parent, name);
      if (part != null) {
         PartPose pose = poseOf(part);
         Map<String, PartDefinition> children = snapshotChildren(part);
         CubeListBuilder moved = CubeListBuilder.create();

         for (CubeDefinition cube : cubesOf(part)) {
            sink(moved).add(translated(cube, -dx, -dy, -dz));
         }

         PartDefinition replaced = parent.addOrReplaceChild(name, moved, pose.translated(dx, dy, dz));

         for (Entry<String, PartDefinition> child : children.entrySet()) {
            CubeListBuilder childCubes = CubeListBuilder.create();
            sink(childCubes).addAll(cubesOf(child.getValue()));
            replaced.addOrReplaceChild(child.getKey(), childCubes, poseOf(child.getValue()).translated(-dx, -dy, -dz));
         }
      }
   }

   private static void splitLimb(PartDefinition parent, String name, String foreName, float splitY, float foreZ) {
      PartDefinition limb = childOrNull(parent, name);
      if (limb != null) {
         PartPose pose = poseOf(limb);
         List<CubeDefinition> cubes = cubesOf(limb);
         Map<String, PartDefinition> children = snapshotChildren(limb);
         PartDefinition newLimb = parent.addOrReplaceChild(name, upperHalf(cubes, splitY), pose);
         PartDefinition fore = newLimb.addOrReplaceChild(foreName, lowerHalf(cubes, splitY, foreZ), PartPose.offset(0.0F, splitY, foreZ));

         for (Entry<String, PartDefinition> child : children.entrySet()) {
            PartDefinition childPart = child.getValue();
            PartPose childPose = poseOf(childPart);
            List<CubeDefinition> childCubes = cubesOf(childPart);
            float childSplitY = splitY - childPose.y();
            float childForeZ = foreZ - childPose.z();
            newLimb.addOrReplaceChild(child.getKey(), upperHalf(childCubes, childSplitY), childPose);
            fore.addOrReplaceChild("mobends_fore_" + child.getKey(), lowerHalf(childCubes, childSplitY, childForeZ), childPose);
         }
      }
   }

   private static CubeListBuilder upperHalf(List<CubeDefinition> cubes, float splitY) {
      CubeListBuilder builder = CubeListBuilder.create();

      for (CubeDefinition cube : cubes) {
         CubeDefinitionAccessor src = (CubeDefinitionAccessor)cube;
         Vector3fc origin = src.mobends$origin();
         Vector3fc dims = src.mobends$dimensions();
         float height = splitY - origin.y();
         if (!(height <= 0.0F) && !(height >= dims.y())) {
            sink(builder)
               .add(
                  rebuilt(
                     cube,
                     origin.x(),
                     origin.y(),
                     origin.z(),
                     dims.x(),
                     height,
                     dims.z(),
                     src.mobends$texCoord().u(),
                     src.mobends$texCoord().v(),
                     faces(src.mobends$visibleFaces(), null, Direction.UP)
                  )
               );
         } else {
            sink(builder).add(cube);
         }
      }

      return builder;
   }

   private static CubeListBuilder lowerHalf(List<CubeDefinition> cubes, float splitY, float foreZ) {
      CubeListBuilder builder = CubeListBuilder.create();

      for (CubeDefinition cube : cubes) {
         CubeDefinitionAccessor src = (CubeDefinitionAccessor)cube;
         Vector3fc origin = src.mobends$origin();
         Vector3fc dims = src.mobends$dimensions();
         float upperHeight = splitY - origin.y();
         float lowerHeight = dims.y() - upperHeight;
         if (!(upperHeight <= 0.0F) && !(lowerHeight <= 0.0F)) {
            float u = src.mobends$texCoord().u();
            float v = src.mobends$texCoord().v();
            float x = origin.x();
            float z = origin.z() - foreZ;
            Set<Direction> visible = src.mobends$visibleFaces();
            sink(builder).add(rebuilt(cube, x, 0.0F, z, dims.x(), lowerHeight, dims.z(), u, v + upperHeight, faces(visible, SIDE_FACES, null)));
            if (visible.contains(Direction.UP)) {
               sink(builder).add(rebuilt(cube, x, 0.0F, z, dims.x(), lowerHeight, dims.z(), u, v, EnumSet.of(Direction.UP)));
            }
         }
      }

      return builder;
   }

   private static CubeDefinition translated(CubeDefinition cube, float dx, float dy, float dz) {
      CubeDefinitionAccessor src = (CubeDefinitionAccessor)cube;
      Vector3fc origin = src.mobends$origin();
      Vector3fc dims = src.mobends$dimensions();
      return rebuilt(
         cube,
         origin.x() + dx,
         origin.y() + dy,
         origin.z() + dz,
         dims.x(),
         dims.y(),
         dims.z(),
         src.mobends$texCoord().u(),
         src.mobends$texCoord().v(),
         src.mobends$visibleFaces()
      );
   }

   private static CubeDefinition rebuilt(
      CubeDefinition source, float x, float y, float z, float width, float height, float depth, float texU, float texV, Set<Direction> visibleFaces
   ) {
      CubeDefinitionAccessor src = (CubeDefinitionAccessor)source;
      UVPair texScale = src.mobends$texScale();
      return CubeDefinitionAccessor.mobends$create(
         null, texU, texV, x, y, z, width, height, depth, src.mobends$grow(), src.mobends$mirror(), texScale.u(), texScale.v(), visibleFaces
      );
   }

   private static Set<Direction> faces(Set<Direction> source, @Nullable Set<Direction> keepOnly, @Nullable Direction remove) {
      EnumSet<Direction> result = EnumSet.noneOf(Direction.class);
      result.addAll(source);
      if (keepOnly != null) {
         result.retainAll(keepOnly);
      }

      if (remove != null) {
         result.remove(remove);
      }

      return result;
   }

   private static List<CubeDefinition> sink(CubeListBuilder builder) {
      return ((CubeListBuilderAccessor)builder).mobends$cubes();
   }

   private static PartPose poseOf(PartDefinition part) {
      return ((PartDefinitionAccessor)part).mobends$partPose();
   }

   private static List<CubeDefinition> cubesOf(PartDefinition part) {
      return List.copyOf(((PartDefinitionAccessor)part).mobends$cubes());
   }

   private static Map<String, PartDefinition> snapshotChildren(PartDefinition part) {
      Map<String, PartDefinition> snapshot = new LinkedHashMap<>();

      for (Entry<String, PartDefinition> entry : part.getChildren()) {
         snapshot.put(entry.getKey(), entry.getValue());
      }

      return snapshot;
   }

   @Nullable
   private static PartDefinition childOrNull(PartDefinition parent, String name) {
      for (Entry<String, PartDefinition> child : parent.getChildren()) {
         if (child.getKey().equals(name)) {
            return child.getValue();
         }
      }

      return null;
   }
}
