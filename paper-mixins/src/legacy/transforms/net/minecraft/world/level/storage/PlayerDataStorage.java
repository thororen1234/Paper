package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerDataStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PlayerDataStorage/save(Player)/exception", "after PlayerDataStorage/save(Player)/call warn", """
                    PlayerDataStorage.LOGGER.warn("Failed to save player data for {}", player.getScoreboardName(), exception); // Paper - Print exception
        """);
        source.replace("after PlayerDataStorage/load(String, String, String)/usingWrongFile", "after PlayerDataStorage/load(String, String, String)/logical_complement", """
                if ( org.bukkit.Bukkit.getOnlineMode() && !file1.exists() ) // Paper - Check online mode first
        """);
        source.replace("PlayerDataStorage/load(String, String)/assignment", """
                    nbttagcompound = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.PLAYER, nbttagcompound, i, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper - rewrite data conversion system
        """);
    }
}
