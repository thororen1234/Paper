package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillagerTrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityVillagerTrader", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
        import org.bukkit.entity.AbstractVillager;
        import org.bukkit.event.entity.VillagerAcquireTradeEvent;
        // CraftBukkit end

        """);
        source.insert("after EntityVillagerTrader/despawnDelay", """
            // Paper start - Add more WanderingTrader API
            public boolean canDrinkPotion = true;
            public boolean canDrinkMilk = true;
            // Paper end
        """);
        source.insert("tail EntityVillagerTrader/<init>(EntityTypes<? extends EntityVillagerTrader>, World)", """
                //this.setDespawnDelay(48000); // CraftBukkit - set default from MobSpawnerTrader // Paper - move back to MobSpawnerTrader - Vanilla behavior is that only traders spawned by it have this value set.
        """);
        source.replace("EntityVillagerTrader/initPathfinder()/call isNight", """
                    return canDrinkPotion && this.world.isNight() && !entityvillagertrader.isInvisible(); // Paper - Add more WanderingTrader API
        """);
        source.replace("EntityVillagerTrader/initPathfinder()/call isDay", """
                    return canDrinkMilk && this.world.isDay() && entityvillagertrader.isInvisible(); // Paper - Add more WanderingTrader API
        """);
        source.replace("EntityVillagerTrader/eW()/call add", """
                        // CraftBukkit start
                        VillagerAcquireTradeEvent event = new VillagerAcquireTradeEvent((AbstractVillager) getBukkitEntity(), merchantrecipe.asBukkit());
                        // Suppress during worldgen
                        if (this.valid) {
                            Bukkit.getPluginManager().callEvent(event);
                        }
                        if (!event.isCancelled()) {
                            merchantrecipelist.add(CraftMerchantRecipe.fromBukkit(event.getRecipe()).toMinecraft());
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityVillagerTrader/b(MerchantRecipe)/call locX", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY() + 0.5D, this.locZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTrader(), this)); // Paper
        """);
    }
}
