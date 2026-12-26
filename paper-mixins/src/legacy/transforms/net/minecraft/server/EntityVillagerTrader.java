package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillagerTrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
        import org.bukkit.entity.AbstractVillager;
        import org.bukkit.event.entity.VillagerAcquireTradeEvent;
        // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "EntityVillagerTrader/eC()/call add",
            //?} else {
            /*"EntityVillagerTrader/eh()/call add",
            *///?}
            """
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
        //? if >= 1.15.2 {
        source.replace("EntityVillagerTrader/b(MerchantRecipe)/call locX", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY() + 0.5D, this.locZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTrader(), this)); // Paper
        """);
        //?} else {
        /*source.replace("EntityVillagerTrader/b(MerchantRecipe)/call addEntity", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY + 0.5D, this.locZ, i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTrader(), this)); // Paper
        """);
        *///?}
    }
}
