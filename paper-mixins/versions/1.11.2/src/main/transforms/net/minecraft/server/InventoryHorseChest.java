package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryHorseChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before InventoryHorseChest/<init>(String, int)", "tail InventoryHorseChest/<init>(String, int)", """
            // CraftBukkit start
            public InventoryHorseChest(String s, int i, EntityHorseAbstract owner) {
                super(s, false, i, (org.bukkit.entity.AbstractHorse) owner.getBukkitEntity());
                // CraftBukkit end
        """);
    }
}
