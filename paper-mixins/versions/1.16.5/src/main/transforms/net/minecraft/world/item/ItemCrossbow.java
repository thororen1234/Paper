package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCrossbow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access List", """
        import org.bukkit.inventory.EquipmentSlot; // Paper
        import io.papermc.paper.event.entity.EntityLoadCrossbowEvent; // Paper - EntityLoadCrossbowEvent namespace conflicts
        """);
        source.replace("before ItemCrossbow/a(ItemStack, World, EntityLiving, int)/if", "after ItemCrossbow/a(ItemStack, World, EntityLiving, int)/call d", """
                // Paper start - EntityLoadCrossbowEvent
                if (f >= 1.0F && !d(itemstack) /*&& a(entityliving, itemstack)*/) {
                    final EntityLoadCrossbowEvent event = new EntityLoadCrossbowEvent(entityliving.getBukkitLivingEntity(), itemstack.asBukkitMirror(), entityliving.getRaisedHand() == EnumHand.MAIN_HAND ? EquipmentSlot.HAND : EquipmentSlot.OFF_HAND);
                    if (!event.callEvent() || !attemptProjectileLoad(entityliving, itemstack, event.shouldConsumeItem())) return;
                // Paper end
        """);
        source.replace("before ItemCrossbow/a(EntityLiving, ItemStack)", "head ItemCrossbow/a(EntityLiving, ItemStack)", """
            private static boolean attemptProjectileLoad(EntityLiving ent, ItemStack bow) { return a(ent, bow); } // Paper - EntityLoadCrossbowEvent - OBFHELPER
            private static boolean attemptProjectileLoad(EntityLiving ent, ItemStack bow, boolean consume) { return a(ent, bow, consume); } // Paper - EntityLoadCrossbowEvent - OBFHELPER
            private static boolean a(EntityLiving entityliving, ItemStack itemstack) { return a(entityliving, itemstack, true); };// Paper - add consume
            private static boolean a(EntityLiving entityliving, ItemStack itemstack, boolean consume) { // Paper - add consume
        """);
        source.replace("after ItemCrossbow/a(EntityLiving, ItemStack)/j", "after ItemCrossbow/a(EntityLiving, ItemStack)/flag", """
                boolean flag = !consume || entityliving instanceof EntityHuman && ((EntityHuman) entityliving).abilities.canInstantlyBuild; // Paper - add consme
        """);
        source.insert("tail ItemCrossbow/a(EntityLiving, ItemStack)/block [4/5]", """
                        // CraftBukkit start - SPIGOT-4870, MC-150847
                    } else if (itemstack1.isEmpty()) {
                        return false;
                        // CraftBukkit end
        """);
        source.insert("after ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/minus", """
                        ((EntityFireworks) object).spawningEntity = entityliving.getUniqueID(); // Paper
        """);
        source.insert("after ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/if [4/4]", """
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(entityliving, itemstack, itemstack1, (Entity) object, entityliving.getRaisedHand(), f, true);
                    if (event.isCancelled()) {
                        event.getProjectile().remove();
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("after ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/call damage", "before ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/call locY", """
                    // CraftBukkit start
                    if (event.getProjectile() == ((Entity) object).getBukkitEntity()) {
                        if (!world.addEntity((Entity) object)) {
                            if (entityliving instanceof EntityPlayer) {
                                ((EntityPlayer) entityliving).getBukkitEntity().updateInventory();
                            }
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
