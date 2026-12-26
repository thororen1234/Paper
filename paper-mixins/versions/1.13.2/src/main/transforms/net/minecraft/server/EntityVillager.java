package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.entity.CraftVillager;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
        import org.bukkit.entity.Villager;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.entity.VillagerAcquireTradeEvent;
        import org.bukkit.event.entity.VillagerReplenishTradeEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityVillager/<init>(World, int)/call super", "after EntityVillager/<init>(World, int)/assignment", """
                this.inventory = new InventorySubcontainer(new ChatComponentText("Items"), 8, (CraftVillager) this.getBukkitEntity()); // CraftBukkit add argument
        """);
        source.insert("before EntityVillager/mobTick()", """
            // Spigot Start
            @Override
            public void inactiveTick() {
                // SPIGOT-3874
                if (world.spigotConfig.tickInactiveVillagers) {
                    // SPIGOT-3894
                    Chunk startingChunk = this.world.getChunkIfLoaded(MathHelper.floor(this.locX) >> 4, MathHelper.floor(this.locZ) >> 4);
                    if (!(startingChunk != null && startingChunk.areNeighborsLoaded(1))) {
                        return;
                    }
                    this.mobTick(); // SPIGOT-3846
                }
                super.inactiveTick();
            }
            // Spigot End

        """);
        source.replace("after EntityVillager/mobTick()/call h", "after EntityVillager/mobTick()/plus [2/2]", """
                                    // CraftBukkit start
                                    int bonus = this.random.nextInt(6) + this.random.nextInt(6) + 2;
                                    VillagerReplenishTradeEvent event = new VillagerReplenishTradeEvent((Villager) this.getBukkitEntity(), merchantrecipe.asBukkit(), bonus);
                                    Bukkit.getPluginManager().callEvent(event);
                                    if (!event.isCancelled()) {
                                        merchantrecipe.a(event.getBonus());
                                    }
                                    // CraftBukkit end
        """);
        source.replace("EntityVillager/mobTick()/new MobEffect", """
                        this.addEffect(new MobEffect(MobEffects.REGENERATION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.VILLAGER_TRADE); // CraftBukkit
        """);
        source.replace("after EntityVillager/a(MerchantRecipe)/call j", "after EntityVillager/a(MerchantRecipe)/call addEntity", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY + 0.5D, this.locZ, i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, tradingPlayer, this)); // Paper
        """);
        source.replace("EntityVillager/populateTrades()/call a", """
                            // CraftBukkit start
                            // this is a hack. this must be done because otherwise, if
                            // mojang adds a new type of villager merchant option, it will need to
                            // have event handling added manually. this is better than having to do that.
                            MerchantRecipeList list = new MerchantRecipeList();
                            entityvillager_imerchantrecipeoption.a(this, list, this.random);
                            for (MerchantRecipe recipe : list) {
                                VillagerAcquireTradeEvent event = new VillagerAcquireTradeEvent((Villager) getBukkitEntity(), recipe.asBukkit());
                                Bukkit.getPluginManager().callEvent(event);
                                if (!event.isCancelled()) {
                                    this.trades.add(CraftMerchantRecipe.fromBukkit(event.getRecipe()).toMinecraft());
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntityVillager/createChild(EntityAgeable)", "after EntityVillager/createChild(EntityAgeable)/entityvillager", """
                EntityVillager entityvillager = EntityTypes.VILLAGER.create(world); // Paper
        """);
        source.replace("EntityVillager/onLightningStrike(EntityLightning)/entitywitch", """
                    EntityWitch entitywitch = EntityTypes.WITCH.create(world); // Paper

                    // Paper start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, entitylightning, entitywitch).isCancelled()) {
                        return;
                    }
                    // Paper end
        """);
        source.replace("before EntityVillager/onLightningStrike(EntityLightning)/call addEntity", "before EntityVillager/onLightningStrike(EntityLightning)/call die", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, entitywitch, EntityTransformEvent.TransformReason.LIGHTNING).isCancelled()) {
                        return;
                    }
                    if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entitywitch.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.LIGHTNING).callEvent()) return; // Paper
                    this.world.addEntity(entitywitch, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING);
                    // CraftBukkit end
        """);
        source.insert("after EntityVillager/h/a(IMerchant, MerchantRecipeList, Random)/world", """
                    if (!world.paperConfig.enableTreasureMaps) return; //Paper
        """);
    }
}
