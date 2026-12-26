package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLeash implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.craftbukkit.event.CraftEventFactory;
        """);
        source.insert("before EntityLeash/a(EntityHuman, ItemStack, EnumHand)/call setLeashHolder", """
                                // CraftBukkit start
                                if (CraftEventFactory.callPlayerLeashEntityEvent(entityinsentient, this, entityhuman).isCancelled()) {
                                    ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(entityinsentient, entityinsentient.getLeashHolder()));
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.replace("before EntityLeash/a(EntityHuman, ItemStack, EnumHand)/call die", "after EntityLeash/a(EntityHuman, ItemStack, EnumHand)/access abilities", """
                        // CraftBukkit start - Move below
                        // this.die();
                        boolean die = true;
                        // CraftBukkit end
                        if (true || entityhuman.abilities.canInstantlyBuild) { // CraftBukkit - Process for non-creative as well
        """);
        source.replace("EntityLeash/a(EntityHuman, ItemStack, EnumHand)/call unleash", """
                                    // CraftBukkit start
                                    if (CraftEventFactory.callPlayerUnleashEntityEvent(entityinsentient, entityhuman).isCancelled()) {
                                        die = false;
                                        continue;
                                    }
                                    entityinsentient.unleash(true, !entityhuman.abilities.canInstantlyBuild); // false -> survival mode boolean
                                    // CraftBukkit end
        """);
        source.insert("tail EntityLeash/a(EntityHuman, ItemStack, EnumHand)/block [8/10]", """
                            // CraftBukkit start
                            if (die) {
                                this.die();
                            }
                            // CraftBukkit end
        """);
    }
}
