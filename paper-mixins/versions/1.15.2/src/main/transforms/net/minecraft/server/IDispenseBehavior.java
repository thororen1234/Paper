package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.TreeType;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.DummyGeneratorAccess;
        import org.bukkit.event.block.BlockDispenseEvent;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end
        """);
        source.replace("IDispenseBehavior/c()/anonymous/a(World, IPosition, ItemStack)/entityegg", """
                        return (IProjectile) SystemUtils.a((new EntityEgg(world, iposition.getX(), iposition.getY(), iposition.getZ())), (entityegg) -> { // CraftBukkit - decompile error
        """);
        source.replace("IDispenseBehavior/c()/anonymous/a(World, IPosition, ItemStack)/entitysnowball", """
                        return (IProjectile) SystemUtils.a((new EntitySnowball(world, iposition.getX(), iposition.getY(), iposition.getZ())), (entitysnowball) -> { // CraftBukkit - decompile error
        """);
        source.replace("IDispenseBehavior/c()/anonymous/a(World, IPosition, ItemStack)/entitythrownexpbottle", """
                        return (IProjectile) SystemUtils.a((new EntityThrownExpBottle(world, iposition.getX(), iposition.getY(), iposition.getZ())), (entitythrownexpbottle) -> { // CraftBukkit - decompile error
        """);
        source.replace("head IDispenseBehavior/c()/anonymous/dispense(ISourceBlock, ItemStack)/anonymous/a(World, IPosition, ItemStack)/block [1/4]", "head IDispenseBehavior/c()/anonymous/dispense(ISourceBlock, ItemStack)/anonymous/a(World, IPosition, ItemStack)/block [2/4]", """
                                return (IProjectile) SystemUtils.a((new EntityPotion(world, iposition.getX(), iposition.getY(), iposition.getZ())), (entitypotion) -> { // CraftBukkit - decompile error
        """);
        source.replace("head IDispenseBehavior/c()/anonymous/dispense(ISourceBlock, ItemStack)/anonymous/a(World, IPosition, ItemStack)/block [3/4]", "head IDispenseBehavior/c()/anonymous/dispense(ISourceBlock, ItemStack)/anonymous/a(World, IPosition, ItemStack)/block [4/4]", """
                                return (IProjectile) SystemUtils.a((new EntityPotion(world, iposition.getX(), iposition.getY(), iposition.getZ())), (entitypotion) -> { // CraftBukkit - decompile error
        """);
        source.insert("before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/not_equal_to", """
                        // CraftBukkit start
                        World world = isourceblock.getWorld();
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            itemstack.add(1);
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            itemstack.add(1);
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        try { // Paper
        """);
        source.replace("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/not_equal_to", "before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/return [1/20]", """
                            // Paper start
                        } catch (Exception ex){
                            MinecraftServer.LOGGER.warn("An exception occurred dispensing entity at {}[{}]", world.getWorld().getName(), isourceblock.getBlockPosition(), ex);
                        }
                        // Paper end

                        // itemstack.subtract(1); // Handled during event processing
                        // CraftBukkit end
        """);
        source.insert("before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/entityarmorstand", """

                        // CraftBukkit start
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            itemstack.add(1);
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            itemstack.add(1);
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end

        """);
        source.replace("before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/int_literal [2/20]", "before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/return [2/20]", """
                        // itemstack.subtract(1); // CraftBukkit - Handled during event processing
        """);
        source.replace("IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/entityfireworks", """
                        // CraftBukkit start
                        World world = isourceblock.getWorld();
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(d0, d1, d2));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            itemstack.add(1);
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            itemstack.add(1);
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        itemstack1 = CraftItemStack.asNMSCopy(event.getItem());
                        EntityFireworks entityfireworks = new EntityFireworks(isourceblock.getWorld(), itemstack1, d3, d4, d5, true); // Paper - GH-2871 - fix last firework in stack having no effects when dispensed
        """);
        source.replace("before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/int_literal [3/20]", "before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/return [3/20]", """
                        // itemstack.subtract(1); // Handled during event processing
                        // CraftBukkit end
        """);
        source.replace("before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/lambda_expression", "before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/return [4/20]", """
                        // CraftBukkit start
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(d3, d4, d5));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            itemstack.add(1);
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            itemstack.add(1);
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        EntitySmallFireball entitysmallfireball = new EntitySmallFireball(world, d0, d1, d2, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ());
                        entitysmallfireball.b(itemstack1);
                        entitysmallfireball.projectileSource = new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource((TileEntityDispenser) isourceblock.getTileEntity());

                        world.addEntity(entitysmallfireball);
                        // itemstack.subtract(1); // Handled during event processing
                        // CraftBukkit end
        """);
        source.insert("before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/use MovingObjectPositionBlock", """
                        // CraftBukkit start
                        int x = blockposition.getX();
                        int y = blockposition.getY();
                        int z = blockposition.getZ();
                        IBlockData iblockdata = world.getType(blockposition);
                        Material material = iblockdata.getMaterial();
                        if (world.isEmpty(blockposition) || !material.isBuildable() || material.isReplaceable() || ((iblockdata.getBlock() instanceof IFluidContainer) && ((IFluidContainer) iblockdata.getBlock()).canPlace(world, blockposition, iblockdata, itembucket.fluidType))) {
                            org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                            CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                            BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(x, y, z));
                            if (!BlockDispenser.eventFired) {
                                world.getServer().getPluginManager().callEvent(event);
                            }

                            if (event.isCancelled()) {
                                return itemstack;
                            }

                            if (!event.getItem().equals(craftItem)) {
                                // Chain to handler for new item
                                ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                                IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                                if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                    idispensebehavior.dispense(isourceblock, eventStack);
                                    return itemstack;
                                }
                            }

                            itembucket = (ItemBucket) CraftItemStack.asNMSCopy(event.getItem()).getItem();
                        }
                        // CraftBukkit end

        """);
        source.replace("IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/access BUCKET", """
                            // CraftBukkit start - Handle stacked buckets
                            Item item = Items.BUCKET;
                            itemstack.subtract(1);
                            if (itemstack.isEmpty()) {
                                itemstack.setItem(Items.BUCKET);
                                itemstack.setCount(1);
                            } else if (((TileEntityDispenser) isourceblock.getTileEntity()).addItem(new ItemStack(item)) < 0) {
                                this.b.dispense(isourceblock, new ItemStack(item));
                            }
                            // CraftBukkit end
                            return itemstack;
        """);
        source.replace("IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/fluidtype", """
                            FluidType fluidtype = ((IFluidSource) block).removeFluid(DummyGeneratorAccess.INSTANCE, blockposition, iblockdata); // CraftBukkit
        """);
        source.insert("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/item", """

                                // CraftBukkit start
                                org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                                CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                                BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                                if (!BlockDispenser.eventFired) {
                                    world.getServer().getPluginManager().callEvent(event);
                                }

                                if (event.isCancelled()) {
                                    return itemstack;
                                }

                                if (!event.getItem().equals(craftItem)) {
                                    // Chain to handler for new item
                                    ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                                    IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                                    if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                        idispensebehavior.dispense(isourceblock, eventStack);
                                        return itemstack;
                                    }
                                }

                                fluidtype = ((IFluidSource) block).removeFluid(world, blockposition, iblockdata); // From above
                                // CraftBukkit end
        """);
        source.insert("before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/assignment [2/16]", """
                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                        BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end

        """);
        source.replace("IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/access FIRE", """
                            // CraftBukkit start - Ignition by dispensing flint and steel
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, isourceblock.getBlockPosition()).isCancelled()) {
                                world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                            }
                            // CraftBukkit end
        """);
        source.insert("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/call get [8/15]", """
                        // CraftBukkit start
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        world.captureTreeGeneration = true;
                        // CraftBukkit end
        """);
        source.insert("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/if [8/20]", """
                        // CraftBukkit start
                        world.captureTreeGeneration = false;
                        if (world.capturedBlockStates.size() > 0) {
                            TreeType treeType = BlockSapling.treeType;
                            BlockSapling.treeType = null;
                            Location location = new Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                            List<org.bukkit.block.BlockState> blocks = new java.util.ArrayList<>(world.capturedBlockStates.values());
                            world.capturedBlockStates.clear();
                            StructureGrowEvent structureEvent = null;
                            if (treeType != null) {
                                structureEvent = new StructureGrowEvent(location, treeType, false, null, blocks);
                                org.bukkit.Bukkit.getPluginManager().callEvent(structureEvent);
                            }
                            if (structureEvent == null || !structureEvent.isCancelled()) {
                                for (org.bukkit.block.BlockState blockstate : blocks) {
                                    blockstate.update(true);
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/entitytntprimed", """
                        // EntityTNTPrimed entitytntprimed = new EntityTNTPrimed(world, (double) blockposition.getX() + 0.5D, (double) blockposition.getY(), (double) blockposition.getZ() + 0.5D, (EntityLiving) null);

                        // CraftBukkit start
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector((double) blockposition.getX() + 0.5D, (double) blockposition.getY(), (double) blockposition.getZ() + 0.5D));
                        if (!BlockDispenser.eventFired) {
                           world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            itemstack.add(1);
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            itemstack.add(1);
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        EntityTNTPrimed entitytntprimed = new EntityTNTPrimed(world, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), (EntityLiving) null);
                        // CraftBukkit end
        """);
        source.replace("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/call locX", "before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/return [13/20]", """
                        // itemstack.subtract(1); // CraftBukkit - handled above
        """);
        source.insert("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/call shift [8/11]", """

                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                        BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/blockpumpkincarved", """

                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                        BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/if [16/24]", """
                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                        BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end

        """);
        source.insert("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/world [11/11]", """
                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                        BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.dispense(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after IDispenseBehavior/c()/anonymous/a(ISourceBlock, ItemStack)/call isBaby", """
                                    // CraftBukkit start
                                    if (CraftEventFactory.callBlockShearEntityEvent(entitysheep, bukkitBlock, craftItem).isCancelled()) {
                                        continue;
                                    }
                                    // CraftBukkit end
        """);
    }
}
