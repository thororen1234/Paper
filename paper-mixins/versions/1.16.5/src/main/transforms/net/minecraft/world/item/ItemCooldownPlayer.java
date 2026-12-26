package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCooldownPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemCooldownPlayer", """
        import io.papermc.paper.event.player.PlayerItemCooldownEvent; // Paper

        """);
        source.replace("ItemCooldownPlayer/a", """
            private final EntityPlayer a; public EntityPlayer getEntityPlayer() { return a; } // Paper - OBFHELPER
        """);
        source.insert("after ItemCooldownPlayer/<init>(EntityPlayer)", """

            // Paper start
            @Override
            public void setCooldown(Item item, int ticks) {
                PlayerItemCooldownEvent event = new PlayerItemCooldownEvent(getEntityPlayer().getBukkitEntity(), org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(item), ticks);
                if (event.callEvent()) {
                    super.setCooldown(item, event.getCooldown());
                }
            }
            // Paper end
        """);
    }
}
