package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        // CraftBukkit start
        import java.util.stream.Collectors;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.world.LootGenerateEvent;
        // CraftBukkit end
        """);
        source.insert("head LootTable/fillInventory(IInventory, LootTableInfo)", """
                // CraftBukkit start
                this.fillInventory(iinventory, loottableinfo, false);
            }

            public void fillInventory(IInventory iinventory, LootTableInfo loottableinfo, boolean plugin) {
                // CraftBukkit end
        """);
        source.insert("after LootTable/fillInventory(IInventory, LootTableInfo)/random", """
                // CraftBukkit start
                LootGenerateEvent event = CraftEventFactory.callLootGenerateEvent(iinventory, this, loottableinfo, list, plugin);
                if (event.isCancelled()) {
                    return;
                }
                list = event.getLoot().stream().map(CraftItemStack::asNMSCopy).collect(Collectors.toList());
                // CraftBukkit end
        """);
    }
}
