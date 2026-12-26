package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSummon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandSummon/a(CommandListenerWrapper, MinecraftKey, Vec3D, NBTTagCompound, boolean)/call strikeLightning", """
                    commandlistenerwrapper.getWorld().strikeLightning(entitylightning, org.bukkit.event.weather.LightningStrikeEvent.Cause.COMMAND); // CraftBukkit
        """);
    }
}
