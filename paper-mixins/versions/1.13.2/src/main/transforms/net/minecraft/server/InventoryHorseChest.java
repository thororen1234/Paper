package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryHorseChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before InventoryHorseChest/<init>(IChatBaseComponent, int)", "tail InventoryHorseChest/<init>(IChatBaseComponent, int)", """
            // CraftBukkit start
            public InventoryHorseChest(IChatBaseComponent ichatbasecomponent, int i, EntityHorseAbstract owner) {
                super(ichatbasecomponent, i, (org.bukkit.entity.AbstractHorse) owner.getBukkitEntity());
                // CraftBukkit end
        """);
    }
}
