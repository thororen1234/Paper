package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

        // CraftBukkit start
        import java.util.HashMap;

        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.entity.LivingEntity;
        // CraftBukkit end
        """);
        source.replace("before EntityPotion/a(MovingObjectPosition)/not_equal_to", "before EntityPotion/a(MovingObjectPosition)/call grow", """
                    if (true || list != null && !list.isEmpty()) { // CraftBukkit - Call event even if no effects to apply
        """);
        source.replace("before EntityPotion/a(MovingObjectPosition)/if [3/7]", "before EntityPotion/a(MovingObjectPosition)/iterator", """
                        if (true || !list1.isEmpty()) { // CraftBukkit - Run code even if there are no entities around
        """);
        source.insert("after EntityPotion/a(MovingObjectPosition)/iterator", """

                            // CraftBukkit
                            HashMap<LivingEntity, Double> affected = new HashMap<LivingEntity, Double>();
        """);
        source.insert("before EntityPotion/a(MovingObjectPosition)/iterator1", """
                                    // CraftBukkit start
                                    affected.put((LivingEntity) entityliving.getBukkitEntity(), d1);
                                }
                            }

                            org.bukkit.event.entity.PotionSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPotionSplashEvent(this, affected);
                            if (!event.isCancelled() && list != null && !list.isEmpty()) { // do not process effects if there are no effects to process
                                for (LivingEntity victim : event.getAffectedEntities()) {
                                    if (!(victim instanceof CraftLivingEntity)) {
                                        continue;
                                    }

                                    EntityLiving entityliving = ((CraftLivingEntity) victim).getHandle();
                                    double d1 = event.getIntensity(victim);
                                    // CraftBukkit end

        """);
        source.insert("after EntityPotion/a(MovingObjectPosition)/i", """

                                        // CraftBukkit start - Abide by PVP settings - for players only!
                                        if (!this.world.pvpMode && this.getShooter() instanceof EntityPlayer && entityliving instanceof EntityPlayer && entityliving != this.getShooter()) {
                                            // Block SLOWER_MOVEMENT, SLOWER_DIG, HARM, BLINDNESS, HUNGER, WEAKNESS and POISON potions
                                            if (i == 2 || i == 4 || i == 7 || i == 15 || i == 17 || i == 18 || i == 19) continue;
                                        }
                                        // CraftBukkit end
        """);
    }
}
