package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityItemFrame implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
