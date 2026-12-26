package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemMilkBucket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.github.paperspigot.PaperSpigotConfig; // PaperSpigot
        """);
        source.insert("after ItemMilkBucket/b(ItemStack, World, EntityHuman)/call b", """
                // PaperSpigot start - Stackable Buckets
                if (PaperSpigotConfig.stackableMilkBuckets) {
                    if (itemstack.count <= 0) {
                        return new ItemStack(Items.BUCKET);
                    } else if (!entityhuman.inventory.pickup(new ItemStack(Items.BUCKET))) {
                        entityhuman.drop(new ItemStack(Items.BUCKET), false);
                    }
                }
                // PaperSpigot end
        """);
    }
}
