package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffectList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;
        // CraftBukkit end
        """);
        source.replace("head MobEffectList/getId(MobEffectList)", "tail MobEffectList/getId(MobEffectList)",
        //? if >= 1.13.2 {
            """
                return IRegistry.MOB_EFFECT.a(mobeffectlist); // CraftBukkit - decompile error
        """);
        //?} else {
        /*    """
                return MobEffectList.REGISTRY.a(mobeffectlist); // CraftBukkit - decompile error
        """);
        *///?}
        source.replace("after MobEffectList/tick(EntityLiving, int)/less_than", "tail MobEffectList/tick(EntityLiving, int)/block [3/12]", """
                        entityliving.heal(1.0F, RegainReason.MAGIC_REGEN); // CraftBukkit
        """);
        source.replace("after MobEffectList/tick(EntityLiving, int)/greater_than", "tail MobEffectList/tick(EntityLiving, int)/block [5/12]", """
                        entityliving.damageEntity(CraftEventFactory.POISON, 1.0F);  // CraftBukkit - DamageSource.MAGIC -> CraftEventFactory.POISON
        """);
        source.replace("MobEffectList/tick(EntityLiving, int)/call eat", """
                        // CraftBukkit start
                        EntityHuman entityhuman = (EntityHuman) entityliving;
                        int oldFoodLevel = entityhuman.getFoodData().foodLevel;

                        org.bukkit.event.entity.FoodLevelChangeEvent event = CraftEventFactory.callFoodLevelChangeEvent(entityhuman, i + 1 + oldFoodLevel);

                        if (!event.isCancelled()) {
                            entityhuman.getFoodData().eat(event.getFoodLevel() - oldFoodLevel, 1.0F);
                        }

                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutUpdateHealth(((EntityPlayer) entityhuman).getBukkitEntity().getScaledHealth(), entityhuman.getFoodData().foodLevel, entityhuman.getFoodData().saturationLevel));
                        // CraftBukkit end
        """);
        source.replace("MobEffectList/tick(EntityLiving, int)/call max", """
                    entityliving.heal((float) Math.max(4 << i, 0), RegainReason.MAGIC); // CraftBukkit
        """);
        source.replace("MobEffectList/applyInstantEffect(Entity, Entity, EntityLiving, int, double)/call heal", """
                    entityliving.heal((float) j, RegainReason.MAGIC); // CraftBukkit
        """);
        //? if >= 1.13.2 {
        source.insert("tail MobEffectList/m()", """
                // CraftBukkit start
                for (Object effect : IRegistry.MOB_EFFECT) {
                    org.bukkit.potion.PotionEffectType.registerPotionEffectType(new org.bukkit.craftbukkit.potion.CraftPotionEffectType((MobEffectList) effect));
                }
                // CraftBukkit end
        """);
        //?} else if >= 1.10.2 {
        /*source.insert("tail MobEffectList/k()", """
                // CraftBukkit start
                for (Object effect : REGISTRY) {
                    org.bukkit.potion.PotionEffectType.registerPotionEffectType(new org.bukkit.craftbukkit.potion.CraftPotionEffectType((MobEffectList) effect));
                }
                // CraftBukkit end
        """);
        *///?} else {
        /*source.insert("tail MobEffectList/k()", """
                // CraftBukkit start
                for (MobEffectList effect : REGISTRY) {
                    org.bukkit.potion.PotionEffectType.registerPotionEffectType(new org.bukkit.craftbukkit.potion.CraftPotionEffectType(effect));
                }
                // CraftBukkit end
        """);
        *///?}
    }
}
