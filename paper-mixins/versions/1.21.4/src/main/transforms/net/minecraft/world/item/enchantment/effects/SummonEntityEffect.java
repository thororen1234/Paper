package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SummonEntityEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SummonEntityEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/entity1", """
                        Entity entity1 = randomElement.get().value().create(level, null, blockPos, EntitySpawnReason.TRIGGERED, false, false); // CraftBukkit
        """);
        source.insert("after SummonEntityEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/if [4/5]", """
                            // CraftBukkit start
                            if (entity1 instanceof LightningBolt) {
                                level.strikeLightning(entity1, (item.itemStack().is(net.minecraft.world.item.Items.TRIDENT)) ? org.bukkit.event.weather.LightningStrikeEvent.Cause.TRIDENT : org.bukkit.event.weather.LightningStrikeEvent.Cause.ENCHANTMENT);
                            } else {
                                level.addFreshEntityWithPassengers(entity1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.ENCHANTMENT);
                            }
                            // CraftBukkit end
        """);
    }
}
