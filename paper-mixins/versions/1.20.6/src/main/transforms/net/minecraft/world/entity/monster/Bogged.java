package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bogged implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Bogged/spawnShearedMushrooms()", """
                // Paper start - shear drops API
                this.generateShearedMushrooms(stack -> {
                    this.forceDrops = true;
                    this.spawnAtLocation(stack);
                    this.forceDrops = false;
                });
            }
            private void generateShearedMushrooms(java.util.function.Consumer<ItemStack> stackConsumer) {
                // Paper end - shear drops API
        """);
        source.replace("after Bogged/spawnShearedMushrooms()/itemStack", "after Bogged/spawnShearedMushrooms()/expression_statement", """
                        stackConsumer.accept(itemStack); // Paper
        """);
        source.insert("after Bogged/spawnShearedMushrooms()", """

            // Paper start - shear drops API
            @Override
            public java.util.List<ItemStack> generateDefaultDrops() {
                final java.util.List<ItemStack> drops = new java.util.ArrayList<>();
                this.generateShearedMushrooms(drops::add);
                return drops;
            }
            // Paper end - shear drops API
        """);
    }
}
