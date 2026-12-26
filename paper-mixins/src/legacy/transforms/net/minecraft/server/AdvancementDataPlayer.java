package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementDataPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AdvancementDataPlayer/g()/call warn",
        //? if >= 1.14.4 {
            """
                                    // CraftBukkit start
                                    if (entry.getKey().getNamespace().equals("minecraft")) {
                                        AdvancementDataPlayer.LOGGER.warn("Ignored advancement '{}' in progress file {} - it doesn't exist anymore?", entry.getKey(), this.e);
                                    }
                                    // CraftBukkit end
        """);
        //?} else {
        /*    """
                                    // CraftBukkit start
                                    if (((MinecraftKey) entry.getKey()).b().equals("minecraft")) {
                                        AdvancementDataPlayer.a.warn("Ignored advancement '{}' in progress file {} - it doesn't exist anymore?", entry.getKey(), this.e);
                                    }
                                    // CraftBukkit end
        """);
        *///?}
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
