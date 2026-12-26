package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenserRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        // CraftBukkit start
        import java.util.List;
        import org.bukkit.Location;
        import org.bukkit.TreeType;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.DummyGeneratorAccess;
        import org.bukkit.event.block.BlockDispenseEvent;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end
        """);
        source.replace("before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/if [1/17]", "after DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/access UP", """
                        // CraftBukkit start
                        World world = isourceblock.getWorld();
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
        """);
        source.replace("before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/int_literal [1/13]", "before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/return [1/15]", """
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

                        if (entitytypes != null) {
                            try { // Paper
                            entitytypes.a(isourceblock.getWorld(), itemstack, (EntityHuman) null, isourceblock.getBlockPosition().shift(enumdirection), enumdirection != EnumDirection.UP, false);
                            // Paper start
                            } catch (Exception ex){
                                MinecraftServer.LOGGER.warn("An exception occurred dispensing entity at {}[{}]", world.getWorld().getName(), isourceblock.getBlockPosition(), ex);
                            }
                            // Paper end
                        }

                        // itemstack.subtract(1); // Handled during event processing
                        // CraftBukkit end
        """);
        source.replace("DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/entityfireworks", """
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
                        EntityFireworks entityfireworks = new EntityFireworks(isourceblock.getWorld(), event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), itemstack1);
        """);
        source.replace("after DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/use entityfireworks", "before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/return [2/15]", """
                        // itemstack.subtract(1); // Handled during event processing
                        // CraftBukkit end
        """);
        source.replace("before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/new EntitySmallFireball", "before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/return [3/15]", """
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

                        EntitySmallFireball fireball = new EntitySmallFireball(world, d0, d1, d2, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ());
                        fireball.projectileSource = new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource((TileEntityDispenser) isourceblock.getTileEntity());

                        world.addEntity(fireball);
                        // itemstack.subtract(1); // Handled during event processing
                        // CraftBukkit end
        """);
        source.insert("before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/use MovingObjectPosition", """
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
        source.replace("DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/use Items", """
                            // CraftBukkit start - Handle stacked buckets
                            Item item = Items.BUCKET;
                            itemstack.subtract(1);
                            if (itemstack.isEmpty()) {
                                itemstack.setItem(Items.BUCKET);
                                itemstack.setCount(1);
                            } else if (((TileEntityDispenser) isourceblock.getTileEntity()).addItem(new ItemStack(item)) < 0) {
                                this.a.dispense(isourceblock, new ItemStack(item));
                            }
                            // CraftBukkit end
                            return itemstack;
        """);
        source.replace("DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/fluidtype", """
                            FluidType fluidtype = ((IFluidSource) block).removeFluid(DummyGeneratorAccess.INSTANCE, blockposition, iblockdata); // CraftBukkit
        """);
        source.insert("after DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/item", """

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
        source.insert("before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/assignment [1/9]", """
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
        source.replace("DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/call setTypeUpdate", """
                            // CraftBukkit start - Ignition by dispensing flint and steel
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, isourceblock.getBlockPosition()).isCancelled()) {
                                world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                            }
                            // CraftBukkit end
        """);
        source.insert("after DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/call e [7/10]", """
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
        source.insert("after DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/if [10/16]", """
                        // CraftBukkit start
                        world.captureTreeGeneration = false;
                        if (world.capturedBlockStates.size() > 0) {
                            TreeType treeType = BlockSapling.treeType;
                            BlockSapling.treeType = null;
                            Location location = new Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                            List<org.bukkit.block.BlockState> blocks = (List<org.bukkit.block.BlockState>) world.capturedBlockStates.clone();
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
        source.replace("DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/entitytntprimed", """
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
        source.replace("after DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/access locX", "before DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/return [12/15]", """
                        // itemstack.subtract(1); // CraftBukkit - handled above
        """);
        source.insert("after DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/call shift [7/8]", """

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
        source.insert("after DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/blockpumpkincarved", """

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
        source.insert("after DispenserRegistry/c()/use d", """
                        // CraftBukkit start - easier than fixing the decompile
                        DataConverterFlattenData.a(1440, "{Name:\\'minecraft:portal\\',Properties:{axis:\\'x\\'}}", new String[]{"{Name:\\'minecraft:portal\\',Properties:{axis:\\'x\\'}}"});

                        DataConverterMaterialId.ID_MAPPING.put(409, "minecraft:prismarine_shard");
                        DataConverterMaterialId.ID_MAPPING.put(410, "minecraft:prismarine_crystals");
                        DataConverterMaterialId.ID_MAPPING.put(411, "minecraft:rabbit");
                        DataConverterMaterialId.ID_MAPPING.put(412, "minecraft:cooked_rabbit");
                        DataConverterMaterialId.ID_MAPPING.put(413, "minecraft:rabbit_stew");
                        DataConverterMaterialId.ID_MAPPING.put(414, "minecraft:rabbit_foot");
                        DataConverterMaterialId.ID_MAPPING.put(415, "minecraft:rabbit_hide");
                        DataConverterMaterialId.ID_MAPPING.put(416, "minecraft:armor_stand");

                        DataConverterMaterialId.ID_MAPPING.put(423, "minecraft:mutton");
                        DataConverterMaterialId.ID_MAPPING.put(424, "minecraft:cooked_mutton");
                        DataConverterMaterialId.ID_MAPPING.put(425, "minecraft:banner");
                        DataConverterMaterialId.ID_MAPPING.put(426, "minecraft:end_crystal");
                        DataConverterMaterialId.ID_MAPPING.put(427, "minecraft:spruce_door");
                        DataConverterMaterialId.ID_MAPPING.put(428, "minecraft:birch_door");
                        DataConverterMaterialId.ID_MAPPING.put(429, "minecraft:jungle_door");
                        DataConverterMaterialId.ID_MAPPING.put(430, "minecraft:acacia_door");
                        DataConverterMaterialId.ID_MAPPING.put(431, "minecraft:dark_oak_door");
                        DataConverterMaterialId.ID_MAPPING.put(432, "minecraft:chorus_fruit");
                        DataConverterMaterialId.ID_MAPPING.put(433, "minecraft:chorus_fruit_popped");
                        DataConverterMaterialId.ID_MAPPING.put(434, "minecraft:beetroot");
                        DataConverterMaterialId.ID_MAPPING.put(435, "minecraft:beetroot_seeds");
                        DataConverterMaterialId.ID_MAPPING.put(436, "minecraft:beetroot_soup");
                        DataConverterMaterialId.ID_MAPPING.put(437, "minecraft:dragon_breath");
                        DataConverterMaterialId.ID_MAPPING.put(438, "minecraft:splash_potion");
                        DataConverterMaterialId.ID_MAPPING.put(439, "minecraft:spectral_arrow");
                        DataConverterMaterialId.ID_MAPPING.put(440, "minecraft:tipped_arrow");
                        DataConverterMaterialId.ID_MAPPING.put(441, "minecraft:lingering_potion");
                        DataConverterMaterialId.ID_MAPPING.put(442, "minecraft:shield");
                        DataConverterMaterialId.ID_MAPPING.put(443, "minecraft:elytra");
                        DataConverterMaterialId.ID_MAPPING.put(444, "minecraft:spruce_boat");
                        DataConverterMaterialId.ID_MAPPING.put(445, "minecraft:birch_boat");
                        DataConverterMaterialId.ID_MAPPING.put(446, "minecraft:jungle_boat");
                        DataConverterMaterialId.ID_MAPPING.put(447, "minecraft:acacia_boat");
                        DataConverterMaterialId.ID_MAPPING.put(448, "minecraft:dark_oak_boat");
                        DataConverterMaterialId.ID_MAPPING.put(449, "minecraft:totem_of_undying");
                        DataConverterMaterialId.ID_MAPPING.put(450, "minecraft:shulker_shell");
                        DataConverterMaterialId.ID_MAPPING.put(452, "minecraft:iron_nugget");
                        DataConverterMaterialId.ID_MAPPING.put(453, "minecraft:knowledge_book");

                        DataConverterSpawnEgg.ID_MAPPING[23] = "Arrow";
                        // CraftBukkit end
        """);
        source.insert("before DispenserRegistry/d/a(ISourceBlock, ItemStack)/call a", """
                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = isourceblock.getWorld().getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                        BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                        if (!BlockDispenser.eventFired) {
                            isourceblock.getWorld().getServer().getPluginManager().callEvent(event);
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
        source.replace("DispenserRegistry/a/a(ISourceBlock, ItemStack)/entityboat", """
                    // EntityBoat entityboat = new EntityBoat(world, d0, d1 + d3, d2);
                    // CraftBukkit start
                    ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                    CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                    BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(d0, d1 + d3, d2));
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

                    EntityBoat entityboat = new EntityBoat(world, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ());
                    // CraftBukkit end
        """);
        source.replace("after DispenserRegistry/a/a(ISourceBlock, ItemStack)/call l", "after DispenserRegistry/a/a(ISourceBlock, ItemStack)/int_literal", """
                    if (!world.addEntity(entityboat)) itemstack.add(1); // CraftBukkit
                    // itemstack.subtract(1); // CraftBukkit - handled during event processing
        """);
    }
}
