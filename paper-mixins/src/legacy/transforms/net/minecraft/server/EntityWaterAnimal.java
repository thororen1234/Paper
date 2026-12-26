package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWaterAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.11.2 {
            "head EntityWaterAnimal/cM()", "tail EntityWaterAnimal/cM()",
            //?} else if >= 1.10.2 {
            /*"head EntityWaterAnimal/cK()", "tail EntityWaterAnimal/cK()",
            *///?} else {
            /*"head EntityWaterAnimal/cG()", "tail EntityWaterAnimal/cG()",
            *///?}
            """
                // Paper start - Don't let water mobs spawn in non-water blocks
                // Based around EntityAnimal's implementation
                int i = MathHelper.floor(this.locX);
                int j = MathHelper.floor(this.getBoundingBox().b); // minY of bounding box
                int k = MathHelper.floor(this.locZ);
                Block block = this.world.getType(new BlockPosition(i, j, k)).getBlock();

                return block == Blocks.WATER || block == Blocks.FLOWING_WATER;
                // Paper end
        """);
    }
}
