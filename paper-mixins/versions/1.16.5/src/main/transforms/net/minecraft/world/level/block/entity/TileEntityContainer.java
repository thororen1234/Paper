package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access SoundCategory", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("TileEntityContainer/load(IBlockData, NBTTagCompound)/call a", """
                    this.customName = MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound); // Paper - Catch ParseException
        """);
        source.insert("tail TileEntityContainer", """

            // CraftBukkit start
            @Override
            public org.bukkit.Location getLocation() {
                if (world == null) return null;
                return new org.bukkit.Location(world.getWorld(), position.getX(), position.getY(), position.getZ());
            }
            // CraftBukkit end
        """);
    }
}
