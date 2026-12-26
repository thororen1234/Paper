package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access MovingObjectPositionEntity", """

        // CraftBukkit start
        import java.util.HashMap;
        import java.util.Map;
        import net.minecraft.server.level.EntityPlayer;
        import net.minecraft.world.level.block.Blocks;
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.LivingEntity;
        // CraftBukkit end
        """);
        source.replace("after EntityPotion/a(MovingObjectPosition)/call splash", "before EntityPotion/a(MovingObjectPosition)/call isLingering", """
                    } else if (true || !list.isEmpty()) { // CraftBukkit - Call event even if no effects to apply
        """);
        source.insert("after EntityPotion/splash()/list", """
                Map<LivingEntity, Double> affected = new HashMap<>(); // Paper
        """);
        source.replace("after EntityPotion/splash()/call dO", "after EntityPotion/splash()/call c", """
                            // Paper start
                            double intensity = 1.0D - Math.sqrt(d0) / 4.0D;
                            affected.put(entityliving.getBukkitLivingEntity(), intensity);
                            // entityliving.damageEntity(DamageSource.c(entityliving, this.getShooter()), 1.0F); // Paper - moved down
        """);
        source.insert("tail EntityPotion/splash()", """
                org.bukkit.event.entity.PotionSplashEvent event = CraftEventFactory.callPotionSplashEvent(this, affected);
                if (!event.isCancelled()) {
                    for (LivingEntity affectedEntity : event.getAffectedEntities()) {
                        EntityLiving entityliving = ((CraftLivingEntity) affectedEntity).getHandle();
                        entityliving.damageEntity(DamageSource.indirectMagic(entityliving, this.getShooter()), 1.0F);
                    }
                }
                // Paper end
        """);
        source.insert("after EntityPotion/a(List<MobEffect>, Entity)/list1", """
                Map<LivingEntity, Double> affected = new HashMap<LivingEntity, Double>(); // CraftBukkit
        """);
        source.insert("before EntityPotion/a(List<MobEffect>, Entity)/d1", """
                                // Paper - diff on change, used when calling the splash event for water splash potions
        """);
        source.replace("EntityPotion/a(List<MobEffect>, Entity)/iterator1", """
                                // CraftBukkit start
                                affected.put((LivingEntity) entityliving.getBukkitEntity(), d1);
                            }
                        }
                    }
                }
        """);
        source.replace("before EntityPotion/a(List<MobEffect>, Entity)/block [7/10]", "after EntityPotion/a(List<MobEffect>, Entity)/mobeffectlist", """
                org.bukkit.event.entity.PotionSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPotionSplashEvent(this, affected);
                if (!event.isCancelled() && list != null && !list.isEmpty()) { // do not process effects if there are no effects to process
                    for (LivingEntity victim : event.getAffectedEntities()) {
                        if (!(victim instanceof CraftLivingEntity)) {
                            continue;
                        }
        """);
        source.replace("before EntityPotion/a(List<MobEffect>, Entity)/call isInstant", "after EntityPotion/a(List<MobEffect>, Entity)/i", """
                        EntityLiving entityliving = ((CraftLivingEntity) victim).getHandle();
                        double d1 = event.getIntensity(victim);
                        // CraftBukkit end
        """);
        source.replace("before EntityPotion/a(List<MobEffect>, Entity)/int_literal", "after EntityPotion/a(List<MobEffect>, Entity)/if [5/6]", """
                        Iterator iterator1 = list.iterator();

                        while (iterator1.hasNext()) {
                            MobEffect mobeffect = (MobEffect) iterator1.next();
                            MobEffectList mobeffectlist = mobeffect.getMobEffect();
                            // CraftBukkit start - Abide by PVP settings - for players only!
                            if (!this.world.pvpMode && this.getShooter() instanceof EntityPlayer && entityliving instanceof EntityPlayer && entityliving != this.getShooter()) {
                                int i = MobEffectList.getId(mobeffectlist);
                                // Block SLOWER_MOVEMENT, SLOWER_DIG, HARM, BLINDNESS, HUNGER, WEAKNESS and POISON potions
                                if (i == 2 || i == 4 || i == 7 || i == 15 || i == 17 || i == 18 || i == 19) {
                                    continue;
                                }
                            }
                            // CraftBukkit end

                            if (mobeffectlist.isInstant()) {
                                mobeffectlist.applyInstantEffect(this, this.getShooter(), entityliving, mobeffect.getAmplifier(), d1);
                            } else {
                                int i = (int) (d1 * (double) mobeffect.getDuration() + 0.5D);

                                if (i > 20) {
                                    entityliving.addEffect(new MobEffect(mobeffectlist, i, mobeffect.getAmplifier(), mobeffect.isAmbient(), mobeffect.isShowParticles()), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_SPLASH); // CraftBukkit
        """);
        source.replace("before EntityPotion/a(ItemStack, PotionRegistry)/call addEntity", "tail EntityPotion/a(ItemStack, PotionRegistry)", """
                // CraftBukkit start
                org.bukkit.event.entity.LingeringPotionSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callLingeringPotionSplashEvent(this, entityareaeffectcloud);
                if (!(event.isCancelled() || entityareaeffectcloud.dead)) {
                    this.world.addEntity(entityareaeffectcloud);
                } else {
                    entityareaeffectcloud.dead = true;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityPotion/a(BlockPosition, EnumDirection)/use Tag", "before EntityPotion/a(BlockPosition, EnumDirection)/call g", """
                    // CraftBukkit start
                    if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                        this.world.a(blockposition, false);
                    }
                    // CraftBukkit end
        """);
        source.replace("after EntityPotion/a(BlockPosition, EnumDirection)/call g", "after EntityPotion/a(BlockPosition, EnumDirection)/call set", """
                    // CraftBukkit start
                    if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, iblockdata.set(BlockCampfire.LIT, false)).isCancelled()) {
                        this.world.a((EntityHuman) null, 1009, blockposition, 0);
                        BlockCampfire.c((GeneratorAccess) this.world, blockposition, iblockdata);
                        this.world.setTypeUpdate(blockposition, (IBlockData) iblockdata.set(BlockCampfire.LIT, false));
                    }
                    // CraftBukkit end
        """);
    }
}
