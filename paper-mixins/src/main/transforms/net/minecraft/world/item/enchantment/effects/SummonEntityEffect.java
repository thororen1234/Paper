package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SummonEntityEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SummonEntityEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call get", """
                        Entity spawned = entityType.get().value().create(serverLevel, null, blockPos, EntitySpawnReason.TRIGGERED, false, false); // CraftBukkit
        """);
        source.insert("after SummonEntityEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/if [4/5]", """
                            // CraftBukkit start
                            if (spawned instanceof LightningBolt) {
                                serverLevel.strikeLightning(spawned, (item.itemStack().is(net.minecraft.world.item.Items.TRIDENT)) ? org.bukkit.event.weather.LightningStrikeEvent.Cause.TRIDENT : org.bukkit.event.weather.LightningStrikeEvent.Cause.ENCHANTMENT);
                            } else {
                                serverLevel.addFreshEntityWithPassengers(spawned, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.ENCHANTMENT);
                            }
                            // CraftBukkit end
        """);
    }
}
