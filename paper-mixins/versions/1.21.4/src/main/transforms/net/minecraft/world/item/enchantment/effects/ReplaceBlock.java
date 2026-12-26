package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReplaceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ReplaceBlock/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call getState", """
                    && org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, blockPos, this.blockState.getState(entity.getRandom(), blockPos), entity)) { // CraftBukkit - Call EntityBlockFormEvent
        """);
    }
}
