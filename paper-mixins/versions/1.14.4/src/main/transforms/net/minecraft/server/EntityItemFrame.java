package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityItemFrame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityItemFrame/updateBoundingBox()/d0", """
                    // CraftBukkit start code moved in to calculateBoundingBox
                    this.a(calculateBoundingBox(this, this.blockPosition, this.direction, this.getHangingWidth(), this.getHangingHeight()));
                    // CraftBukkit end
                }
            }

            // CraftBukkit start - break out BB calc into own method
            public static AxisAlignedBB calculateBoundingBox(@Nullable Entity entity, BlockPosition blockPosition, EnumDirection direction, int width, int height) {
                {
        """);
        source.replace("before EntityItemFrame/updateBoundingBox()/call getX", "after EntityItemFrame/updateBoundingBox()/call k", """
                    double locX = (double) blockPosition.getX() + 0.5D - (double) direction.getAdjacentX() * 0.46875D;
                    double locY = (double) blockPosition.getY() + 0.5D - (double) direction.getAdjacentY() * 0.46875D;
                    double locZ = (double) blockPosition.getZ() + 0.5D - (double) direction.getAdjacentZ() * 0.46875D;
                    if (entity != null) {
                        entity.locX = locX;
                        entity.locY = locY;
                        entity.locZ = locZ;
                    }
                    double d1 = (double) width;
                    double d2 = (double) height;
                    double d3 = (double) width;
                    EnumDirection.EnumAxis enumdirection_enumaxis = direction.k();
        """);
        source.replace("EntityItemFrame/updateBoundingBox()/call a", """
                    return new AxisAlignedBB(locX - d1, locY - d2, locZ - d3, locX + d1, locY + d2, locZ + d3);
        """);
        source.insert("after EntityItemFrame/updateBoundingBox()", """
            // CraftBukkit end
        """);
        source.insert("before EntityItemFrame/damageEntity(DamageSource, float)/call b", """
                        // CraftBukkit start - fire EntityDamageEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f, false) || this.dead) {
                            return true;
                        }
                        // CraftBukkit end
        """);
        source.insert("head EntityItemFrame/setItem(ItemStack, boolean)", """
                // CraftBukkit start
                this.setItem(itemstack, flag, true);
            }

            public void setItem(ItemStack itemstack, boolean flag, boolean playSound) {
                // CraftBukkit end
        """);
        source.replace("after EntityItemFrame/setItem(ItemStack, boolean)/call set", "before EntityItemFrame/setItem(ItemStack, boolean)/float_literal", """
                if (!itemstack.isEmpty() && flag && playSound) { // CraftBukkit // Paper - only play sound when update flag is set
        """);
    }
}
