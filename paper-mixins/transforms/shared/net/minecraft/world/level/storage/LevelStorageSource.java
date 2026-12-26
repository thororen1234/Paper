package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelStorageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LevelStorageSource/getLevelDataAndDimensions(LevelStorageSource.LevelStorageAccess, Dynamic<?>, WorldDataConfiguration, Registry<LevelStem>, HolderLookup.Provider)/registryAccess", """
                , final ResourceKey<Level> dimension // Paper - pass dimension
        """);
        source.insert("before LevelStorageSource/getLevelDataAndDimensions(LevelStorageSource.LevelStorageAccess, Dynamic<?>, WorldDataConfiguration, Registry<LevelStem>, HolderLookup.Provider)/call getFileFixer", """
                // Paper start - Regenerate missing overworld world gen settings
                return getLevelDataAndDimensions(worldAccess, levelDataTag, dataConfiguration, datapackDimensions, registryAccess, dimension, () -> {
                    // Preserve dimension settings if we got them from the datapack
                    WorldDimensions defaultDimensions = datapackDimensions.containsKey(LevelStem.OVERWORLD)
                        ? new WorldDimensions(datapackDimensions)
                        : net.minecraft.world.level.levelgen.presets.WorldPresets.createNormalWorldDimensions(registryAccess);
                    return new WorldGenSettings(WorldOptions.defaultWithRandomSeed(), defaultDimensions);
                });
            }

            public static LevelDataAndDimensions getLevelDataAndDimensions(
                final LevelStorageSource.LevelStorageAccess worldAccess,
                final Dynamic<?> levelDataTag,
                final WorldDataConfiguration dataConfiguration,
                final Registry<LevelStem> datapackDimensions,
                final HolderLookup.Provider registryAccess,
                final ResourceKey<Level> dimension,
                final java.util.function.Supplier<WorldGenSettings> worldGenSettingsFactory
            ) {
                // Paper end - Regenerate missing overworld world gen settings
        """);
        source.replace("LevelStorageSource/getLevelDataAndDimensions(LevelStorageSource.LevelStorageAccess, Dynamic<?>, WorldDataConfiguration, Registry<LevelStem>, HolderLookup.Provider)/call readExistingSavedData", """
                WorldGenSettings worldGenSettings = readExistingSavedData(worldAccess, dimension, registryAccess, WorldGenSettings.TYPE) // Paper - pass dimension
        """);
        source.replace("before LevelStorageSource/getLevelDataAndDimensions(LevelStorageSource.LevelStorageAccess, Dynamic<?>, WorldDataConfiguration, Registry<LevelStem>, HolderLookup.Provider)/call error", "after LevelStorageSource/getLevelDataAndDimensions(LevelStorageSource.LevelStorageAccess, Dynamic<?>, WorldDataConfiguration, Registry<LevelStem>, HolderLookup.Provider)/call message", """
                            // Paper start - Regenerate missing overworld world gen settings
                            Path dataLocation = WorldGenSettings.TYPE.id().withSuffix(".dat").resolveAgainst(worldAccess.getDimensionPath(dimension).resolve(LevelResource.DATA.id()));
                            if (!Files.notExists(dataLocation, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                                throw new IllegalStateException("Unable to read or access the world gen settings file " + dataLocation + ". " + error.message());
                            }
                            LOGGER.warn(
                                "World gen settings file is missing! Regenerating settings from server.properties: {}",
                                dataLocation
        """);
        source.replace("LevelStorageSource/getLevelDataAndDimensions(LevelStorageSource.LevelStorageAccess, Dynamic<?>, WorldDataConfiguration, Registry<LevelStem>, HolderLookup.Provider)/call defaultWithRandomSeed", """
                            return worldGenSettingsFactory.get();
                            // Paper end - Regenerate missing overworld world gen settings
        """);
        if (source.version().equals("26.3")) {
            source.replace("LevelStorageSource/readExistingSavedData(LevelStorageSource.LevelStorageAccess, HolderLookup.Provider, SavedDataType<T>)/access", """
                    final LevelStorageSource.LevelStorageAccess access, final ResourceKey<Level> dimension, final HolderLookup.Provider registryAccess, final SavedDataType<T> savedDataType // Paper - pass dimension
            """);
            source.replace("LevelStorageSource/readExistingSavedData(LevelStorageSource.LevelStorageAccess, HolderLookup.Provider, SavedDataType<T>)/call id", """
                    Path dataLocation = savedDataType.id().withSuffix(".dat").resolveAgainst(access.getDimensionPath(dimension).resolve(LevelResource.DATA.id())); // Paper - use dimension scoped data (we 'demote' some data from global and add our own dimension scoped data)
            """);
            source.replace("LevelStorageSource/validateAndCreateAccess(String)/call validateDirectory", """
                    List<ForbiddenSymlinkInfo> validationResults = Boolean.getBoolean("paper.disableWorldSymlinkValidation") ? List.of() : this.worldDirValidator.validateDirectory(levelPath, true); // Paper - add skipping of symlinks scan
            """);
        } else {
            source.replace("LevelStorageSource/readExistingSavedData(LevelStorageSource.LevelStorageAccess, HolderGetter.Provider, SavedDataType<T>)/access", """
                    final LevelStorageSource.LevelStorageAccess access, final ResourceKey<Level> dimension, final HolderGetter.Provider registryAccess, final SavedDataType<T> savedDataType // Paper - pass dimension
            """);
            source.replace("LevelStorageSource/readExistingSavedData(LevelStorageSource.LevelStorageAccess, HolderGetter.Provider, SavedDataType<T>)/call id", """
                    Path dataLocation = savedDataType.id().withSuffix(".dat").resolveAgainst(access.getDimensionPath(dimension).resolve(LevelResource.DATA.id())); // Paper - use dimension scoped data (we 'demote' some data from global and add our own dimension scoped data)
            """);
            source.replace("LevelStorageSource/validateAndCreateAccess(String)/call validateDirectory", """
                    if (!Boolean.getBoolean("paper.disableWorldSymlinkValidation")) this.worldDirValidator.validateDirectory(levelPath, true); // Paper - add skipping of symlinks scan
            """);
        }
    }
}
