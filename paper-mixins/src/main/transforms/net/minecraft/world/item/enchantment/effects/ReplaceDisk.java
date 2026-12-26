package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReplaceDisk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 26.4.1 {
        source.replace("ReplaceDisk/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call value", """
                            && org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(serverLevel, pos, this.blockState.value().getState(serverLevel, random, pos), net.minecraft.world.level.block.Block.UPDATE_ALL, entity, true)) { // CraftBukkit - Call EntityBlockFormEvent for Frost Walker
        """);
        //?} else {
        /*source.replace("ReplaceDisk/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call value", """
                        && org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(serverLevel, pos, this.blockState.value().getState(serverLevel, random, pos), net.minecraft.world.level.block.Block.UPDATE_ALL, entity, true)) { // CraftBukkit - Call EntityBlockFormEvent for Frost Walker
        """);
        *///?}
    }
}
