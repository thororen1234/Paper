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
                    if (level.spigotConfig.tickInactiveVillagers) {
                        this.customServerAiStep();
                    } else {
                        this.mobTick(true);
                    }
                }
                maybeDecayGossip();
                // Paper end

        """);
        source.replace("head Villager/customServerAiStep()", "after Villager/customServerAiStep()/modifiers", """
            protected void customServerAiStep() { mobTick(false); }
            protected void mobTick(boolean inactive) {
        """);
        source.replace("after Villager/customServerAiStep()/call push", "after Villager/customServerAiStep()/call tick",
        //? if >= 1.18.2 {
            """
                if (!inactive) this.getBrain().tick((ServerLevel) this.level, this); // Paper
        """);
        //?} else {
        /*    """
                if (!inactive) this.getBrain().tick((ServerLevel) this.level, this); // CraftBukkit - decompile error // Paper
        """);
        *///?}
        source.replace("before Villager/customServerAiStep()/call isNoAi", "before Villager/customServerAiStep()/raid", """
                if (!inactive && !this.isNoAi() && this.random.nextInt(100) == 0) { // Paper
        """);
        source.insert("after Villager/customServerAiStep()/if [8/8]", """
                if (inactive) return; // Paper
        """);
        source.insert("after Villager/updateSpecialPrices(Player)/merchantrecipe", """
                        if (merchantrecipe.ignoreDiscounts) continue; // Paper
        """);
        source.insert("before Villager/updateSpecialPrices(Player)/d0", """
                        if (merchantrecipe1.ignoreDiscounts) continue; // Paper
        """);
        source.replace("Villager/rewardTradeXp(MerchantOffer)/call getX", """
                    this.level.addFreshEntity(new ExperienceOrb(this.level, this.getX(), this.getY() + 0.5D, this.getZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this)); // Paper
        """);
        source.replace("Villager/thunderHit(ServerLevel, LightningBolt)/call info", """
                    // Paper - move log down, event can cancel
        """);
        source.insert("after Villager/thunderHit(ServerLevel, LightningBolt)/entitywitch", """

                    // Paper start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, lightning, entitywitch).isCancelled()) {
                        return;
                    }
                    // Paper end

                    if (org.spigotmc.SpigotConfig.logVillagerDeaths) Villager.LOGGER.info("Villager {} was struck by lightning {}.", this, lightning); // Paper - move log down, event can cancel
        """);
        source.insert("before Villager/trySpawnGolem(ServerLevel)/call create", """
                        // Paper start - Call PreCreatureSpawnEvent
                        com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                        event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                            net.minecraft.server.MCUtil.toLocation(level, blockposition1),
                            org.bukkit.entity.EntityType.IRON_GOLEM,
                            org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE
                        );
                        if (!event.callEvent()) {
                            if (event.shouldAbortSpawn()) {
                                GolemSensor.golemDetected(this); // Set Golem Last Seen to stop it from spawning another one
                                return null;
                            }
                            break;
                        }
                        // Paper end
        """);
        source.insert("before Villager/onReputationEventFrom(ReputationEventType, Entity)/access MAJOR_POSITIVE", """
                    // Paper start - fix MC-181190
                    if (level.paperConfig.fixCuringZombieVillagerDiscountExploit) {
                        final GossipContainer.EntityGossips playerReputation = this.getGossips().getReputations().get(entity.getUUID());
                        if (playerReputation != null) {
                            playerReputation.remove(GossipType.MAJOR_POSITIVE);
                            playerReputation.remove(GossipType.MINOR_POSITIVE);
                        }
                    }
                    // Paper end
        """);
    }
}
