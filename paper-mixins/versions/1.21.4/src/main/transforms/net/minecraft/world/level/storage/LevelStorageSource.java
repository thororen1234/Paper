package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelStorageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LevelStorageSource/getLevelDataAndDimensions(Dynamic<?>, WorldDataConfiguration, Registry<LevelStem>, HolderLookup.Provider)/return", """
                primaryLevelData.pdc = (Tag) dynamic.getElement("BukkitValues", null); // CraftBukkit - Add PDC to world
        """);
        source.replace("LevelStorageSource/readLevelDataTagFixed(Path, DataFixer)/assignment", """
                dynamic = dynamic.update("Player", dynamic1 -> new Dynamic(dynamic1.getOps(), ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.PLAYER, (net.minecraft.nbt.CompoundTag)dynamic1.getValue(), dataVersion, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()))); // Paper - replace data conversion system
        """);
        source.replace("before LevelStorageSource/validateAndCreateAccess(String)", "after LevelStorageSource/validateAndCreateAccess(String)/saveName", """
            public LevelStorageSource.LevelStorageAccess validateAndCreateAccess(String saveName, ResourceKey<LevelStem> dimensionType) throws IOException, ContentValidationException { // CraftBukkit
        """);
        source.replace("LevelStorageSource/validateAndCreateAccess(String)/list", """
                List<ForbiddenSymlinkInfo> list = Boolean.getBoolean("paper.disableWorldSymlinkValidation") ? List.of() : this.worldDirValidator.validateDirectory(levelPath, true); // Paper - add skipping of symlinks scan
        """);
        source.replace("LevelStorageSource/validateAndCreateAccess(String)/return", """
                    return new LevelStorageSource.LevelStorageAccess(saveName, levelPath, dimensionType); // CraftBukkit
        """);
        source.replace("before LevelStorageSource/createAccess(String)", "after LevelStorageSource/createAccess(String)/saveName", """
            public LevelStorageSource.LevelStorageAccess createAccess(String saveName, ResourceKey<LevelStem> dimensionType) throws IOException { // CraftBukkit
        """);
        source.replace("before LevelStorageSource/createAccess(String)/return", "tail LevelStorageSource/createAccess(String)", """
                return new LevelStorageSource.LevelStorageAccess(saveName, levelPath, dimensionType); // CraftBukkit
        """);
        source.insert("before LevelStorageSource/LevelCandidates", """
            // CraftBukkit start
            public static Path getStorageFolder(Path path, ResourceKey<LevelStem> dimensionType) {
                if (dimensionType == LevelStem.OVERWORLD) {
                    return path;
                } else if (dimensionType == LevelStem.NETHER) {
                    return path.resolve("DIM-1");
                } else if (dimensionType == LevelStem.END) {
                    return path.resolve("DIM1");
                } else {
                    return path.resolve("dimensions").resolve(dimensionType.location().getNamespace()).resolve(dimensionType.location().getPath());
                }
            }
            // CraftBukkit end

        """);
        source.insert("after LevelStorageSource/LevelStorageAccess/use Map", """
                // CraftBukkit start
                public final ResourceKey<LevelStem> dimensionType;
        """);
        source.replace("before LevelStorageSource/LevelStorageAccess/<init>(String, Path)", "after LevelStorageSource/LevelStorageAccess/<init>(String, Path)/levelId", """
                LevelStorageAccess(final String levelId, final Path levelDir, final ResourceKey<LevelStem> dimensionType) throws IOException {
                    this.dimensionType = dimensionType;
                    // CraftBukkit end
        """);
        source.replace("head LevelStorageSource/LevelStorageAccess/getDimensionPath(ResourceKey<Level>)", "tail LevelStorageSource/LevelStorageAccess/getDimensionPath(ResourceKey<Level>)", """
                    return LevelStorageSource.getStorageFolder(this.levelDirectory.path(), this.dimensionType); // CraftBukkit
        """);
    }
}
