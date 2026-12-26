package io.papermc.paper.transforms.net.minecraft.util.filefix;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FileFixerUpper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FileFixerUpper/fix(LevelStorageSource.LevelStorageAccess, Dynamic<?>, UpgradeProgress, int)/call info", """
                    if (!io.papermc.paper.world.migration.WorldFolderMigration.didInitialLoad && worldVersionToFileFixerVersion(loadedVersion) == 0) io.papermc.paper.world.migration.WorldFolderMigration.warnAndDelayStartupMigration(); // Paper - warn and delay migration if performing the intial migration from 1.21.11 to >= 26.1
        """);
        source.replace("FileFixerUpper/swapInFixedWorld(LevelStorageSource.LevelStorageAccess, List<FileMove>, Path, Path, UpgradeProgress)/call warn [1/7]", """
                                LOGGER.warn("Failed to delete {}", movesFile, e2); // Paper - print correct stacktrace (MC-308790)
        """);
        source.replace("before FileFixerUpper/swapInFixedWorld(LevelStorageSource.LevelStorageAccess, List<FileMove>, Path, Path, UpgradeProgress)/call warn [5/7]", "after FileFixerUpper/swapInFixedWorld(LevelStorageSource.LevelStorageAccess, List<FileMove>, Path, Path, UpgradeProgress)/call toString [2/4]", """
                                LOGGER.warn("Failed to delete outdated world folder: ", e2); // Paper - print correct stacktrace (MC-308790)
                                throw new FailedCleanupFileFixException(e2, tempWorldTopLevel.getFileName().toString(), fileSystemCapabilities); // Paper - print correct stacktrace (MC-308790)
        """);
    }
}
