package io.papermc.paper.transforms.net.minecraft.world.entity.ai.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RandomPositionGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access PathType", """
        import net.minecraft.world.level.material.Fluid;
        """);
        source.insert("after RandomPositionGenerator/a(EntityCreature, int, int, int, Vec3D, boolean, double, ToDoubleFunction<BlockPosition>, boolean, int, int, boolean)/call locY", """
                        if (!entitycreature.world.isLoaded(blockposition2)) continue; // Paper
        """);
        source.replace("before RandomPositionGenerator/a(EntityCreature, int, int, int, Vec3D, boolean, double, ToDoubleFunction<BlockPosition>, boolean, int, int, boolean)/call getFluid", "before RandomPositionGenerator/a(EntityCreature, int, int, int, Vec3D, boolean, double, ToDoubleFunction<BlockPosition>, boolean, int, int, boolean)/call i", """
                            Fluid fluid = entitycreature.world.getFluidIfLoaded(blockposition2); // Paper
                            if (flag || (fluid != null && !fluid.a((Tag) TagsFluid.WATER))) { // Paper
        """);
    }
}
