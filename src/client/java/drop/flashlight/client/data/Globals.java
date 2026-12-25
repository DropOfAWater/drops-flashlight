/*
 * Copyright (C) 2026 A_drop_of_water
 * SPDX-License-Identifier: GPL-3.0-only
 */
package drop.flashlight.client.data;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;

public class Globals {
    public static boolean isEnabled = false;
    public static int toggleKeyDownTickTime = 0;

    public static final String MOD_ID = "drops-flashlight";
    public static Minecraft client = Minecraft.getInstance();

    public static ArrayList<Int3D> chunksToRebuild = new ArrayList<>();
    public static ArrayList<Int3D> oldChunksToRebuild = new ArrayList<>();
    public static volatile ArrayList<Int3D> toBeLit = new ArrayList<>();

    // public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
}
