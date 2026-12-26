package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before import java.util.Map", """
        import com.destroystokyo.paper.event.block.TNTPrimeEvent; // Paper - TNTPrimeEvent
        """);
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.block.BlockBurnEvent;
        import org.bukkit.event.block.BlockFadeEvent;
        import org.bukkit.event.block.BlockSpreadEvent;
        // CraftBukkit end
        """);
        source.replace("head BlockFire/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)/block", "tail BlockFire/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)", """
                // CraftBukkit start
                if (!(generatoraccess instanceof WorldServer)) return this.canPlace(iblockdata, generatoraccess, blockposition) ? (IBlockData) this.a((IBlockAccess) generatoraccess, blockposition).set(BlockFire.AGE, iblockdata.get(BlockFire.AGE)) : Blocks.AIR.getBlockData(); // Paper - don't fire events in world generation
                if (!iblockdata.canPlace(generatoraccess, blockposition)) {
                    CraftBlockState blockState = CraftBlockState.getBlockState(generatoraccess, blockposition);
                    blockState.setData(Blocks.AIR.getBlockData());

                    BlockFadeEvent event = new BlockFadeEvent(blockState.getBlock(), blockState);
                    generatoraccess.getMinecraftWorld().getMinecraftServer().server.getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        return blockState.getHandle();
                    }
                }
                return this.a((IBlockAccess) generatoraccess, blockposition).set(BlockFire.AGE, iblockdata.get(BlockFire.AGE));
                // CraftBukkit end
        """);
        source.replace("BlockFire/a(IBlockAccess, BlockPosition)/call set", """
                            iblockdata1 = (IBlockData) iblockdata1.set(blockstateboolean, this.h(iblockaccess.getTypeIfLoaded(blockposition.shift(enumdirection)))); // Paper - prevent chunk loads
        """);
        source.replace("after BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/call canPlace", "tail BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/block [3/18]", """
                        fireExtinguished(worldserver, blockposition); // CraftBukkit - invalid place location
        """);
        source.replace("after BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/less_than", "tail BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/block [4/18]", """
                        fireExtinguished(worldserver, blockposition); // CraftBukkit - extinguished by rain
        """);
        source.replace("after BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/call d", "tail BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/block [9/18]", """
                                    fireExtinguished(worldserver, blockposition); // CraftBukkit
        """);
        source.replace("after BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/call h", "after BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/call a [6/16]", """
                                fireExtinguished(worldserver, blockposition); // CraftBukkit
        """);
        source.replace("before BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/call east", "after BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/call south", """
                        // CraftBukkit start - add source blockposition to burn calls
                        this.a(worldserver, blockposition.east(), 300 + k, random, i, blockposition);
                        this.a(worldserver, blockposition.west(), 300 + k, random, i, blockposition);
                        this.a(worldserver, blockposition.down(), 250 + k, random, i, blockposition);
                        this.a(worldserver, blockposition.up(), 250 + k, random, i, blockposition);
                        this.a(worldserver, blockposition.north(), 300 + k, random, i, blockposition);
                        this.a(worldserver, blockposition.south(), 300 + k, random, i, blockposition);
                        // CraftBukkit end
        """);
        source.insert("before BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/l1", """
                                        if (!worldserver.isLoaded(blockposition_mutableblockposition)) continue; // Paper
        """);
        source.replace("BlockFire/tick(IBlockData, WorldServer, BlockPosition, Random)/use j2", """
                                                // CraftBukkit start - Call to stop spread of fire
                                                if (worldserver.getType(blockposition_mutableblockposition).getBlock() != Blocks.FIRE) {
                                                    if (CraftEventFactory.callBlockIgniteEvent(worldserver, blockposition_mutableblockposition, blockposition).isCancelled()) {
                                                        continue;
                                                    }

                                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition_mutableblockposition, (IBlockData) this.a((IBlockAccess) worldserver, (BlockPosition) blockposition_mutableblockposition).set(BlockFire.AGE, j2), 3); // CraftBukkit
                                                }
                                                // CraftBukkit end
        """);
        source.replace("before BlockFire/a(World, BlockPosition, int, Random, int)", "after BlockFire/a(World, BlockPosition, int, Random, int)/k", """
            private void a(World world, BlockPosition blockposition, int i, Random random, int j, BlockPosition sourceposition) { // CraftBukkit add sourceposition
                // Paper start
                final IBlockData iblockdata = world.getTypeIfLoaded(blockposition);
                if (iblockdata == null) {
                    return;
                }
                int k = this.i(iblockdata);
                // Paper end
        """);
        source.replace("BlockFire/a(World, BlockPosition, int, Random, int)/iblockdata", """
                    //IBlockData iblockdata = world.getType(blockposition); // Paper

                    // CraftBukkit start
                    org.bukkit.block.Block theBlock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    org.bukkit.block.Block sourceBlock = world.getWorld().getBlockAt(sourceposition.getX(), sourceposition.getY(), sourceposition.getZ());

                    BlockBurnEvent event = new BlockBurnEvent(theBlock, sourceBlock);
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("BlockFire/a(World, BlockPosition, int, Random, int)/boolean_literal", """
                        if(iblockdata.getBlock() != Blocks.TNT) world.a(blockposition, false); // Paper - TNTPrimeEvent - We might be cancelling it below, move the setAir down
        """);
        source.insert("before BlockFire/a(World, BlockPosition, int, Random, int)/call a [3/3]", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);
                        if (!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.FIRE, null).callEvent()) {
                            return;
                        }
                        world.setAir(blockposition, false);
                        // Paper end
        """);
        source.replace("before BlockFire/canBurn(IBlockAccess, BlockPosition)/if", "after BlockFire/canBurn(IBlockAccess, BlockPosition)/call h", """
                    if (this.h(iblockaccess.getTypeIfLoaded(blockposition.shift(enumdirection)))) { // Paper - prevent chunk loads
        """);
        source.replace("before BlockFire/a(IWorldReader, BlockPosition)/iblockdata", "before BlockFire/a(IWorldReader, BlockPosition)/call r", """
                        // Paper start
                        IBlockData iblockdata = iworldreader.getTypeIfLoaded(blockposition.shift(enumdirection));
                        if (iblockdata == null) {
                            continue;
                        }
                        // Paper end
        """);
        source.replace("head BlockFire/h(IBlockData)", "tail BlockFire/h(IBlockData)", """
                return iblockdata != null && this.r(iblockdata) > 0; // Paper - iblockdata can be nullable if chunk is unloaded now
        """);
        source.replace("after BlockFire/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/call getBlock", "after BlockFire/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/conditional_or", """
                    // CraftBukkit - getType()
                    if (world.worldProvider.getDimensionManager().getType() != DimensionManager.OVERWORLD && world.worldProvider.getDimensionManager().getType() != DimensionManager.NETHER || !((BlockPortal) Blocks.NETHER_PORTAL).a((GeneratorAccess) world, blockposition)) {
        """);
        source.replace("after BlockFire/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/call canPlace", "after BlockFire/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/boolean_literal", """
                            fireExtinguished(world, blockposition); // CraftBukkit - fuel block broke
        """);
        source.insert("tail BlockFire", """

            // CraftBukkit start
            private void fireExtinguished(GeneratorAccess world, BlockPosition position) {
                if (!CraftEventFactory.callBlockFadeEvent(world, position, Blocks.AIR.getBlockData()).isCancelled()) {
                    world.a(position, false);
                }
            }
            // CraftBukkit end
        """);
    }
}
