/*
 * Copyright (C) 2026 A_drop_of_water
 * SPDX-License-Identifier: GPL-3.0-only
 */
package drop.flashlight.client.data;

import net.minecraft.core.BlockPos;

public record Int3D(int x, int y, int z) {
    public Int3D offset(int x, int y, int z) { return new Int3D(this.x + x, this.y + y, this.z + z); }
    public BlockPos toBlockPos() { return new BlockPos(this.x, this.y, this.z); }
}
