package com.Infinity.Nexus.Core.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public class GetNewAABB {

    public static AABB getAABB(double x, double y, double z, double width, double height, double length) {
        return new AABB(x, y, z, width, height, length);
    }

    public static AABB getAABB(BlockPos posStart, BlockPos posEnd) {
            return new AABB(posStart.getX(), posStart.getY(), posStart.getZ(), posEnd.getX(), posEnd.getY(), posEnd.getZ());
    }

    public static AABB getAABB(BlockPos pos) {
        return new AABB(pos);
    }
}
