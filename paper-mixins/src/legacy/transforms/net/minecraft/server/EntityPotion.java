package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        // CraftBukkit start
        import java.util.HashMap;

        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.entity.LivingEntity;
        // CraftBukkit end
        """);
        source.replace("before EntityPotion/a(MovingObjectPosition)/if [3/10]", "before EntityPotion/a(MovingObjectPosition)/call isLingering", """
                        if (true || !list.isEmpty()) { // CraftBukkit - Call event even if no effects to apply
        """);
        source.insert("before EntityPotion/a(MovingObjectPosition)/call setSource", """
                                entityareaeffectcloud.projectileSource = this.projectileSource; // CraftBukkit
        """);
        source.replace("EntityPotion/a(MovingObjectPosition)/call addEntity", """
                                // CraftBukkit start
                                org.bukkit.event.entity.LingeringPotionSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callLingeringPotionSplashEvent(this, entityareaeffectcloud);
                                if (!(event.isCancelled() || entityareaeffectcloud.dead)) {
                                    this.world.addEntity(entityareaeffectcloud);
                                } else {
                                    entityareaeffectcloud.dead = true;
                                }
                                // CraftBukkit end
        """);
        source.insert("after EntityPotion/a(MovingObjectPosition)/list1", """

                                // CraftBukkit
                                HashMap<LivingEntity, Double> affected = new HashMap<LivingEntity, Double>();
        """);
        source.replace("EntityPotion/a(MovingObjectPosition)/iterator2", """
                                                // CraftBukkit start
                                                affected.put((LivingEntity) entityliving.getBukkitEntity(), d1);
                                            }
                                        }
                                    }
                                }
        """);
        source.replace("before EntityPotion/a(MovingObjectPosition)/block [15/18]", "after EntityPotion/a(MovingObjectPosition)/mobeffectlist", """
                                org.bukkit.event.entity.PotionSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPotionSplashEvent(this, affected);
                                if (!event.isCancelled() && list != null && !list.isEmpty()) { // do not process effects if there are no effects to process
                                    for (LivingEntity victim : event.getAffectedEntities()) {
                                        if (!(victim instanceof CraftLivingEntity)) {
                                            continue;
                                        }
        """);
        source.replace("before EntityPotion/a(MovingObjectPosition)/call isInstant", "after EntityPotion/a(MovingObjectPosition)/i", """
                                        EntityLiving entityliving = ((CraftLivingEntity) victim).getHandle();
                                        double d1 = event.getIntensity(victim);
                                        // CraftBukkit end
        """);
        source.replace("before EntityPotion/a(MovingObjectPosition)/greater_than", "after EntityPotion/a(MovingObjectPosition)/if [9/10]", """
                                        Iterator iterator2 = list.iterator();

                                        while (iterator2.hasNext()) {
                                            MobEffect mobeffect1 = (MobEffect) iterator2.next();
                                            MobEffectList mobeffectlist = mobeffect1.getMobEffect();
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
                                                mobeffectlist.applyInstantEffect(this, this.getShooter(), entityliving, mobeffect1.getAmplifier(), d1);
                                            } else {
                                                int i = (int) (d1 * (double) mobeffect1.getDuration() + 0.5D);

                                                if (i > 20) {
                                                    entityliving.addEffect(new MobEffect(mobeffectlist, i, mobeffect1.getAmplifier()));
        """);
        source.insert("after EntityPotion/a(MovingObjectPosition)/if [3/10]", """
                    }
        """);
        source.replace("before EntityPotion/a(MovingObjectPosition)/call a [8/8]", "after EntityPotion/a(MovingObjectPosition)/if [2/10]", """
                    this.world.triggerEffect(2002, new BlockPosition(this), PotionRegistry.a(potionregistry));
                    this.die();
        """);
        source.insert("after EntityPotion/a(BlockPosition)/equal_to",
        //? if >= 1.10.2 {
            """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, Blocks.AIR, 0).isCancelled()) return; // CraftBukkit
        """);
        //?} else {
        /*    """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, blockposition.getX(), blockposition.getY(), blockposition.getZ(), Blocks.AIR, 0).isCancelled()) return; // CraftBukkit
        """);
        *///?}
    }
}
