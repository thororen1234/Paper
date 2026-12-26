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
        import org.bukkit.event.block.BlockDispenseEvent;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end
        """);
        source.replace("head DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/anonymous [1/2]", "head DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/anonymous/a(World, IPosition, ItemStack) [1/2]", """
                            protected IProjectile a(World world, IPosition iposition, ItemStack itemstack1) { // CraftBukkit - decompile issue
        """);
        source.replace("head DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/anonymous [2/2]", "head DispenserRegistry/b()/anonymous/a(ISourceBlock, ItemStack)/anonymous/a(World, IPosition, ItemStack) [2/2]", """
                            protected IProjectile a(World world, IPosition iposition, ItemStack itemstack1) { // CraftBukkit - decompile issue
        """);
        source.replace("DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/entity", """
                        // Entity entity = ItemMonsterEgg.a(isourceblock.getWorld(), ItemMonsterEgg.h(itemstack), d0, d1, d2);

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
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        itemstack1 = CraftItemStack.asNMSCopy(event.getItem());

                        Entity entity = ItemMonsterEgg.spawnCreature(isourceblock.getWorld(), ItemMonsterEgg.h(itemstack), event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DISPENSE_EGG);
        """);
        source.replace("after DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/call a [2/10]", "before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/return [1/13]", """
                        // itemstack.subtract(1);// Handled during event processing
                        // CraftBukkit end
        """);
        source.replace("DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/entityfireworks", """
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
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        itemstack1 = CraftItemStack.asNMSCopy(event.getItem());
                        EntityFireworks entityfireworks = new EntityFireworks(isourceblock.getWorld(), event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), itemstack1);
        """);
        source.replace("after DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/use entityfireworks", "before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/return [2/13]", """
                        // itemstack.subtract(1); // Handled during event processing
                        // CraftBukkit end
        """);
        source.replace("before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/new EntitySmallFireball", "before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/return [3/13]", """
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
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        EntitySmallFireball fireball = new EntitySmallFireball(world, d0, d1, d2, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ());
                        fireball.projectileSource = new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource((TileEntityDispenser) isourceblock.getTileEntity());

                        world.addEntity(fireball);
                        // itemstack.subtract(1); // Handled during event processing
                        // CraftBukkit end
        """);
        source.replace("DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/conditional_expression", """
                        // CraftBukkit start
                        World world = isourceblock.getWorld();
                        int x = blockposition.getX();
                        int y = blockposition.getY();
                        int z = blockposition.getZ();
                        if (world.isEmpty(blockposition) || !world.getType(blockposition).getMaterial().isBuildable()) {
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
                                    idispensebehavior.a(isourceblock, eventStack);
                                    return itemstack;
                                }
                            }

                            itembucket = (ItemBucket) CraftItemStack.asNMSCopy(event.getItem()).getItem();
                        }
                        // CraftBukkit end

                        if (itembucket.a((EntityHuman) null, isourceblock.getWorld(), blockposition)) {
                            // CraftBukkit start - Handle stacked buckets
                            Item item = Items.BUCKET;
                            itemstack.subtract(1);
                            if (itemstack.isEmpty()) {
                                itemstack.setItem(Items.BUCKET);
                                itemstack.setCount(1);
                            } else if (((TileEntityDispenser) isourceblock.getTileEntity()).addItem(new ItemStack(item)) < 0) {
                                this.b.a(isourceblock, new ItemStack(item));
                            }
                            // CraftBukkit end
                            return itemstack;
                        } else {
                            return this.b.a(isourceblock, itemstack);
                        }
        """);
        source.insert("before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/call setAir [1/2]", """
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
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end

        """);
        source.insert("before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/assignment [3/12]", """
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
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end

        """);
        source.replace("before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/call setTypeUpdate", "after DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/call setCount", """
                            // CraftBukkit start - Ignition by dispensing flint and steel
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ()).isCancelled()) {
                                world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                                if (itemstack.isDamaged(1, world.random)) {
                                    itemstack.setCount(0);
                                }
        """);
        source.insert("after DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/if [7/22]", """
                            // CraftBukkit end
        """);
        source.insert("before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/use ItemDye", """
                            // CraftBukkit start
                            org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                            CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack); // Spigot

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
                                    idispensebehavior.a(isourceblock, eventStack);
                                    return itemstack;
                                }
                            }

                            world.captureTreeGeneration = true;
                            // CraftBukkit end

        """);
        source.insert("after DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/if [10/22]", """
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
        source.replace("DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/entitytntprimed", """
                        // EntityTNTPrimed entitytntprimed = new EntityTNTPrimed(world, (double) blockposition.getX() + 0.5D, (double) blockposition.getY(), (double) blockposition.getZ() + 0.5D, (EntityLiving) null);

                        // CraftBukkit start
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        // Paper start - Old TNT cannon behaviors
                        double y = blockposition.getY();
                        if (!world.paperConfig.oldCannonBehaviors) y += 0.5;
                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector((double) blockposition.getX() + 0.5D, y, (double) blockposition.getZ() + 0.5D));
                        // Paper end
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
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        EntityTNTPrimed entitytntprimed = new EntityTNTPrimed(world, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), (EntityLiving) null);
                        // CraftBukkit end
        """);
        source.replace("after DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/access gV", "before DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/return [11/13]", """
                        // itemstack.subtract(1); // CraftBukkit - handled above
        """);
        source.insert("after DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/blockskull", """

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
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/blockpumpkin", """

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
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before DispenserRegistry/c/b(ISourceBlock, ItemStack)/assignment", """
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
                            idispensebehavior.a(isourceblock, eventStack);
                            return itemstack;
                        }
                    }
                    // CraftBukkit end

        """);
        source.replace("DispenserRegistry/a/b(ISourceBlock, ItemStack)/entityboat", """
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
                            idispensebehavior.a(isourceblock, eventStack);
                            return itemstack;
                        }
                    }

                    EntityBoat entityboat = new EntityBoat(world, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ());
                    // CraftBukkit end
        """);
        source.replace("after DispenserRegistry/a/b(ISourceBlock, ItemStack)/call l", "after DispenserRegistry/a/b(ISourceBlock, ItemStack)/int_literal", """
                    if (!world.addEntity(entityboat)) itemstack.add(1); // CraftBukkit
                    // itemstack.subtract(1); // CraftBukkit - handled during event processing
        """);
    }
}
