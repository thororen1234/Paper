package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagValueInput implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before TagValueInput/create(ProblemReporter, HolderLookup.Provider, CompoundTag)", """
                // Paper start - utility methods
                public static ValueInput createGlobal(
                    final ProblemReporter problemReporter,
                    final CompoundTag compoundTag
                ) {
                    return create(problemReporter, net.minecraft.server.MinecraftServer.getServer().registryAccess(), compoundTag);
                }
                // Paper end - utility methods

            """);
        } else {
            source.insert("before TagValueInput/create(ProblemReporter, HolderGetter.Provider, CompoundTag)", """
                // Paper start - utility methods
                public static ValueInput createGlobal(
                    final ProblemReporter problemReporter,
                    final CompoundTag compoundTag
                ) {
                    return create(problemReporter, net.minecraft.server.MinecraftServer.getServer().registryAccess(), compoundTag);
                }
                // Paper end - utility methods
            """);
        }
    }
}
