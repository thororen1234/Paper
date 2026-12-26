package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestLock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access item", """

        // CraftBukkit start
        import org.bukkit.ChatColor;
        import org.bukkit.craftbukkit.util.CraftChatMessage;
        // CraftBukkit end
        """);
        source.replace("head ChestLock/a(ItemStack)", "tail ChestLock/a(ItemStack)", """
                // CraftBukkit start - SPIGOT-6307: Check for color codes if the lock contains color codes
                if (this.key.isEmpty()) return true;
                if (!itemstack.isEmpty() && itemstack.hasName()) {
                    if (this.key.indexOf(ChatColor.COLOR_CHAR) == -1) {
                        // The lock key contains no color codes, so let's ignore colors in the item display name (vanilla Minecraft behavior):
                        return this.key.equals(itemstack.getName().getString());
                    } else {
                        // The lock key contains color codes, so let's take them into account:
                        return this.key.equals(CraftChatMessage.fromComponent(itemstack.getName()));
                    }
                }
                return false;
                // CraftBukkit end
        """);
    }
}
