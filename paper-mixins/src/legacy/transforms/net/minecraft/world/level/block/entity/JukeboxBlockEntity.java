package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JukeboxBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("JukeboxBlockEntity/setSongItemWithoutPlaying(ItemStack, long)/holder", """
                JukeboxSong.fromStack(this.level != null ? this.level.registryAccess() : org.bukkit.craftbukkit.CraftRegistry.getMinecraftRegistry(), itemstack).ifPresent((holder) -> { // Paper - fallback to other RegistyrAccess if no level
        """);
    }
}
