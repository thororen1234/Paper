package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLeash implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        // CraftBukkit start
        import net.minecraft.network.protocol.game.PacketPlayOutAttachEntity;
        import net.minecraft.server.level.EntityPlayer;
        import net.minecraft.server.level.WorldServer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end

        import org.bukkit.event.player.PlayerUnleashEntityEvent; // Paper
        """);
        source.insert("tail EntityLeash/updateBoundingBox()", """
                if (valid) ((WorldServer) world).chunkCheck(this); // CraftBukkit
        """);
        source.insert("before EntityLeash/a(EntityHuman, EnumHand)/call setLeashHolder", """
                            // CraftBukkit start
                            if (CraftEventFactory.callPlayerLeashEntityEvent(entityinsentient, this, entityhuman).isCancelled()) {
                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(entityinsentient, entityinsentient.getLeashHolder()));
                                continue;
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntityLeash/a(EntityHuman, EnumHand)/call die", "after EntityLeash/a(EntityHuman, EnumHand)/access abilities", """
                        // CraftBukkit start - Move below
                        // this.die();
                        boolean die = true;
                        // CraftBukkit end
                        if (true || entityhuman.abilities.canInstantlyBuild) { // CraftBukkit - Process for non-creative as well
        """);
        source.replace("EntityLeash/a(EntityHuman, EnumHand)/call unleash", """
                                    // CraftBukkit start
                                    // Paper start - drop leash variable
                                    PlayerUnleashEntityEvent event = CraftEventFactory.callPlayerUnleashEntityEvent(entityinsentient, entityhuman, !entityhuman.abilities.canInstantlyBuild);
                                    if (event.isCancelled()) {
                                        // Paper end
                                        die = false;
                                        continue;
                                    }
                                    entityinsentient.unleash(true, event.isDropLeash()); // false -> survival mode boolean // Paper - drop leash variable
                                    // CraftBukkit end
        """);
        source.insert("tail EntityLeash/a(EntityHuman, EnumHand)/block [7/9]", """
                            // CraftBukkit start
                            if (die) {
                                this.die();
                            }
                            // CraftBukkit end
        """);
    }
}
