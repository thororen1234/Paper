package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderEyeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EnderEyeItem/useOn(UseOnContext)/viewDistance", "before EnderEyeItem/useOn(UseOnContext)/soundPos", """
                            //int viewDistance = world.getCraftServer().getViewDistance() * 16; // Paper - apply view distance patch
        """);
        source.insert("after EnderEyeItem/useOn(UseOnContext)/player", """
                                final int viewDistance = io.papermc.paper.chunk.PlayerChunkLoader.getSendViewDistance(player); // Paper - apply view distance patch
        """);
        source.replace("EnderEyeItem/useOn(UseOnContext)/continue", """
                                if (world.spigotConfig.endPortalSoundRadius > 0 && (distanceSquared > world.spigotConfig.endPortalSoundRadius * world.spigotConfig.endPortalSoundRadius || player.getLevel() != world)) continue; // Spigot // Paper - ensure recipient is in same world as portal
        """);
    }
}
