package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VoxelShapes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VoxelShapes/a(AxisAlignedBB)", """
            public static final VoxelShape of(AxisAlignedBB axisAlignedbb) { return VoxelShapes.a(axisAlignedbb); } // Paper - OBFHELPER
        """);
        source.insert("before VoxelShapes/c(VoxelShape, VoxelShape, OperatorBoolean)", """
            public static final boolean applyOperation(VoxelShape voxelshape, VoxelShape voxelshape1, OperatorBoolean operatorboolean) { return VoxelShapes.c(voxelshape, voxelshape1, operatorboolean); } // Paper - OBFHELPER
        """);
    }
}
