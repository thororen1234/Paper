package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RandomPositionGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.14.4 {
        source.insert("before RandomPositionGenerator/a(EntityCreature, int, int, Vec3D, boolean, double, ToDoubleFunction<BlockPosition>)/conditional_or", """
                        if (!entitycreature.world.isLoaded(blockposition2)) continue; // Paper
        """);
        //?} else {
        /*source.insert("before RandomPositionGenerator/a(EntityCreature, int, int, Vec3D, boolean, double)/call f", """
                        if (!entitycreature.world.isLoaded(blockposition1)) continue; // Paper
        """);
        *///?}
        source.replace("head RandomPositionGenerator/b(BlockPosition, EntityCreature)", "tail RandomPositionGenerator/b(BlockPosition, EntityCreature)", """
                Fluid fluid = entitycreature.world.getFluidIfLoaded(blockposition); // Paper
                return fluid != null && fluid.a(TagsFluid.WATER); // Paper
        """);
    }
}
