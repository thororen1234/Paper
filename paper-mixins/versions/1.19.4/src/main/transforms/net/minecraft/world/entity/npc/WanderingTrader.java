package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WanderingTrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WanderingTrader/despawnDelay", """
            // Paper start - Add more WanderingTrader API
            public boolean canDrinkPotion = true;
            public boolean canDrinkMilk = true;
            // Paper end
        """);
        source.replace("WanderingTrader/registerGoals()/call isNight", """
                    return this.canDrinkPotion && this.level.isNight() && !entityvillagertrader.isInvisible(); // Paper - Add more WanderingTrader API
        """);
        source.replace("WanderingTrader/registerGoals()/call isDay", """
                    return canDrinkMilk && this.level.isDay() && entityvillagertrader.isInvisible(); // Paper - Add more WanderingTrader API
        """);
        source.replace("WanderingTrader/rewardTradeXp(MerchantOffer)/call getX", """
                    this.level.addFreshEntity(new ExperienceOrb(this.level, this.getX(), this.getY() + 0.5D, this.getZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this)); // Paper
        """);
    }
}
