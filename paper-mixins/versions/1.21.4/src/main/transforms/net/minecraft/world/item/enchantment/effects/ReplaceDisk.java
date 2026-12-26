package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReplaceDisk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ReplaceDisk/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/use random", """
                        && org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, blockPos1, this.blockState.getState(random, blockPos1), entity)) { // CraftBukkit - Call EntityBlockFormEvent for Frost Walker
        """);
    }
}
