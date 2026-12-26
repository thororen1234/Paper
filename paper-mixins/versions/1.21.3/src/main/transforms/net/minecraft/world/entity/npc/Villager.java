package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Villager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Villager/inactiveTick()/if", "after Villager/inactiveTick()/type_cast", """
                // Paper start
                if (this.getUnhappyCounter() > 0) {
                    this.setUnhappyCounter(this.getUnhappyCounter() - 1);
                }
                if (this.isEffectiveAi()) {
                    if (this.level().spigotConfig.tickInactiveVillagers) {
                        this.customServerAiStep(this.level().getMinecraftWorld());
                    } else {
                        this.customServerAiStep(this.level().getMinecraftWorld(), true);
                    }
        """);
        source.insert("before Villager/inactiveTick()/use super", """
                maybeDecayGossip();
                // Paper end
        """);
        source.insert("before Villager/customServerAiStep(ServerLevel)/call get", """
                // Paper start - EAR 2
                this.customServerAiStep(world, false);
            }
            protected void customServerAiStep(ServerLevel world, final boolean inactive) {
                // Paper end - EAR 2
        """);
        source.replace("Villager/customServerAiStep(ServerLevel)/call tick", """
                if (!inactive) this.getBrain().tick(world, this);
        """);
        source.replace("Villager/customServerAiStep(ServerLevel)/call isNoAi", """
                if (!inactive && !this.isNoAi() && this.random.nextInt(100) == 0) { // Paper - EAR 2
        """);
        source.insert("after Villager/customServerAiStep(ServerLevel)/if [8/8]", """
                if (inactive) return; // Paper - EAR 2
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
        source.insert("before Villager/thunderHit(ServerLevel, LightningBolt)/access CONVERSION", """
                       // Paper start - Add EntityZapEvent
                       if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, lightning, entitywitch1).isCancelled()) {
                           return false;
                       }
                       if (org.spigotmc.SpigotConfig.logVillagerDeaths) Villager.LOGGER.info("Villager {} was struck by lightning {}.", this, lightning); // Move down
                       // Paper end - Add EntityZapEvent
        """);
        source.insert("before Villager/thunderHit(ServerLevel, LightningBolt)/use org", """
                        return true; // Paper start - Add EntityZapEvent
        """);
        source.insert("before Villager/updateTrades()/villagerdata", """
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
        source.replace("Villager/spawnGolemIfNeeded(ServerLevel, long, int)/use org", """
                        if (SpawnUtil.trySpawnMob(EntityType.IRON_GOLEM, EntitySpawnReason.MOB_SUMMONED, world, this.blockPosition(), 10, 8, 6, SpawnUtil.Strategy.LEGACY_IRON_GOLEM, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE, () -> {GolemSensor.golemDetected(this);}).isPresent()) { // CraftBukkit // Paper - Set Golem Last Seen to stop it from spawning another one
        """);
    }
}
