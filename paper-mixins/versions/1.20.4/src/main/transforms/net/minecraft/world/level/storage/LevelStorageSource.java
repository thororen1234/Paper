package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelStorageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)/i", """
                int i = NbtUtils.getDataVersion(nbttagcompound1, -1); final int version = i; // Paper - obfuscation helpers
        """);
        source.replace("after LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)/dynamic1", "after LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)/dynamic2", """
                Dynamic<?> dynamic2 = LevelStorageSource.dank(dynamic1, version); // Paper
        """);
        source.insert("after LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)", """

            // Paper start
            private static <T> Dynamic<T> dank(final Dynamic<T> input, final int version) {
                return new Dynamic<>(input.getOps(), (T) ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.PLAYER, (CompoundTag)input.getValue(), version, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()));
            }
            // Paper end
        """);
    }
}
