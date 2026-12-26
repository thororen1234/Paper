package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FluidTypeFlowing implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Entry", """
        // CraftBukkit start
        import org.bukkit.block.BlockFace;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.block.data.CraftBlockData;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.block.BlockFromToEvent;
        import org.bukkit.event.block.FluidLevelChangeEvent;
        // CraftBukkit end
        """);
        source.insert("after FluidTypeFlowing/a(GeneratorAccess, BlockPosition, Fluid)/call getFluid", """
                        // CraftBukkit start
                        org.bukkit.block.Block source = CraftBlock.at(generatoraccess, blockposition);
                        BlockFromToEvent event = new BlockFromToEvent(source, BlockFace.DOWN);
                        generatoraccess.getMinecraftWorld().getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("after FluidTypeFlowing/a(GeneratorAccess, BlockPosition, Fluid, IBlockData)/call shift", "after FluidTypeFlowing/a(GeneratorAccess, BlockPosition, Fluid, IBlockData)/iblockdata1", """
                        IBlockData iblockdata1 = generatoraccess.getTypeIfLoaded(blockposition1); // Paper
                        if (iblockdata1 == null) continue; // Paper
        """);
        source.insert("after FluidTypeFlowing/a(GeneratorAccess, BlockPosition, Fluid, IBlockData)/call getFluid", """
                            // CraftBukkit start
                            org.bukkit.block.Block source = CraftBlock.at(generatoraccess, blockposition);
                            BlockFromToEvent event = new BlockFromToEvent(source, org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(enumdirection));
                            generatoraccess.getMinecraftWorld().getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                continue;
                            }
                            // CraftBukkit end
        """);
        source.replace("after FluidTypeFlowing/a(IWorldReader, BlockPosition, IBlockData)/call shift", "before FluidTypeFlowing/a(IWorldReader, BlockPosition, IBlockData)/fluid", """
                    IBlockData iblockdata1 = iworldreader.getTypeIfLoaded(blockposition1); // Paper
                    if (iblockdata1 == null) continue; // Paper
        """);
        source.replace("before FluidTypeFlowing/a(IWorldReader, BlockPosition, int, EnumDirection, IBlockData, BlockPosition, Short2ObjectMap<Pair<IBlockData, Fluid>>, Short2BooleanMap)/pair", "after FluidTypeFlowing/a(IWorldReader, BlockPosition, int, EnumDirection, IBlockData, BlockPosition, Short2ObjectMap<Pair<IBlockData, Fluid>>, Short2BooleanMap)/iblockdata1 [1/2]", """
                        // Paper start - avoid loading chunks
                        Pair<IBlockData, Fluid> pair = short2objectmap.get(short0);
                        if (pair == null) {
                            IBlockData iblockdatax = iworldreader.getTypeIfLoaded(blockposition2);
                            if (iblockdatax == null) {
                                continue;
                            }
        """);
        //? if >= 1.15.2 {
        source.replace("before FluidTypeFlowing/a(IWorldReader, BlockPosition, int, EnumDirection, IBlockData, BlockPosition, Short2ObjectMap<Pair<IBlockData, Fluid>>, Short2BooleanMap)/call of", "after FluidTypeFlowing/a(IWorldReader, BlockPosition, int, EnumDirection, IBlockData, BlockPosition, Short2ObjectMap<Pair<IBlockData, Fluid>>, Short2BooleanMap)/pair", """
                            pair = Pair.of(iblockdatax, iblockdatax.getFluid());
                            short2objectmap.put(short0, pair);
                        }
                        // Paper end
        """);
        //?} else if >= 1.14.4 {
        /*source.replace("before FluidTypeFlowing/a(IWorldReader, BlockPosition, int, EnumDirection, IBlockData, BlockPosition, Short2ObjectMap<Pair<IBlockData, Fluid>>, Short2BooleanMap)/call p", "after FluidTypeFlowing/a(IWorldReader, BlockPosition, int, EnumDirection, IBlockData, BlockPosition, Short2ObjectMap<Pair<IBlockData, Fluid>>, Short2BooleanMap)/pair", """
                            pair = Pair.of(iblockdatax, iblockdatax.p());
                            short2objectmap.put(short0, pair);

                        }
                        // Paper end
        """);
        *///?} else {
        /*source.replace("before FluidTypeFlowing/a(IWorldReader, BlockPosition, int, EnumDirection, IBlockData, BlockPosition, Short2ObjectMap<Pair<IBlockData, Fluid>>, Short2BooleanMap)/call s", "after FluidTypeFlowing/a(IWorldReader, BlockPosition, int, EnumDirection, IBlockData, BlockPosition, Short2ObjectMap<Pair<IBlockData, Fluid>>, Short2BooleanMap)/pair", """
                            pair = Pair.of(iblockdatax, iblockdatax.s());
                            short2objectmap.put(short0, pair);

                        }
                        // Paper end

        """);
        *///?}
        source.replace("before FluidTypeFlowing/b(IWorldReader, BlockPosition, IBlockData)/pair", "after FluidTypeFlowing/b(IWorldReader, BlockPosition, IBlockData)/iblockdata1 [1/2]", """
                    // Paper start
                    Pair pair = (Pair) short2objectmap.get(short0);
                    if (pair == null) {
                        IBlockData iblockdatax = iworldreader.getTypeIfLoaded(blockposition1);
                        if (iblockdatax == null) continue;
        """);
        //? if >= 1.15.2 {
        source.replace("before FluidTypeFlowing/b(IWorldReader, BlockPosition, IBlockData)/call of", "after FluidTypeFlowing/b(IWorldReader, BlockPosition, IBlockData)/pair", """
                        pair = Pair.of(iblockdatax, iblockdatax.getFluid());
                        short2objectmap.put(short0, pair);
                    }
                    // Paper end
        """);
        source.replace("before FluidTypeFlowing/a(World, BlockPosition, Fluid)/access AIR", "before FluidTypeFlowing/a(World, BlockPosition, Fluid)/call equals",
        //?} else if >= 1.14.4 {
        /*source.replace("before FluidTypeFlowing/b(IWorldReader, BlockPosition, IBlockData)/call p", "after FluidTypeFlowing/b(IWorldReader, BlockPosition, IBlockData)/pair", """
                        pair = Pair.of(iblockdatax, iblockdatax.p());
                        short2objectmap.put(short0, pair);
                    }
                    // Paper end
        """);
        source.replace("before FluidTypeFlowing/a(World, BlockPosition, Fluid)/access AIR", "before FluidTypeFlowing/a(World, BlockPosition, Fluid)/call equals",
        *///?} else {
        /*source.replace("before FluidTypeFlowing/b(IWorldReader, BlockPosition, IBlockData)/call s", "after FluidTypeFlowing/b(IWorldReader, BlockPosition, IBlockData)/pair", """
                        pair = Pair.of(iblockdatax, iblockdatax.s());
                        short2objectmap.put(short0, pair);
                    }
                    // Paper end
        """);
        source.replace("before FluidTypeFlowing/a(World, BlockPosition, Fluid)/call getBlockData", "before FluidTypeFlowing/a(World, BlockPosition, Fluid)/call equals",
        *///?}
            """
                        // CraftBukkit start
                        FluidLevelChangeEvent event = CraftEventFactory.callFluidLevelChangeEvent(world, blockposition, Blocks.AIR.getBlockData());
                        if (event.isCancelled()) {
                            return;
                        }
                        world.setTypeAndData(blockposition, ((CraftBlockData) event.getNewData()).getState(), 3);
                        // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.14.4 {
            "after FluidTypeFlowing/a(World, BlockPosition, Fluid)/iblockdata", "before FluidTypeFlowing/a(World, BlockPosition, Fluid)/call getFluidTickList",
            //?} else {
            /*"after FluidTypeFlowing/a(World, BlockPosition, Fluid)/call i", "before FluidTypeFlowing/a(World, BlockPosition, Fluid)/call c",
            *///?}
            """
                        // CraftBukkit start
                        FluidLevelChangeEvent event = CraftEventFactory.callFluidLevelChangeEvent(world, blockposition, iblockdata);
                        if (event.isCancelled()) {
                            return;
                        }
                        world.setTypeAndData(blockposition, ((CraftBlockData) event.getNewData()).getState(), 2);
                        // CraftBukkit end
        """);
    }
}
