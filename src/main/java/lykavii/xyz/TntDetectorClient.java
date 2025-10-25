package lykavii.xyz;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;

public class TntDetectorClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ModCommands.register();

		ClientEntityEvents.ENTITY_LOAD.register(this::onEntityLoad);

		HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
			NotificationManager.render(drawContext, tickCounter.getTickDelta(true));
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			NotificationManager.tick();
		});
	}

	private void onEntityLoad(Entity entity, ClientWorld world) {

		if (entity instanceof TntEntity tnt) {

			MinecraftClient client = MinecraftClient.getInstance();
			if (client.player == null) {
				return;
			}

			double distanceSq = client.player.getPos().squaredDistanceTo(tnt.getPos());

			if (distanceSq <= Config.detectionDistanceSquared) {

				int fuseTicks = tnt.getFuse();
				long explosionTime = System.currentTimeMillis() + (fuseTicks * 50L);
				double distanceBlocks = Math.sqrt(distanceSq);

				String title = "WARNING!";
				String distanceText = String.format("TNT (%.1fm)!", distanceBlocks);

				NotificationManager.show(title, distanceText, explosionTime, tnt.getId());
			}
		}
	}
}