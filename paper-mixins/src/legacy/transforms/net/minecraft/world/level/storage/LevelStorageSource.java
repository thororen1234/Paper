package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelStorageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)/i", """
                int i = NbtUtils.getDataVersion(nbttagcompound1, -1); final int version = i; // Paper - obfuscation helpers
        """);
        source.insert("before LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)/block [2/3]", """
                // Paper start - replace data conversion system
        """);
        source.replace("LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)/access PLAYER", """
                    return new Dynamic<>(
                        NbtOps.INSTANCE,
                        ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(
                            ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.PLAYER,
                            (net.minecraft.nbt.CompoundTag)dynamic1.getValue(),
                            version, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()
                        )
                    );
        """);
        source.insert("after LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)/block [2/3]", """
                // Paper end - replace data conversion system
        """);
        //? if >= 1.21.1 {
        source.replace("after LevelStorageSource/validateAndCreateAccess(String, ResourceKey<LevelStem>)/path", "after LevelStorageSource/validateAndCreateAccess(String, ResourceKey<LevelStem>)/list", """
                List<ForbiddenSymlinkInfo> list = Boolean.getBoolean("paper.disableWorldSymlinkValidation") ? List.of() : this.worldDirValidator.validateDirectory(path, true); // Paper - add skipping of symlinks scan
        """);
        //?}
    }
}
