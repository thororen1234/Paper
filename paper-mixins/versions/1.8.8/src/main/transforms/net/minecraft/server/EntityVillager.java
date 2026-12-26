package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """
        import org.bukkit.craftbukkit.entity.CraftVillager; // CraftBukkit
        """);
        source.replace("after EntityVillager/<init>(World, int)/call super", "after EntityVillager/<init>(World, int)/assignment", """
                this.inventory = new InventorySubcontainer("Items", false, 8, (CraftVillager) this.getBukkitEntity()); // CraftBukkit add argument
        """);
    }
}
