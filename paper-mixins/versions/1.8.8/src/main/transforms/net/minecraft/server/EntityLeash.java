package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLeash implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("before EntityLeash/e(EntityHuman)/call setLeashHolder", """
                            // CraftBukkit start
                            if (CraftEventFactory.callPlayerLeashEntityEvent(entityinsentient, this, entityhuman).isCancelled()) {
                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(1, entityinsentient, entityinsentient.getLeashHolder()));
                                continue;
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntityLeash/e(EntityHuman)/call die", "after EntityLeash/e(EntityHuman)/access abilities", """
                    // CraftBukkit start - Move below
                    // this.die();
                    boolean die = true;
                    // CraftBukkit end
                    if (true || entityhuman.abilities.canInstantlyBuild) { // CraftBukkit - Process for non-creative as well
        """);
        source.replace("EntityLeash/e(EntityHuman)/call unleash", """
                                // CraftBukkit start
                                if (CraftEventFactory.callPlayerUnleashEntityEvent(entityinsentient, entityhuman).isCancelled()) {
                                    die = false;
                                    continue;
                                }
                                entityinsentient.unleash(true, !entityhuman.abilities.canInstantlyBuild); // false -> survival mode boolean
                                // CraftBukkit end
        """);
        source.insert("after EntityLeash/e(EntityHuman)/if [4/5]", """
                    // CraftBukkit start
                    if (die) {
                        this.die();
                    }
                    // CraftBukkit end
        """);
    }
}
