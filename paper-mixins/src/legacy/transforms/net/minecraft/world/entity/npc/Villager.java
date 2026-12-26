package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Villager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Villager/inactiveTick()/if", "after Villager/inactiveTick()/call customServerAiStep", """
                // Paper start
                if (this.getUnhappyCounter() > 0) {
                    this.setUnhappyCounter(this.getUnhappyCounter() - 1);
        """);
        source.insert("after Villager/inactiveTick()/if", """
                if (this.isEffectiveAi()) {
                    if (this.level().spigotConfig.tickInactiveVillagers) {
                        this.customServerAiStep();
                    } else {
                        this.customServerAiStep(true);
                    }
                }
                maybeDecayGossip();
                // Paper end

        """);
        source.insert("head Villager/customServerAiStep()", """
            @Deprecated // Paper
        """);
        source.insert("after Villager/customServerAiStep()/modifiers", """
                // Paper start
                this.customServerAiStep(false);
            }
            protected void customServerAiStep(final boolean inactive) {
                // Paper end
        """);
        source.replace("after Villager/customServerAiStep()/call push", "after Villager/customServerAiStep()/call tick", """
                if (!inactive) this.getBrain().tick((ServerLevel) this.level(), this); // Paper
        """);
        source.replace("before Villager/customServerAiStep()/call isNoAi", "before Villager/customServerAiStep()/raid", """
                if (!inactive && !this.isNoAi() && this.random.nextInt(100) == 0) { // Paper
        """);
        source.insert("after Villager/customServerAiStep()/if [8/8]", """
                if (inactive) return; // Paper
        """);
        source.insert("after Villager/updateSpecialPrices(Player)/merchantrecipe", """
                        if (merchantrecipe.ignoreDiscounts) continue; // Paper - Add ignore discounts API
        """);
        source.insert("before Villager/updateSpecialPrices(Player)/d0", """
                        if (merchantrecipe1.ignoreDiscounts) continue; // Paper - Add ignore discounts API
        """);
        source.replace("Villager/rewardTradeXp(MerchantOffer)/call getX", """
                    this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5D, this.getZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this)); // Paper
        """);
        source.replace("Villager/thunderHit(ServerLevel, LightningBolt)/call info", """
                    // Paper - Add EntityZapEvent; move log down, event can cancel
        """);
        source.insert("before Villager/thunderHit(ServerLevel, LightningBolt)/call getX", """
                        // Paper start - Add EntityZapEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, lightning, entitywitch).isCancelled()) {
                            return;
                        }
                        if (org.spigotmc.SpigotConfig.logVillagerDeaths) Villager.LOGGER.info("Villager {} was struck by lightning {}.", this, lightning); // Move down
                        // Paper end - Add EntityZapEvent

        """);
        source.insert("after Villager/updateTrades()/modifiers", """
                // Paper start - More vanilla friendly methods to update trades
                updateTrades(TRADES_PER_LEVEL);
            }

            public boolean updateTrades(int amount) {
                // Paper end - More vanilla friendly methods to update trades
        """);
        source.replace("Villager/updateTrades()/int_literal", """
                        this.addOffersFromItemListings(merchantrecipelist, avillagertrades_imerchantrecipeoption, amount); // Paper - More vanilla friendly methods to update trades
                        return true; // Paper - More vanilla friendly methods to update trades
        """);
        source.insert("tail Villager/updateTrades()", """
                return false; // Paper - More vanilla friendly methods to update trades
        """);
        source.replace("after Villager/spawnGolemIfNeeded(ServerLevel, long, int)/call size", "after Villager/spawnGolemIfNeeded(ServerLevel, long, int)/int_literal", """
                        if (SpawnUtil.trySpawnMob(EntityType.IRON_GOLEM, MobSpawnType.MOB_SUMMONED, world, this.blockPosition(), 10, 8, 6, SpawnUtil.Strategy.LEGACY_IRON_GOLEM, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE, () -> {GolemSensor.golemDetected(this);}).isPresent()) { // CraftBukkit // Paper - Set Golem Last Seen to stop it from spawning another one
        """);
    }
}
