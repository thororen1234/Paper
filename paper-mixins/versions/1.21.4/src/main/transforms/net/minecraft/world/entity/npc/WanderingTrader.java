package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WanderingTrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WanderingTrader", "after WanderingTrader/use Consumable", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
        import org.bukkit.entity.AbstractVillager;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.VillagerAcquireTradeEvent;
        // CraftBukkit end

        public class WanderingTrader extends net.minecraft.world.entity.npc.AbstractVillager implements Consumable.OverrideConsumeSound {
        """);
        source.insert("after WanderingTrader/despawnDelay", """
            // Paper start - Add more WanderingTrader API
            public boolean canDrinkPotion = true;
            public boolean canDrinkMilk = true;
            // Paper end - Add more WanderingTrader API
        """);
        source.replace("WanderingTrader/registerGoals()/call isNight", """
                            wanderingTrader -> this.canDrinkPotion && this.level().isNight() && !wanderingTrader.isInvisible() // Paper - Add more WanderingTrader API
        """);
        source.replace("WanderingTrader/registerGoals()/call isDay", """
                            wanderingTrader -> this.canDrinkMilk && this.level().isDay() && wanderingTrader.isInvisible() // Paper - Add more WanderingTrader API
        """);
        source.replace("WanderingTrader/updateTrades()/call add", """
                            // CraftBukkit start
                            VillagerAcquireTradeEvent event = new VillagerAcquireTradeEvent((AbstractVillager) this.getBukkitEntity(), offer.asBukkit());
                            // Suppress during worldgen
                            if (this.valid) {
                                Bukkit.getPluginManager().callEvent(event);
                            }
                            if (!event.isCancelled()) {
                                offers.add(CraftMerchantRecipe.fromBukkit(event.getRecipe()).toMinecraft());
                            }
                            // CraftBukkit end
        """);
        source.replace("WanderingTrader/rewardTradeXp(MerchantOffer)/use i", """
                    this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this)); // Paper
        """);
        source.replace("WanderingTrader/maybeDespawn()/call discard", """
                    this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
