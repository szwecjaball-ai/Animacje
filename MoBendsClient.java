package me.skaffy.client;

import me.skaffy.mobends.anim.BendsTicker;
import me.skaffy.mobends.render.BendsCapeLayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;

public final class MoBendsClient implements ClientModInitializer {
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> BendsTicker.onClientTick());
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) {
				helper.register(new BendsCapeLayer((RenderLayerParent) avatar));
			}
		});
	}
}
