package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemMapEmpty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ItemMapEmpty/a(ItemStack, World, EntityHuman, EnumHand)", "before ItemMapEmpty/a(ItemStack, World, EntityHuman, EnumHand)/s", """
                World worldMain = world.getServer().getServer().worlds.get(0); // CraftBukkit - store reference to primary world
                ItemStack itemstack1 = new ItemStack(Items.FILLED_MAP, 1, worldMain.b("map")); // CraftBukkit - use primary world for maps
        """);
        source.replace("ItemMapEmpty/a(ItemStack, World, EntityHuman, EnumHand)/use PersistentBase", """
                worldMain.a(s, (PersistentBase) worldmap); // CraftBukkit
        """);
        source.replace("ItemMapEmpty/a(ItemStack, World, EntityHuman, EnumHand)/primitive_type", """
                worldmap.map = (byte) ((WorldServer) world).dimension; // CraftBukkit - use bukkit dimension
        """);
        source.insert("after ItemMapEmpty/a(ItemStack, World, EntityHuman, EnumHand)/call c", """

                org.bukkit.craftbukkit.event.CraftEventFactory.callEvent(new org.bukkit.event.server.MapInitializeEvent(worldmap.mapView)); // CraftBukkit

        """);
    }
}
