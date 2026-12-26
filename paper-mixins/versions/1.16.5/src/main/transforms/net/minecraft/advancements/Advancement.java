package io.papermc.paper.transforms.net.minecraft.advancements;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Advancement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Advancement/chatComponent", """
            public final org.bukkit.advancement.Advancement bukkit = new org.bukkit.craftbukkit.advancement.CraftAdvancement(this); // CraftBukkit
        """);
        source.insert("before Advancement/c()", """
            public final @Nullable AdvancementDisplay getAdvancementDisplay() { return this.c(); } // Paper - OBFHELPER
        """);
        source.insert("before Advancement/j()", """
            public final IChatBaseComponent getChatComponent() { return this.j(); } // Paper - OBFHELPER
        """);
        source.replace("head Advancement/SerializedAdvancement/b(MinecraftKey)", "after Advancement/SerializedAdvancement/b(MinecraftKey)/minecraftkey1", """
                    if (!this.a((Function<MinecraftKey, Advancement>) (minecraftkey1) -> { // CraftBukkit - decompile error
        """);
    }
}
