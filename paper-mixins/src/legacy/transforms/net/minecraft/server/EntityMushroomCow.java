package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMushroomCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.11.2 {
        source.insert("after use javax", """
        import org.bukkit.event.player.PlayerShearEntityEvent; // CraftBukkit
        """);
        source.insert("before EntityMushroomCow/a(EntityHuman, EnumHand)/call die",
        //?} else if >= 1.9.4 {
        /*source.insert("after use javax", """
        import org.bukkit.event.player.PlayerShearEntityEvent; // CraftBukkit
        """);
        source.insert("before EntityMushroomCow/a(EntityHuman, EnumHand, ItemStack)/call die",
        *///?} else {
        /*source.insert("after package", """

        import org.bukkit.event.player.PlayerShearEntityEvent; // CraftBukkit
        """);
        source.insert("before EntityMushroomCow/a(EntityHuman)/call die",
        *///?}
            """
                    // CraftBukkit start
                    PlayerShearEntityEvent event = new PlayerShearEntityEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), this.getBukkitEntity());
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end
        """);
    }
}
