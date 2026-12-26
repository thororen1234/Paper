package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntitySection/chunkStatus", """
            // Paper start - track number of items and minecarts
            public int itemCount;
            public int inventoryEntityCount;
            // Paper end
        """);
        source.insert("head EntitySection/add(T)", """
                // Paper start
                if (obj instanceof net.minecraft.world.entity.item.ItemEntity) {
                    this.itemCount++;
                } else if (obj instanceof net.minecraft.world.Container) {
                    this.inventoryEntityCount++;
                }
                // Paper end
        """);
        source.insert("head EntitySection/remove(T)", """
                // Paper start
                if (obj instanceof net.minecraft.world.entity.item.ItemEntity) {
                    this.itemCount--;
                } else if (obj instanceof net.minecraft.world.Container) {
                    this.inventoryEntityCount--;
                }
                // Paper end
        """);
        source.replace("after EntitySection/getEntities(EntityTypeTest<T, U>, Predicate<? super U>, Consumer<? super U>)/call test", "after EntitySection/getEntities(EntityTypeTest<T, U>, Predicate<? super U>, Consumer<? super U>)/call accept", """
                        action.accept(object2); // Paper - decompile fix
        """);
    }
}
