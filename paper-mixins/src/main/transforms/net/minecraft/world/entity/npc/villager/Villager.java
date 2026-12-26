package io.papermc.paper.transforms.net.minecraft.world.entity.npc.villager;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Villager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before Villager/customServerAiStep(ServerLevel)", """
                // Paper start - EAR 2
                @Override
                public void inactiveTick() {
                    // SPIGOT-3874, SPIGOT-3894, SPIGOT-3846, SPIGOT-5286 :(
                    if (this.getUnhappyCounter() > 0) {
                        this.setUnhappyCounter(this.getUnhappyCounter() - 1);
                    }
                    if (this.aware && this.isEffectiveAi()) { // Paper - Do not tick AI for inactive unaware mobs
                        if (this.level().spigotConfig.tickInactiveVillagers) {
                            this.customServerAiStep(this.level().getMinecraftWorld());
                        } else {
                            this.customServerAiStep(this.level().getMinecraftWorld(), true);
                        }
                    }
                    this.maybeDecayGossip();
                    super.inactiveTick();
                }
                // Paper end - EAR 2

            """);
        } else {
            source.insert("before Villager/customServerAiStep(ServerLevel)", """
                // Paper start - EAR 2
                @Override
                public void inactiveTick() {
                    // SPIGOT-3874, SPIGOT-3894, SPIGOT-3846, SPIGOT-5286 :(
                    if (this.getUnhappyCounter() > 0) {
                        this.setUnhappyCounter(this.getUnhappyCounter() - 1);
                    }
                    if (this.aware && this.isEffectiveAi()) { // Paper - Do not tick AI for inactive unaware mobs
                        if (this.level().paperConfig().entities.activationRange.tickInactiveVillagers) {
                            this.customServerAiStep(this.level().getMinecraftWorld());
                        } else {
                            this.customServerAiStep(this.level().getMinecraftWorld(), true);
                        }
                    }
                    this.maybeDecayGossip();
                    super.inactiveTick();
                }
                // Paper end - EAR 2

            """);
        }
        source.insert("before Villager/customServerAiStep(ServerLevel)/call get", """
                // Paper start - EAR 2
                this.customServerAiStep(level, false);
            }
            protected void customServerAiStep(ServerLevel level, final boolean inactive) {
                // Paper end - EAR 2
        """);
        source.replace("Villager/customServerAiStep(ServerLevel)/call tick", "        if (!inactive) this.getBrain().tick(level, this); // Paper - EAR 2\n");
        source.replace("Villager/customServerAiStep(ServerLevel)/call isNoAi", """
                if (!inactive && !this.isNoAi() && this.random.nextInt(100) == 0) { // Paper - EAR 2
        """);
        source.insert("before Villager/customServerAiStep(ServerLevel)/call customServerAiStep", "        if (inactive) return; // Paper - EAR 2\n");
        source.replace("Villager/restock()/call resetUses", """
                    // CraftBukkit start
                    org.bukkit.event.entity.VillagerReplenishTradeEvent event = new org.bukkit.event.entity.VillagerReplenishTradeEvent((org.bukkit.entity.Villager) this.getBukkitEntity(), offer.asBukkit());
                    if (event.callEvent()) {
                        offer.resetUses();
                    }
                    // CraftBukkit end
        """);
        source.replace("Villager/catchUpDemand()/call resetUses", """
                        // CraftBukkit start
                        org.bukkit.event.entity.VillagerReplenishTradeEvent event = new org.bukkit.event.entity.VillagerReplenishTradeEvent((org.bukkit.entity.Villager) this.getBukkitEntity(), offer.asBukkit());
                        if (event.callEvent()) {
                            offer.resetUses();
                        }
                        // CraftBukkit end
        """);
        source.insert("after Villager/updateSpecialPrices(Player)/offer", "            if (offer.ignoreDiscounts) continue; // Paper - Add ignore discounts API\n");
        source.replace("Villager/rewardTradeXp(MerchantOffer)/call addEffect", """
                        this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.VILLAGER_TRADE); // CraftBukkit
        """);
        source.replace("Villager/rewardTradeXp(MerchantOffer)/call getX", """
                    this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), popXp, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this)); // Paper
        """);
        if (source.version().equals("26.3")) {
            source.replace("Villager/die(DamageSource)/call info", """
                    if (org.spigotmc.SpigotConfig.logVillagerDeaths) LOGGER.info("Villager {} died, message: '{}'", this, source.getLocalizedDeathMessage(this).getString()); // Spigot
            """);
        } else {
            source.replace("Villager/die(DamageSource)/call info", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().logging.villagerDeaths) LOGGER.info("Villager {} died, message: '{}'", this, source.getLocalizedDeathMessage(this).getString()); // Spigot
            """);
        }
        source.replace("Villager/increaseMerchantCareer(ServerLevel)/level", "    public void increaseMerchantCareer(final ServerLevel level) { // Paper - public\n");
        source.replace("Villager/thunderHit(ServerLevel, LightningBolt)/call info", "            // Paper - Add EntityZapEvent; move log down, event can cancel\n");
        if (source.version().equals("26.3")) {
            source.insert("before Villager/thunderHit(ServerLevel, LightningBolt)/call finalizeSpawn", """
                            // Paper start - Add EntityZapEvent
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, lightningBolt, w).isCancelled()) {
                                return false;
                            }
                            if (org.spigotmc.SpigotConfig.logVillagerDeaths) LOGGER.info("Villager {} was struck by lightning {}.", this, lightningBolt); // Move down
                            // Paper end - Add EntityZapEvent
            """);
        } else {
            source.insert("before Villager/thunderHit(ServerLevel, LightningBolt)/call finalizeSpawn", """
                            // Paper start - Add EntityZapEvent
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, lightningBolt, w).isCancelled()) {
                                return false;
                            }
                            if (io.papermc.paper.configuration.GlobalConfiguration.get().logging.villagerDeaths) LOGGER.info("Villager {} was struck by lightning {}.", this, lightningBolt); // Move down
                            // Paper end - Add EntityZapEvent
            """);
        }
        source.replace("after Villager/thunderHit(ServerLevel, LightningBolt)/call releaseAllPois", "after Villager/thunderHit(ServerLevel, LightningBolt)/call convertTo", """
                        return true; // Paper - Add EntityZapEvent
                    }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.LIGHTNING, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING); // CraftBukkit
        """);
        source.insert("before Villager/updateTrades(ServerLevel)/call getVillagerData", """
                // Paper start - More vanilla friendly methods to update trades
                this.updateTrades(level, -1);
            }

            public boolean updateTrades(final ServerLevel level, int amount) {
                // Paper end - More vanilla friendly methods to update trades
        """);
        source.replace("Villager/updateTrades(ServerLevel)/call getOffers", """
                    this.addOffersFromTradeSet(level, this.getOffers(), trades, amount); // Paper - More vanilla friendly methods to update trades
        """);
        source.insert("after Villager/updateTrades(ServerLevel)/if [3/3]", "            return true; // Paper - More vanilla friendly methods to update trades\n");
        source.insert("tail Villager/updateTrades(ServerLevel)", "        return false; // Paper - More vanilla friendly methods to update trades\n");
        source.replace("Villager/spawnGolemIfNeeded(ServerLevel, long, int)/access trySpawnMob", """
                        if (SpawnUtil.trySpawnMob( // Paper - Set Golem Last Seen to stop it from spawning another one - switch to isPresent
        """);
        source.replace("Villager/spawnGolemIfNeeded(ServerLevel, long, int)/boolean_literal", """
                                false,
                                org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE, // CraftBukkit,
                                () -> {GolemSensor.golemDetected(this);} // Paper - Set Golem Last Seen to stop it from spawning another one
        """);
        source.replace("after Villager/spawnGolemIfNeeded(ServerLevel, long, int)/call trySpawnMob", "after Villager/spawnGolemIfNeeded(ServerLevel, long, int)/call isEmpty", """
                            .isPresent()) { // Paper - Set Golem Last Seen to stop it from spawning another one - switch to isPresent
        """);
    }
}
