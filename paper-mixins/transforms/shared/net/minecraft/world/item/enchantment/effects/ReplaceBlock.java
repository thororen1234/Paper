package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReplaceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ReplaceBlock/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call value", """
                    && org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(serverLevel, pos, this.blockState.value().getState(serverLevel, entity.getRandom(), pos), net.minecraft.world.level.block.Block.UPDATE_ALL, entity, true)) { // CraftBukkit - Call EntityBlockFormEvent
        """);
    }
}
