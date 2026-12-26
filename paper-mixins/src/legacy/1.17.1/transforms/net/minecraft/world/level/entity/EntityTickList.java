package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTickList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityTickList", "after EntityTickList/iterated", """
            private final io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<Entity> entities = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>(true); // Paper - rewrite this, always keep this updated - why would we EVER tick an entity that's not ticking?
        """);
        source.replace(
            //? if >= 1.20.4 {
            "head EntityTickList/ensureActiveIsNotIterated()", "tail EntityTickList/ensureActiveIsNotIterated()",
            //?} else {
            /*"head EntityTickList/ensureActiveIsNotIterated()", "after EntityTickList/ensureActiveIsNotIterated()/if",
            *///?}
            """
                // Paper - replace with better logic, do not delay removals
        """);
        source.insert("head EntityTickList/add(Entity)", """
                io.papermc.paper.util.TickThread.ensureTickThread("Asynchronous entity ticklist addition"); // Paper
        """);
        source.replace("before EntityTickList/add(Entity)/call put", "tail EntityTickList/add(Entity)", """
                this.entities.add(entity); // Paper - replace with better logic, do not delay removals/additions
        """);
        source.insert("head EntityTickList/remove(Entity)", """
                io.papermc.paper.util.TickThread.ensureTickThread("Asynchronous entity ticklist removal"); // Paper
        """);
        source.replace("before EntityTickList/remove(Entity)/call getId", "tail EntityTickList/remove(Entity)", """
                this.entities.remove(entity); // Paper - replace with better logic, do not delay removals/additions
        """);
        source.replace("head EntityTickList/contains(Entity)", "tail EntityTickList/contains(Entity)", """
                return this.entities.contains(entity); // Paper - replace with better logic, do not delay removals/additions
        """);
        source.replace("head EntityTickList/forEach(Consumer<Entity>)", "tail EntityTickList/forEach(Consumer<Entity>)/block [6/6]", """
                io.papermc.paper.util.TickThread.ensureTickThread("Asynchronous entity ticklist iteration"); // Paper
                // Paper start - replace with better logic, do not delay removals/additions
                // To ensure nothing weird happens with dimension travelling, do not iterate over new entries...
                // (by dfl iterator() is configured to not iterate over new entries)
                io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet.Iterator<Entity> iterator = this.entities.iterator();
                try {
                    while (iterator.hasNext()) {
                        action.accept(iterator.next());
        """);
        //? if >= 1.20.4 {
        source.insert("after EntityTickList/forEach(Consumer<Entity>)/try",
        //?} else {
        /*source.replace("after EntityTickList/forEach(Consumer<Entity>)/try", "tail EntityTickList/forEach(Consumer<Entity>)/block [3/6]",
        *///?}
            """
                } finally {
                    iterator.finishedIterating();
        """);
        source.insert("tail EntityTickList/forEach(Consumer<Entity>)", """
                // Paper end - replace with better logic, do not delay removals/additions
        """);
    }
}
