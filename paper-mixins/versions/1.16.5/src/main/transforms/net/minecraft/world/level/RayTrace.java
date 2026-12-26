package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RayTrace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RayTrace/<init>(Vec3D, Vec3D, RayTrace.BlockCollisionOption, RayTrace.FluidCollisionOption, Entity)/call a", "tail RayTrace/<init>(Vec3D, Vec3D, RayTrace.BlockCollisionOption, RayTrace.FluidCollisionOption, Entity)", """
                this.e = (entity == null) ? VoxelShapeCollision.a() : VoxelShapeCollision.a(entity); // CraftBukkit
        """);
        source.replace("before RayTrace/FluidCollisionOption/<init>(Predicate)", "head RayTrace/FluidCollisionOption/<init>(Predicate)", """
                private FluidCollisionOption(Predicate<Fluid> predicate) { // CraftBukkit - decompile error
        """);
    }
}
