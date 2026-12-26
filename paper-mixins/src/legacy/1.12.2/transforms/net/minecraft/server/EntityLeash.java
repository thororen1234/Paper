package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLeash implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.craftbukkit.event.CraftEventFactory;
        """);
        //? if >= 1.12.2 {
        source.insert("tail EntityLeash/updateBoundingBox()", """
                if (valid) world.entityJoinedWorld(this, false); // CraftBukkit
        """);
        //?}
        source.insert("before EntityLeash/b(EntityHuman, EnumHand)/call setLeashHolder", """
                            // CraftBukkit start
                            if (CraftEventFactory.callPlayerLeashEntityEvent(entityinsentient, this, entityhuman).isCancelled()) {
                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(entityinsentient, entityinsentient.getLeashHolder()));
                                continue;
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntityLeash/b(EntityHuman, EnumHand)/call die", "after EntityLeash/b(EntityHuman, EnumHand)/access abilities", """
                        // CraftBukkit start - Move below
                        // this.die();
                        boolean die = true;
                        // CraftBukkit end
                        if (true || entityhuman.abilities.canInstantlyBuild) { // CraftBukkit - Process for non-creative as well
        """);
        source.replace("EntityLeash/b(EntityHuman, EnumHand)/call unleash", """
                                    // CraftBukkit start
                                    if (CraftEventFactory.callPlayerUnleashEntityEvent(entityinsentient, entityhuman).isCancelled()) {
                                        die = false;
                                        continue;
                                    }
                                    entityinsentient.unleash(true, !entityhuman.abilities.canInstantlyBuild); // false -> survival mode boolean
                                    // CraftBukkit end
        """);
        source.insert("tail EntityLeash/b(EntityHuman, EnumHand)/block [7/9]", """
                            // CraftBukkit start
                            if (die) {
                                this.die();
                            }
                            // CraftBukkit end
        """);
    }
}
