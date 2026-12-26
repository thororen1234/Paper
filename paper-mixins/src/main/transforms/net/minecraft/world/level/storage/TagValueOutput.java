package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagValueOutput implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before TagValueOutput/createWithContext(ProblemReporter, HolderLookup.Provider)", """
                // Paper start - utility methods
                public static TagValueOutput createWrappingGlobal(
                    final ProblemReporter problemReporter,
                    final CompoundTag output
                ) {
                    return new TagValueOutput(problemReporter, NbtOps.INSTANCE, output);
                }

                public static TagValueOutput createWrappingWithContext(
                    final ProblemReporter problemReporter,
                    final HolderLookup.Provider lookup,
                    final CompoundTag output
                ) {
                    return new TagValueOutput(problemReporter, lookup.createSerializationContext(NbtOps.INSTANCE), output);
                }
                // Paper end - utility methods

            """);
        } else {
            source.insert("before TagValueOutput/createWithContext(ProblemReporter, HolderGetter.Provider)", """
                // Paper start - utility methods
                public static TagValueOutput createWrappingGlobal(
                    final ProblemReporter problemReporter,
                    final CompoundTag output
                ) {
                    return new TagValueOutput(problemReporter, NbtOps.INSTANCE, output);
                }

                public static TagValueOutput createWrappingWithContext(
                    final ProblemReporter problemReporter,
                    final HolderGetter.Provider lookup,
                    final CompoundTag output
                ) {
                    return new TagValueOutput(problemReporter, lookup.createSerializationContext(NbtOps.INSTANCE), output);
                }
                // Paper end - utility methods
            """);
        }
    }
}
