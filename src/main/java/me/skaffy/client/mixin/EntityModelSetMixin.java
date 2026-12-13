package me.skaffy.client.mixin;

import java.util.Map;
import java.util.Map.Entry;
import me.skaffy.mobends.render.BendsMesh;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Dzieli kończyny tylko w modelach gracza. Kopiuje siatkę, bo pancerz bywa wspólny z mobami. */
@Mixin(EntityModelSet.class)
abstract class EntityModelSetMixin {
	@Shadow @Final private Map<ModelLayerLocation, LayerDefinition> roots;

	@Inject(method = "bakeLayer", at = @At("HEAD"), cancellable = true)
	private void mobends$bakeBends(ModelLayerLocation id, CallbackInfoReturnable<ModelPart> cir) {
		int textureHeight;
		if (id.equals(ModelLayers.PLAYER) || id.equals(ModelLayers.PLAYER_SLIM)) {
			textureHeight = 64;
		} else if (mobends$isPlayerArmor(id)) {
			textureHeight = 32;
		} else {
			return;
		}

		LayerDefinition original = this.roots.get(id);
		if (original == null) {
			return;
		}

		MeshDefinition copy = new MeshDefinition();
		mobends$copy(((LayerDefinitionAccessor) original).mobends$mesh().getRoot(), copy.getRoot());
		BendsMesh.apply(copy);
		cir.setReturnValue(copy.getRoot().bake(64, textureHeight));
	}

	@Unique
	private static boolean mobends$isPlayerArmor(ModelLayerLocation id) {
		for (var set : java.util.List.of(ModelLayers.PLAYER_ARMOR, ModelLayers.PLAYER_SLIM_ARMOR)) {
			if (id.equals(set.head()) || id.equals(set.chest()) || id.equals(set.legs()) || id.equals(set.feet())) {
				return true;
			}
		}
		return false;
	}

	@Unique
	private static void mobends$copy(PartDefinition from, PartDefinition to) {
		for (Entry<String, PartDefinition> entry : from.getChildren()) {
			PartDefinitionAccessor child = (PartDefinitionAccessor) entry.getValue();
			CubeListBuilder cubes = CubeListBuilder.create();
			((CubeListBuilderAccessor) cubes).mobends$cubes().addAll(child.mobends$cubes());
			mobends$copy(entry.getValue(), to.addOrReplaceChild(entry.getKey(), cubes, child.mobends$partPose()));
		}
	}
}
