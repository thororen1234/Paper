package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementDataPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AdvancementDataPlayer/b", "head AdvancementDataPlayer/anonymous", """
            private static final TypeToken<Map<MinecraftKey, AdvancementProgress>> c = new TypeToken<Map<MinecraftKey, AdvancementProgress>>() { // CraftBukkit - decompile error
        """);
        source.replace("AdvancementDataPlayer/e()/entry", """
                    Entry<Advancement, AdvancementProgress> entry = (Entry) iterator.next(); // CraftBukkit - decompile error
        """);
        source.replace("after AdvancementDataPlayer/g()/s", "after AdvancementDataPlayer/g()/map", """
                        Map<MinecraftKey, AdvancementProgress> map = (Map) ChatDeserializer.a(AdvancementDataPlayer.b, s, AdvancementDataPlayer.c.getType()); // CraftBukkit
        """);
        source.replace("AdvancementDataPlayer/g()/call warn", """
                                // CraftBukkit start
                                if (((MinecraftKey) entry.getKey()).b().equals("minecraft")) {
                                    AdvancementDataPlayer.a.warn("Ignored advancement \\'" + entry.getKey() + "\\' in progress file " + this.e + " - it doesn\\'t exist anymore?");
                                }
                                // CraftBukkit end
        """);
        source.insert("head AdvancementDataPlayer/c()", """
                if (org.spigotmc.SpigotConfig.disableAdvancementSaving) return;
        """);
        source.insert("after AdvancementDataPlayer/grantCriteria(Advancement, String)/use s", """
                    // Paper start
                    if (!new com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent(this.player.getBukkitEntity(), advancement.bukkit, s).callEvent()) {
                        advancementprogress.b(s);
                        return false;
                    }
                    // Paper end
        """);
        source.insert("after AdvancementDataPlayer/grantCriteria(Advancement, String)/logical_complement", """
                        this.player.world.getServer().getPluginManager().callEvent(new org.bukkit.event.player.PlayerAdvancementDoneEvent(this.player.getBukkitEntity(), advancement.bukkit)); // CraftBukkit
        """);
    }
}
