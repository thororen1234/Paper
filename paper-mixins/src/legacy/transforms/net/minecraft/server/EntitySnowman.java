package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySnowman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.9.4 {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.event.block.EntityBlockFormEvent;
        // CraftBukkit end
        """);
        source.replace("after EntitySnowman/n()/greater_than", "after EntitySnowman/n()/access BURN",
        //?} else {
        /*source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.event.block.EntityBlockFormEvent;
        // CraftBukkit end
        """);
        source.replace("after EntitySnowman/m()/greater_than", "after EntitySnowman/m()/access BURN",
        *///?}
            """
                        this.damageEntity(CraftEventFactory.MELTING, 1.0F); // CraftBukkit - DamageSource.BURN -> CraftEventFactory.MELTING
        """);
        source.replace(
            //? if >= 1.9.4 {
            "after EntitySnowman/n()/equal_to", "after EntitySnowman/n()/call getBlockData",
            //?} else {
            /*"after EntitySnowman/m()/equal_to", "after EntitySnowman/m()/call getBlockData",
            *///?}
            """
                            // CraftBukkit start
                            org.bukkit.block.BlockState blockState = this.world.getWorld().getBlockAt(i, j, k).getState();
                            blockState.setType(CraftMagicNumbers.getMaterial(Blocks.SNOW_LAYER));

                            EntityBlockFormEvent event = new EntityBlockFormEvent(this.getBukkitEntity(), blockState.getBlock(), blockState);
                            this.world.getServer().getPluginManager().callEvent(event);

                            if(!event.isCancelled()) {
                                blockState.update(true);
                            }
                            // CraftBukkit end
        """);
    }
}
