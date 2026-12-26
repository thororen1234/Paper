package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSummon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandSummon/a(CommandListenerWrapper, MinecraftKey, Vec3D, NBTTagCompound, boolean)/call addAllEntitiesSafely", """
                        if (!worldserver.addAllEntitiesSafely(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.COMMAND)) { // CraftBukkit - pass a spawn reason of "COMMAND"
        """);
    }
}
