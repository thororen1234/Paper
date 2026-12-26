package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.parameters;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootContextParameters implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootContextParameters/EXPLOSION_RADIUS", """
            public static final LootContextParameter<Integer> LOOTING_MOD = new LootContextParameter<>(new MinecraftKey("bukkit:looting_mod")); // CraftBukkit
        """);
    }
}
