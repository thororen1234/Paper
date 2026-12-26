package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTickList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityTickList", "after EntityTickList/iterated", """
            private final ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet<net.minecraft.world.entity.Entity> entities = new ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet<>(); // Paper - rewrite chunk system
        """);
        source.replace("head EntityTickList/ensureActiveIsNotIterated()", "tail EntityTickList/ensureActiveIsNotIterated()", """
                // Paper - rewrite chunk system
        """);
        source.replace("before EntityTickList/add(Entity)/call put", "tail EntityTickList/add(Entity)", """
                this.entities.add(entity); // Paper - rewrite chunk system
        """);
        source.replace("before EntityTickList/remove(Entity)/call getId", "tail EntityTickList/remove(Entity)", """
                this.entities.remove(entity); // Paper - rewrite chunk system
        """);
        source.replace("head EntityTickList/contains(Entity)", "tail EntityTickList/contains(Entity)", """
                return this.entities.contains(entity); // Paper - rewrite chunk system
        """);
        source.replace("head EntityTickList/forEach(Consumer<Entity>)", "tail EntityTickList/forEach(Consumer<Entity>)/block [6/6]",
        //? if >= 1.21.4 {
            """
                // Paper start - rewrite chunk system
                // To ensure nothing weird happens with dimension travelling, do not iterate over new entries...
                // (by dfl iterator() is configured to not iterate over new entries)
                final ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet.Iterator<Entity> iterator = this.entities.iterator();
                try {
                    while (iterator.hasNext()) {
                        entity.accept(iterator.next());
        """);
        //?} else {
        /*    """
                // Paper start - rewrite chunk system
                // To ensure nothing weird happens with dimension travelling, do not iterate over new entries...
                // (by dfl iterator() is configured to not iterate over new entries)
                final ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet.Iterator<Entity> iterator = this.entities.iterator();
                try {
                    while (iterator.hasNext()) {
                        action.accept(iterator.next());
        """);
        *///?}
        source.insert("after EntityTickList/forEach(Consumer<Entity>)/try", """
                } finally {
                    iterator.finishedIterating();
        """);
        source.insert("tail EntityTickList/forEach(Consumer<Entity>)", """
                // Paper end - rewrite chunk system
        """);
    }
}
