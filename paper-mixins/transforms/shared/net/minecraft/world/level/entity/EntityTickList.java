package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTickList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityTickList/active", "after EntityTickList/iterated", """
            private final ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet<net.minecraft.world.entity.Entity> entities = new ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet<>(); // Paper - rewrite chunk system
        """);
        source.replace("EntityTickList/ensureActiveIsNotIterated()/if", "        // Paper - rewrite chunk system\n");
        source.replace("EntityTickList/add(Entity)/call put", "        this.entities.add(entity); // Paper - rewrite chunk system\n");
        source.replace("EntityTickList/remove(Entity)/call getId", "        this.entities.remove(entity); // Paper - rewrite chunk system\n");
        source.replace("EntityTickList/contains(Entity)/call getId", "        return this.entities.contains(entity); // Paper - rewrite chunk system\n");
        source.replace("before EntityTickList/forEach(Consumer<Entity>)/not_equal_to", "before EntityTickList/forEach(Consumer<Entity>)/try", """
                // Paper start - rewrite chunk system
                // To ensure nothing weird happens with dimension travelling, do not iterate over new entries...
                // (by dfl iterator() is configured to not iterate over new entries)
                final ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet.Iterator<Entity> iterator = this.entities.iterator();
        """);
        source.replace("before EntityTickList/forEach(Consumer<Entity>)/call values", "after EntityTickList/forEach(Consumer<Entity>)/call accept", """
                    while (iterator.hasNext()) {
                        output.accept(iterator.next());
        """);
        source.replace("EntityTickList/forEach(Consumer<Entity>)/use this [4/4]", "            iterator.finishedIterating();\n");
        source.insert("after EntityTickList/forEach(Consumer<Entity>)/try", "        // Paper end - rewrite chunk system\n");
    }
}
