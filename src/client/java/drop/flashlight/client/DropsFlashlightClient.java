/*
 * Copyright (C) 2026 A_drop_of_water
 * SPDX-License-Identifier: GPL-3.0-only
 */
package drop.flashlight.client;

import com.mojang.blaze3d.platform.InputConstants;
import drop.flashlight.client.data.Int3D;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

import static drop.flashlight.client.Helpers.*;
import static drop.flashlight.client.data.Globals.*;

public class DropsFlashlightClient implements ClientModInitializer {

	KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(MOD_ID, "drops_flashlight")
	);

	KeyMapping toggleFlashlightKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping(
					"key.drops-flashlight.toggle_flashlight",
					InputConstants.Type.KEYBOARD,
					InputConstants.KEY_EQUALS,
					CATEGORY
			)
	);

	@Override
	public void onInitializeClient() {

		ClientTickEvents.END_CLIENT_TICK.register(_ -> {

			if (client.player == null) return;
			if (toggleFlashlightKey.isDown()) { toggleKeyDownTickTime += 1; return; }

			if (toggleKeyDownTickTime > 0) {

				isEnabled = !isEnabled;
				toggleKeyDownTickTime = 0;

				client.player.playSound(SoundEvents.COMPARATOR_CLICK, 0.5f, 1.0f);
				if (isEnabled) client.player.sendOverlayMessage(Component.literal("Flashlight [").append(Component.literal("ON").withColor(0xff00ff00)).append(Component.literal("]")));
				else client.player.sendOverlayMessage(Component.literal("Flashlight [").append(Component.literal("OFF").withColor(0xffff0000)).append(Component.literal("]")));
			}
		});

		ClientTickEvents.START_LEVEL_TICK.register(_ -> {

			if (!isEnabled) return;
			if (client.level == null) return;
			if (client.player == null) return;

			float expansionRate = 5;
			int lightRange = 16;
			BlockPos clientBlockPos = client.player.blockPosition();
			Int3D clientPosInt3D = new Int3D(clientBlockPos.getX(), clientBlockPos.getY(), clientBlockPos.getZ());

			toBeLit.clear();
			appendArrays(clientPosInt3D);
			appendArrays(clientPosInt3D.offset(0, 1, 0));

			for (int i = 0; i < lightRange; i++) {

				int minY = Math.round((-i - 2) / expansionRate);
				int maxDistance = Math.round(i / expansionRate);
				int maxDistanceSquared = maxDistance * maxDistance;

				for (int x = -maxDistance; x <= maxDistance; x++)
					for (int y = minY; y <= maxDistance; y++)
						for (int z = -maxDistance; z <= maxDistance; z++)
							if (x * x + y * y + z * z <= maxDistanceSquared)
								appendArrays(rayCastBlockPos(client, i, x, y, z));
			}

			oldChunksToRebuild.removeAll(chunksToRebuild);
			for (Int3D chunkPos : oldChunksToRebuild) client.levelExtractor.setSectionDirty(chunkPos.x(), chunkPos.y(), chunkPos.z());
			oldChunksToRebuild.clear();
			oldChunksToRebuild.addAll(chunksToRebuild);

			for (Int3D chunkPos : chunksToRebuild) client.levelExtractor.setSectionDirty(chunkPos.x(), chunkPos.y(), chunkPos.z());
			chunksToRebuild.clear();
		});
	}
}
