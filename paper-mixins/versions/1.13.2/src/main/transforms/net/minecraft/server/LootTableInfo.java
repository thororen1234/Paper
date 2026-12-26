package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTableInfo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootTableInfo/a", """
            public final int lootingMod; // CraftBukkit - add field
        """);
        source.replace("before LootTableInfo/<init>(float, WorldServer, LootTableRegistry, Entity, EntityHuman, DamageSource, BlockPosition)", "head LootTableInfo/<init>(float, WorldServer, LootTableRegistry, Entity, EntityHuman, DamageSource, BlockPosition)", """
            // CraftBukkit - add looting modifier to constructor
            public LootTableInfo(float f, WorldServer worldserver, LootTableRegistry loottableregistry, @Nullable Entity entity, @Nullable EntityHuman entityhuman, @Nullable DamageSource damagesource, @Nullable BlockPosition blockposition, int lootingModifier) {
        """);
        source.insert("tail LootTableInfo/<init>(float, WorldServer, LootTableRegistry, Entity, EntityHuman, DamageSource, BlockPosition)", """
                this.lootingMod = lootingModifier; // CraftBukkit
        """);
        source.insert("after LootTableInfo/Builder/b", """
                private int lootingMod = org.bukkit.loot.LootContext.DEFAULT_LOOT_MODIFIER; // CraftBukkit
        """);
        source.insert("before LootTableInfo/Builder/build()", """
                // CraftBukkit start - add looting modifier
                public LootTableInfo.Builder lootingModifier(int modifier) {
                    this.lootingMod = modifier;
                    return this;
                }
                // CraftBukkit end

        """);
        source.replace("head LootTableInfo/Builder/build()", "tail LootTableInfo/Builder/build()", """
                    return new LootTableInfo(this.b, this.a, this.a.getMinecraftServer().getLootTableRegistry(), this.c, this.d, this.e, this.f, this.lootingMod); // CraftBukkit add looting modifier
        """);
    }
}
