package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySnowman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.event.block.EntityBlockFormEvent;
        // CraftBukkit end
        """);
        source.replace("after EntitySnowman/n()/greater_than", "after EntitySnowman/n()/access BURN", """
                        this.damageEntity(CraftEventFactory.MELTING, 1.0F); // CraftBukkit - DamageSource.BURN -> CraftEventFactory.MELTING
        """);
        source.replace("after EntitySnowman/n()/equal_to", "after EntitySnowman/n()/call getBlockData", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this.world, blockposition, Blocks.SNOW_LAYER, this); // CraftBukkit
        """);
    }
}
