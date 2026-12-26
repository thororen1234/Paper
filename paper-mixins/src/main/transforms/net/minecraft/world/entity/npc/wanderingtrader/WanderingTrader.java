package io.papermc.paper.transforms.net.minecraft.world.entity.npc.wanderingtrader;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WanderingTrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WanderingTrader/despawnDelay", """
            // Paper start - Add more WanderingTrader API
            public boolean canDrinkPotion = true;
            public boolean canDrinkMilk = true;
            // Paper end - Add more WanderingTrader API
        """);
        source.replace("WanderingTrader/registerGoals()/call isDarkOutside", """
                            e -> this.canDrinkPotion && this.level().isDarkOutside() && !e.isInvisible() // Paper - Add more WanderingTrader API
        """);
        source.replace("WanderingTrader/registerGoals()/call isBrightOutside", """
                            this, new ItemStack(Items.MILK_BUCKET), SoundEvents.WANDERING_TRADER_REAPPEARED, e -> this.canDrinkMilk && this.level().isBrightOutside() && e.isInvisible() // Paper - Add more WanderingTrader API
        """);
        source.replace("WanderingTrader/rewardTradeXp(MerchantOffer)/call getX", """
                    this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), popXp, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this)); // Paper
        """);
        source.replace("WanderingTrader/maybeDespawn()/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
