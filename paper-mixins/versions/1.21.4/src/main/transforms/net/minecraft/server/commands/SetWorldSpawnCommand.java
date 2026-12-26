package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SetWorldSpawnCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SetWorldSpawnCommand/setSpawn(CommandSourceStack, BlockPos, float)/if", "after SetWorldSpawnCommand/setSpawn(CommandSourceStack, BlockPos, float)/use Level", """
                if (false && level.dimension() != Level.OVERWORLD) { // CraftBukkit - SPIGOT-7649: allow in all worlds
        """);
    }
}
