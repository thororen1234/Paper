package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMonster implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityMonster/<init>(EntityTypes<? extends EntityMonster>, World)", """
            public org.bukkit.craftbukkit.entity.CraftMonster getBukkitMonster() { return (org.bukkit.craftbukkit.entity.CraftMonster) super.getBukkitEntity(); } // Paper
        """);
    }
}
