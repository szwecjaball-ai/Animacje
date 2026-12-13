package me.skaffy.client.mixin;

import java.util.Set;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.core.Direction;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CubeDefinition.class)
public interface CubeDefinitionAccessor {
	@Invoker("<init>")
	static CubeDefinition mobends$create(String comment, float u, float v, float x, float y, float z,
			float width, float height, float depth, CubeDeformation grow, boolean mirror,
			float texScaleU, float texScaleV, Set<Direction> visibleFaces) {
		throw new AssertionError();
	}

	@Accessor("origin") Vector3fc mobends$origin();
	@Accessor("dimensions") Vector3fc mobends$dimensions();
	@Accessor("texCoord") UVPair mobends$texCoord();
	@Accessor("texScale") UVPair mobends$texScale();
	@Accessor("grow") CubeDeformation mobends$grow();
	@Accessor("mirror") boolean mobends$mirror();
	@Accessor("visibleFaces") Set<Direction> mobends$visibleFaces();
}
