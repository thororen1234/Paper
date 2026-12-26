package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityEnderChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntityEnderChest", "head TileEntityEnderChest", """
        public class TileEntityEnderChest extends TileEntity { // Paper - Remove ITickable
        """);
        source.replace("TileEntityEnderChest/a", """
            public float a; // Paper - lid angle
        """);
        source.replace("after TileEntityEnderChest/f", "after TileEntityEnderChest/g", """
            public int g; // Paper - Number of viewers
        """);
        source.insert("head TileEntityEnderChest/F_()", """
                // Paper start - Disable all of this, just in case this does get ticked
                /*
        """);
        source.insert("after TileEntityEnderChest/F_()/if [3/7]", """
                */
                // Paper end
        """);
        source.insert("before TileEntityEnderChest/a()/int_literal", """

                // Paper start - Move enderchest open sounds out of the tick loop
                if (this.g > 0 && this.a == 0.0F) {
                    this.a = 0.7F;

                    double d1 = (double) this.getPosition().getX() + 0.5D;
                    double d0 = (double) this.getPosition().getZ() + 0.5D;

                    this.world.a((EntityHuman) null, d1, (double) this.getPosition().getY() + 0.5D, d0, SoundEffects.aQ, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                }
                // Paper end

        """);
        source.insert("before TileEntityEnderChest/e()/int_literal", """

                // Paper start - Move enderchest close sounds out of the tick loop
                if (this.g == 0 && this.a > 0.0F || this.g > 0 && this.a < 1.0F) {
                    double d0 = (double) this.getPosition().getX() + 0.5D;
                    double d2 = (double) this.getPosition().getZ() + 0.5D;

                    this.world.a((EntityHuman) null, d0, (double) this.getPosition().getY() + 0.5D, d2, SoundEffects.aP, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                    this.a = 0.0F;
                }
                // Paper end

        """);
    }
}
