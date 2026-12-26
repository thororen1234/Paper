package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityEnderChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntityEnderChest", "head TileEntityEnderChest", """
        public class TileEntityEnderChest extends TileEntity { // PaperSpigot - remove IUpdatePlayerListBox
        """);
        source.replace("TileEntityEnderChest/a", """
            public float a; // PaperSpigot - lidAngle
        """);
        source.replace("after TileEntityEnderChest/f", "after TileEntityEnderChest/g", """
            public int g; // PaperSpigot - numPlayersUsing
        """);
        source.insert("head TileEntityEnderChest/c()", """
                // PaperSpigot start - Move enderchest sound handling out of the tick loop
                /*
        """);
        source.replace("after TileEntityEnderChest/c()/if [3/7]", "tail TileEntityEnderChest/c()", """
                */
                // PaperSpigot end
        """);
        source.insert("before TileEntityEnderChest/b()/int_literal", """

                // PaperSpigot start - Move enderchest open sounds out of the tick loop
                if (this.g > 0 && this.a == 0.0F) {
                    this.a = 0.7F;

                    double d1 = (double) this.getPosition().getX() + 0.5D;
                    double d0 = (double) this.getPosition().getZ() + 0.5D;

                    this.world.makeSound(d1, (double) this.getPosition().getY() + 0.5D, d0, "random.chestopen", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                }
                // PaperSpigot end

        """);
        source.insert("before TileEntityEnderChest/d()/int_literal", """

                // PaperSpigot start - Move enderchest close sounds out of the tick loop
                if (this.g == 0 && this.a > 0.0F || this.g > 0 && this.a < 1.0F) {
                    double d0 = (double) this.getPosition().getX() + 0.5D;
                    double d2 = (double) this.getPosition().getZ() + 0.5D;

                    this.world.makeSound(d0, (double) this.getPosition().getY() + 0.5D, d2, "random.chestclosed", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                    this.a = 0.0F;
                }
                // PaperSpigot end

        """);
    }
}
