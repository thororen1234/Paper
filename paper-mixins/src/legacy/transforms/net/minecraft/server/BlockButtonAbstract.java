package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockButtonAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after use javax",
            //?} else {
            /*"after access Random",
            *///?}
            """

        // CraftBukkit start
        import org.bukkit.event.block.BlockRedstoneEvent;
        import org.bukkit.event.entity.EntityInteractEvent;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.9.4 {
            "before BlockButtonAbstract/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/call set",
            //?} else {
            /*"before BlockButtonAbstract/interact(World, BlockPosition, IBlockData, EntityHuman, EnumDirection, float, float, float)/call set",
            *///?}
            """
                    // CraftBukkit start
                    boolean powered = ((Boolean) iblockdata.get(POWERED));
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    int old = (powered) ? 15 : 0;
                    int current = (!powered) ? 15 : 0;

                    BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, old, current);
                    world.getServer().getPluginManager().callEvent(eventRedstone);

                    if ((eventRedstone.getNewCurrent() > 0) != (!powered)) {
                        return true;
                    }
                    // CraftBukkit end
        """);
        source.insert("before BlockButtonAbstract/b(World, BlockPosition, IBlockData, Random)/call set", """
                            // CraftBukkit start
                            org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                            BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, 15, 0);
                            world.getServer().getPluginManager().callEvent(eventRedstone);

                            if (eventRedstone.getNewCurrent() > 0) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.9.4 {
            "before BlockButtonAbstract/e(IBlockData, World, BlockPosition)/if [1/3]",
            //?} else {
            /*"before BlockButtonAbstract/f(World, BlockPosition, IBlockData)/if [1/3]",
            *///?}
            """
                // CraftBukkit start - Call interact event when arrows turn on wooden buttons
                if (flag1 != flag && flag) {
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    boolean allowed = false;

                    // If all of the events are cancelled block the button press, else allow
                    for (Object object : list) {
                        if (object != null) {
                            EntityInteractEvent event = new EntityInteractEvent(((Entity) object).getBukkitEntity(), block);
                            world.getServer().getPluginManager().callEvent(event);

                            if (!event.isCancelled()) {
                                allowed = true;
                                break;
                            }
                        }
                    }

                    if (!allowed) {
                        return;
                    }
                }
                // CraftBukkit end

        """);
        source.insert(
            //? if >= 1.9.4 {
            "head BlockButtonAbstract/e(IBlockData, World, BlockPosition)/block [2/4]",
            //?} else {
            /*"head BlockButtonAbstract/f(World, BlockPosition, IBlockData)/block [2/4]",
            *///?}
            """
                    // CraftBukkit start
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, 0, 15);
                    world.getServer().getPluginManager().callEvent(eventRedstone);

                    if (eventRedstone.getNewCurrent() <= 0) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.9.4 {
            "head BlockButtonAbstract/e(IBlockData, World, BlockPosition)/block [3/4]",
            //?} else {
            /*"head BlockButtonAbstract/f(World, BlockPosition, IBlockData)/block [3/4]",
            *///?}
            """
                    // CraftBukkit start
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, 15, 0);
                    world.getServer().getPluginManager().callEvent(eventRedstone);

                    if (eventRedstone.getNewCurrent() > 0) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
