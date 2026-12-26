package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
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
        source.replace("head EntityVillager/getBehaviorController()/block", "tail EntityVillager/getBehaviorController()", """
                return (BehaviorController<EntityVillager>) super.getBehaviorController(); // CraftBukkit - decompile error
        """);
        source.insert("before EntityVillager/mobTick()", """
            // Spigot Start
            @Override
            public void inactiveTick() {
                // SPIGOT-3874, SPIGOT-3894, SPIGOT-3846, SPIGOT-5286 :(
                if (world.spigotConfig.tickInactiveVillagers && this.df()) {
                    this.mobTick();
                }
                super.inactiveTick();
            }
            // Spigot End

        """);
        source.replace("after EntityVillager/mobTick()/call enter", "before EntityVillager/mobTick()/call exit", """
                this.getBehaviorController().a((WorldServer) this.world, this); // CraftBukkit - decompile error
        """);
        source.replace("EntityVillager/mobTick()/new MobEffect", """
                        this.addEffect(new MobEffect(MobEffects.REGENERATION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.VILLAGER_TRADE); // CraftBukkit
        """);
        source.replace("EntityVillager/h(EntityHuman)/call d", """
                        // CraftBukkit start
                        int bonus = -MathHelper.d((float) i * merchantrecipe.getPriceMultiplier());
                        VillagerReplenishTradeEvent event = new VillagerReplenishTradeEvent((Villager) this.getBukkitEntity(), merchantrecipe.asBukkit(), bonus);
                        Bukkit.getPluginManager().callEvent(event);
                        if (!event.isCancelled()) {
                            merchantrecipe.increaseSpecialPrice(event.getBonus());
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityVillager/b(MerchantRecipe)/call addEntity", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY + 0.5D, this.locZ, i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTrader(), this)); // Paper
        """);
        source.insert("before EntityVillager/onLightningStrike(EntityLightning)/call setPositionRotation", """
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
        source.replace("head EntityVillager/b(long)", "tail EntityVillager/b(long)", """
                this.br.setMemory(MemoryModuleType.GOLEM_LAST_SEEN_TIME, i); // CraftBukkit - decompile error
        """);
        source.replace("EntityVillager/eG()/call addEntity", """
                                this.world.addEntity(entityirongolem, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE); // CraftBukkit
        """);
        source.replace("after EntityVillager/e(BlockPosition)/call e", "tail EntityVillager/e(BlockPosition)", """
                this.br.setMemory(MemoryModuleType.LAST_SLEPT, MinecraftSerializableLong.a(this.world.getTime())); // CraftBukkit - decompile error
        """);
    }
}
