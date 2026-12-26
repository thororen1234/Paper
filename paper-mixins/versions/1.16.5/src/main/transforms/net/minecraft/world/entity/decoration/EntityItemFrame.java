package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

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
        source.replace("after EntityItemFrame/updateBoundingBox()/d0", "after EntityItemFrame/updateBoundingBox()/d3", """
                    double d1 = (double) blockPosition.getX() + 0.5D - (double) direction.getAdjacentX() * 0.46875D;
                    double d2 = (double) blockPosition.getY() + 0.5D - (double) direction.getAdjacentY() * 0.46875D;
                    double d3 = (double) blockPosition.getZ() + 0.5D - (double) direction.getAdjacentZ() * 0.46875D;
        """);
        source.replace("before EntityItemFrame/updateBoundingBox()/call setPositionRaw", "after EntityItemFrame/updateBoundingBox()/call n", """
                    if (entity != null) {
                        entity.setPositionRaw(d1, d2, d3);
                    }
                    double d4 = (double) width;
                    double d5 = (double) height;
                    double d6 = (double) width;
                    EnumDirection.EnumAxis enumdirection_enumaxis = direction.n();
        """);
        source.replace("EntityItemFrame/updateBoundingBox()/call a", """
                    return new AxisAlignedBB(d1 - d4, d2 - d5, d3 - d6, d1 + d4, d2 + d5, d3 + d6);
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
