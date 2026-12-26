package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffectList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MobEffectList", """
        // CraftBukkit start
        import net.minecraft.network.protocol.game.PacketPlayOutUpdateHealth;
        import net.minecraft.server.level.EntityPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;
        // CraftBukkit end

        """);
        source.replace("head MobEffectList/getId(MobEffectList)", "tail MobEffectList/getId(MobEffectList)", """
                return IRegistry.MOB_EFFECT.a(mobeffectlist); // CraftBukkit - decompile error
        """);
        source.replace("after MobEffectList/tick(EntityLiving, int)/less_than", "tail MobEffectList/tick(EntityLiving, int)/block [3/12]", """
                        entityliving.heal(1.0F, RegainReason.MAGIC_REGEN); // CraftBukkit
        """);
        source.replace("after MobEffectList/tick(EntityLiving, int)/greater_than", "tail MobEffectList/tick(EntityLiving, int)/block [5/12]", """
                        entityliving.damageEntity(CraftEventFactory.POISON, 1.0F);  // CraftBukkit - DamageSource.MAGIC -> CraftEventFactory.POISON
        """);
        source.replace("MobEffectList/tick(EntityLiving, int)/multiply", """
                    ((EntityHuman) entityliving).applyExhaustion(0.005F * (float) (i + 1), org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.HUNGER_EFFECT); // CraftBukkit - EntityExhaustionEvent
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
    }
}
