package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Villager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Villager", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.entity.VillagerReplenishTradeEvent;
        // CraftBukkit end

        """);
        source.insert("before Villager/customServerAiStep(ServerLevel)", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                // SPIGOT-3874, SPIGOT-3894, SPIGOT-3846, SPIGOT-5286 :(
                if (this.getUnhappyCounter() > 0) {
                    this.setUnhappyCounter(this.getUnhappyCounter() - 1);
                }
                if (this.isEffectiveAi()) {
                    if (this.level().spigotConfig.tickInactiveVillagers) {
                        this.customServerAiStep(this.level().getMinecraftWorld());
                    } else {
                        this.customServerAiStep(this.level().getMinecraftWorld(), true);
                    }
                }
                maybeDecayGossip();
                super.inactiveTick();
            }
            // Paper end - EAR 2

        """);
        source.insert("before Villager/customServerAiStep(ServerLevel)/call get", """
                // Paper start - EAR 2
                this.customServerAiStep(level, false);
            }
            protected void customServerAiStep(ServerLevel level, final boolean inactive) {
                // Paper end - EAR 2
        """);
        source.replace("Villager/customServerAiStep(ServerLevel)/call tick", """
                if (!inactive) this.getBrain().tick(level, this); // Paper - EAR 2
        """);
        source.replace("Villager/customServerAiStep(ServerLevel)/call addEffect", """
                        this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.VILLAGER_TRADE); // CraftBukkit
        """);
        source.replace("Villager/customServerAiStep(ServerLevel)/call isNoAi", """
                if (!inactive && !this.isNoAi() && this.random.nextInt(100) == 0) { // Paper - EAR 2
        """);
        source.insert("after Villager/customServerAiStep(ServerLevel)/if [8/8]", """
                if (inactive) return; // Paper - EAR 2
        """);
        source.replace("Villager/restock()/call resetUses", """
                    // CraftBukkit start
                    VillagerReplenishTradeEvent event = new VillagerReplenishTradeEvent((org.bukkit.entity.Villager) this.getBukkitEntity(), merchantOffer.asBukkit());
                    Bukkit.getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        merchantOffer.resetUses();
                    }
                    // CraftBukkit end
        """);
        source.replace("Villager/catchUpDemand()/call resetUses", """
                        // CraftBukkit start
                        VillagerReplenishTradeEvent event = new VillagerReplenishTradeEvent((org.bukkit.entity.Villager) this.getBukkitEntity(), merchantOffer.asBukkit());
                        Bukkit.getPluginManager().callEvent(event);
                        if (!event.isCancelled()) {
                            merchantOffer.resetUses();
                        }
                        // CraftBukkit end
        """);
        source.insert("before Villager/updateSpecialPrices(Player)/use Mth", """
                        if (merchantOffer.ignoreDiscounts) continue; // Paper - Add ignore discounts API
        """);
        source.insert("before Villager/updateSpecialPrices(Player)/d", """
                        if (merchantOffer1.ignoreDiscounts) continue; // Paper - Add ignore discounts API
        """);
        source.replace("Villager/rewardTradeXp(MerchantOffer)/call getX", """
                    this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this)); // Paper
        """);
        source.replace("Villager/die(DamageSource)/call info", """
                if (org.spigotmc.SpigotConfig.logVillagerDeaths) LOGGER.info("Villager {} died, message: '{}'", this, cause.getLocalizedDeathMessage(this).getString()); // Spigot
        """);
        source.replace("Villager/thunderHit(ServerLevel, LightningBolt)/call info", """
                    // Paper - Add EntityZapEvent; move log down, event can cancel
        """);
        source.insert("before Villager/thunderHit(ServerLevel, LightningBolt)/access CONVERSION", """
                        // Paper start - Add EntityZapEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, lightning, mob).isCancelled()) {
                            return false;
                        }
                        if (org.spigotmc.SpigotConfig.logVillagerDeaths) Villager.LOGGER.info("Villager {} was struck by lightning {}.", this, lightning); // Move down
                        // Paper end - Add EntityZapEvent
        """);
        source.replace("after Villager/thunderHit(ServerLevel, LightningBolt)/call releaseAllPois", "after Villager/thunderHit(ServerLevel, LightningBolt)/witch", """
                        return true; // Paper start - Add EntityZapEvent
                    }, EntityTransformEvent.TransformReason.LIGHTNING, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING); // CraftBukkit
        """);
        source.insert("before Villager/updateTrades()/villagerData", """
                // Paper start - More vanilla friendly methods to update trades
                updateTrades(TRADES_PER_LEVEL);
            }

            public boolean updateTrades(int amount) {
                // Paper end - More vanilla friendly methods to update trades
        """);
        source.replace("Villager/updateTrades()/use offers", """
                        this.addOffersFromItemListings(offers, itemListings, amount); // Paper - More vanilla friendly methods to update trades
                        return true; // Paper - More vanilla friendly methods to update trades
        """);
        source.insert("tail Villager/updateTrades()", """
                return false; // Paper - More vanilla friendly methods to update trades
        """);
        source.replace("before Villager/spawnGolemIfNeeded(ServerLevel, long, int)/call isEmpty", "after Villager/spawnGolemIfNeeded(ServerLevel, long, int)/access trySpawnMob", """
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
