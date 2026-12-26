package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Advancement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Advancement/h", """
            public final org.bukkit.advancement.Advancement bukkit = new org.bukkit.craftbukkit.advancement.CraftAdvancement(this); // CraftBukkit
        """);
        //? if >= 1.13.2 {
        source.replace("head Advancement/SerializedAdvancement/b(MinecraftKey)", "after Advancement/SerializedAdvancement/b(MinecraftKey)/minecraftkey1", """
                    if (!this.a((Function<MinecraftKey, Advancement>) (minecraftkey1) -> { // CraftBukkit - decompile error
        """);
        //?}
    }
}
