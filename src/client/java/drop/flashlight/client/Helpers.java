/*
 * Copyright (C) 2026 A_drop_of_water
 * SPDX-License-Identifier: GPL-3.0-only
 */
package drop.flashlight.client;

import drop.flashlight.client.data.Int3D;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec2;

import static drop.flashlight.client.data.Globals.*;
import static drop.flashlight.client.data.Globals.chunksToRebuild;

public class Helpers {

    public static Int3D rayCastBlockPos(Minecraft client, double distance, int Ox, int Oy, int Oz) {

        if (client.player == null) return new Int3D(0, -65, 0);

        BlockPos playerBlockPos = client.player.blockPosition().offset(0, 1, 0);
        int x = playerBlockPos.getX() + Ox, y = playerBlockPos.getY() + Oy, z = playerBlockPos.getZ() + Oz;

        Vec2 rotation = client.player.getRotationVector();
        double cameraX = -rotation.x;
        double cameraY = -rotation.y;

        double dy = distance * Math.sin(Math.toRadians(cameraX));
        double dz = distance * Math.cos(Math.toRadians(cameraX)) * Math.cos(Math.toRadians(cameraY));
        double dx = distance * Math.cos(Math.toRadians(cameraX)) * Math.sin(Math.toRadians(cameraY));

        return new Int3D(x + (int)Math.round(dx), y + (int)Math.round(dy), z + (int)Math.round(dz));
    }

    public static void appendArrays(Int3D posInt3D) {

        if (client.level == null) return;
        if (!toBeLit.contains(posInt3D)) toBeLit.add(posInt3D);

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {

                Int3D offsetposInt3D = posInt3D.offset(x, 0, z);
                ChunkPos calculatedChunkPos = client.level.getChunk(offsetposInt3D.toBlockPos()).getPos();
                int approxChunkY = offsetposInt3D.y() / 16;

                for (int y = approxChunkY - 2; y <= approxChunkY + 2; y++) {
                    Int3D chunkPosInt3D = new Int3D(calculatedChunkPos.x(), y, calculatedChunkPos.z());
                    if (!chunksToRebuild.contains(chunkPosInt3D)) chunksToRebuild.add(chunkPosInt3D);
                }
            }
        }
    }
}
