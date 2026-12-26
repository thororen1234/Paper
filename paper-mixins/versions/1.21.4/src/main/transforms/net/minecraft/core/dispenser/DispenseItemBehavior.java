package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/try", """
                        // CraftBukkit start
                        ServerLevel serverLevel = blockSource.level();
                        ItemStack singleItemStack = item.copyWithCount(1); // Paper - shrink below and single item in event
                        org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, blockSource.pos());
                        org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(singleItemStack);

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!DispenserBlock.eventFired) {
                            serverLevel.getCraftServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            // item.grow(1); // Paper - shrink below
                            return item;
                        }

                        boolean shrink = true; // Paper
                        if (!event.getItem().equals(craftItem)) {
                            shrink = false; // Paper - shrink below
                            // Chain to handler for new item
                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                dispenseBehavior.dispense(blockSource, eventStack);
                                return item;
                            }
                            // Paper start - track changed items in the dispense event
                            singleItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem()); // unwrap is safe because the stack won't be modified
                            type = ((SpawnEggItem) singleItemStack.getItem()).getType(serverLevel.registryAccess(), singleItemStack);
                            // Paper end - track changed item from dispense event
                        }
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access UP", """
                                blockSource.level(), singleItemStack, null, blockSource.pos().relative(direction), EntitySpawnReason.DISPENSER, direction != Direction.UP, false // Paper - track changed item in dispense event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use item [3/51]", """
                        if (shrink) item.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/consumer", """
                            // CraftBukkit start
                            ItemStack singleItemStack = item.copyWithCount(1); // Paper - shrink below and single item in event
                            org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, blockSource.pos());
                            org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(singleItemStack);

                            org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                            if (!DispenserBlock.eventFired) {
                                serverLevel.getCraftServer().getPluginManager().callEvent(event);
                            }

                            if (event.isCancelled()) {
                                // item.grow(1); // Paper - shrink below
                                return item;
                            }

                            boolean shrink = true; // Paper
                            if (!event.getItem().equals(craftItem)) {
                                shrink = false; // Paper - shrink below
                                // Chain to handler for new item
                                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                    dispenseBehavior.dispense(blockSource, eventStack);
                                    return item;
                                }
                            }
                            // CraftBukkit end
                            final ItemStack newStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem()); // Paper - use event itemstack (unwrap is fine here because the stack won't be modified)
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/armorStand1", """
                                armorStand1 -> armorStand1.setYRot(direction.toYRot()), serverLevel, newStack, null // Paper - track changed items in the dispense event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use armorStand", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [5/63]", """
                                if (shrink) item.shrink(1); // Paper - actually handle here
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call split", """
                                // CraftBukkit start
                                ItemStack singleItemStack = item.copyWithCount(1); // Paper - shrink below and single item in event
                                ServerLevel world = blockSource.level();
                                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, blockSource.pos());
                                org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(singleItemStack);

                                org.bukkit.event.block.BlockDispenseArmorEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), entitiesOfClass.get(0).getBukkitLivingEntity());
                                if (!DispenserBlock.eventFired) {
                                    world.getCraftServer().getPluginManager().callEvent(event);
                                }

                                if (event.isCancelled()) {
                                    // item.grow(1); // Paper - shrink below
                                    return item;
                                }

                                boolean shrink = true; // Paper
                                if (!event.getItem().equals(craftItem)) {
                                    shrink = false; // Paper - shrink below
                                    // Chain to handler for new item
                                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                    DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) { // Paper - fix possible StackOverflowError
                                        dispenseBehavior.dispense(blockSource, eventStack);
                                        return item;
                                    }
                                }
                                ((Saddleable) entitiesOfClass.get(0)).equipSaddle(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()), SoundSource.BLOCKS); // Paper - track changed items in dispense event
                                // CraftBukkit end
                                if (shrink) item.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call set", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use item [12/51]", """
                                if (abstractChestedHorse.isTamed()/* && abstractChestedHorse.getSlot(499).set(item)*/) {
                                    ItemStack singleCopy = item.copyWithCount(1); // Paper - shrink below
                                    ServerLevel world = blockSource.level();
                                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, blockSource.pos());
                                    org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(singleCopy);
                                    org.bukkit.event.block.BlockDispenseArmorEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), abstractChestedHorse.getBukkitLivingEntity());
                                    if (!DispenserBlock.eventFired) {
                                        world.getCraftServer().getPluginManager().callEvent(event);
                                    }

                                    if (event.isCancelled()) {
                                        // stack.grow(1); // Paper - shrink below (this was actually missing and should be here, added it commented out to be consistent)
                                        return item;
                                    }

                                    boolean shrink = true; // Paper
                                    if (!event.getItem().equals(craftItem)) {
                                        shrink = false; // Paper - shrink below
                                        // Chain to handler for new item
                                        ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                        DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                        if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) { // Paper - fix possible StackOverflowError
                                            dispenseBehavior.dispense(blockSource, eventStack);
                                            return item;
                                        }
                                    }
                                    abstractChestedHorse.getSlot(499).set(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()));
                                    // CraftBukkit end

                                    if (shrink) item.shrink(1); // Paper - actually handle here
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call emptyContents", """
                        // CraftBukkit start
                        int x = blockPos.getX();
                        int y = blockPos.getY();
                        int z = blockPos.getZ();
                        BlockState iblockdata = level.getBlockState(blockPos);
                        ItemStack dispensedItem = item; // Paper - track changed item from the dispense event
                        // Paper start - correctly check if the bucket place will succeed
                        /* Taken from SolidBucketItem#emptyContents */
                        boolean willEmptyContentsSolidBucketItem = dispensibleContainerItem instanceof net.minecraft.world.item.SolidBucketItem && level.isInWorldBounds(blockPos) && iblockdata.isAir();
                        /* Taken from BucketItem#emptyContents */
                        boolean willEmptyBucketItem = dispensibleContainerItem instanceof final net.minecraft.world.item.BucketItem bucketItem && bucketItem.content instanceof net.minecraft.world.level.material.FlowingFluid && (iblockdata.isAir() || iblockdata.canBeReplaced(bucketItem.content) || (iblockdata.getBlock() instanceof net.minecraft.world.level.block.LiquidBlockContainer liquidBlockContainer && liquidBlockContainer.canPlaceLiquid(null, level, blockPos, iblockdata, bucketItem.content)));
                        if (willEmptyContentsSolidBucketItem || willEmptyBucketItem) {
                        // Paper end - correctly check if the bucket place will succeed
                            org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockSource.pos());
                            org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item.copyWithCount(1)); // Paper - single item in event

                            org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(x, y, z));
                            if (!DispenserBlock.eventFired) {
                                level.getCraftServer().getPluginManager().callEvent(event);
                            }

                            if (event.isCancelled()) {
                                return item;
                            }

                            if (!event.getItem().equals(craftItem)) {
                                // Chain to handler for new item
                                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                    dispenseBehavior.dispense(blockSource, eventStack);
                                    return item;
                                }
                            }

                            // Paper start - track changed item from dispense event
                            dispensedItem = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem()); // unwrap is safe here as the stack isn't mutated
                            dispensibleContainerItem = (DispensibleContainerItem) dispensedItem.getItem();
                            // Paper end - track changed item from dispense event
                        }
                        // CraftBukkit end

        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call checkExtraContent", """
                            dispensibleContainerItem.checkExtraContent(null, level, dispensedItem, blockPos); // Paper - track changed item from dispense event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemStack", """
                            ItemStack itemStack = bucketPickup.pickupBlock(null, org.bukkit.craftbukkit.util.DummyGeneratorAccess.INSTANCE, blockPos, blockState); // CraftBukkit
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use item1", """
                                // CraftBukkit start
                                org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(levelAccessor, blockSource.pos());
                                org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item.copyWithCount(1)); // Paper - single item in event

                                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(blockPos));
                                if (!DispenserBlock.eventFired) {
                                    levelAccessor.getMinecraftWorld().getCraftServer().getPluginManager().callEvent(event);
                                }

                                if (event.isCancelled()) {
                                    return item;
                                }

                                if (!event.getItem().equals(craftItem)) {
                                    // Chain to handler for new item
                                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                    DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                        dispenseBehavior.dispense(blockSource, eventStack);
                                        return item;
                                    }
                                }

                                itemStack = bucketPickup.pickupBlock(null, levelAccessor, blockPos, blockState); // From above
                                // CraftBukkit end
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use this [6/27]", """
                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, blockSource.pos());
                        org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item); // Paper - ignore stack size on damageable items

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!DispenserBlock.eventFired) {
                            serverLevel.getCraftServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return item;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                dispenseBehavior.dispense(blockSource, eventStack);
                                return item;
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call getState", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call canLight", """
                            // CraftBukkit start - Ignition by dispensing flint and steel
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(serverLevel, blockPos, blockSource.pos()).isCancelled()) {
                                serverLevel.setBlockAndUpdate(blockPos, BaseFireBlock.getState(serverLevel, blockPos));
                                serverLevel.gameEvent(null, GameEvent.BLOCK_PLACE, blockPos);
                            }
                            // CraftBukkit end
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access BLOCK_CHANGE", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call explode", """
                        } else if (blockState.getBlock() instanceof TntBlock && org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(serverLevel, blockPos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.DISPENSER, null, blockSource.pos())) { // CraftBukkit - TNTPrimeEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call growCrop", """
                        // CraftBukkit start
                        org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockSource.pos());
                        org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item.copyWithCount(1)); // Paper - single item in event

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                        if (!DispenserBlock.eventFired) {
                            level.getCraftServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return item;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                dispenseBehavior.dispense(blockSource, eventStack);
                                return item;
                            }
                        }

                        level.captureTreeGeneration = true;
                        // CraftBukkit end
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [9/22]", """
                        // CraftBukkit start
                        level.captureTreeGeneration = false;
                        if (level.capturedBlockStates.size() > 0) {
                            org.bukkit.TreeType treeType = net.minecraft.world.level.block.SaplingBlock.treeType;
                            net.minecraft.world.level.block.SaplingBlock.treeType = null;
                            org.bukkit.Location location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(blockPos, level.getWorld());
                            List<org.bukkit.block.BlockState> blocks = new java.util.ArrayList<>(level.capturedBlockStates.values());
                            level.capturedBlockStates.clear();
                            org.bukkit.event.world.StructureGrowEvent structureEvent = null;
                            if (treeType != null) {
                                structureEvent = new org.bukkit.event.world.StructureGrowEvent(location, treeType, false, null, blocks);
                                org.bukkit.Bukkit.getPluginManager().callEvent(structureEvent);
                            }

                            org.bukkit.event.block.BlockFertilizeEvent fertilizeEvent = new org.bukkit.event.block.BlockFertilizeEvent(location.getBlock(), null, blocks);
                            fertilizeEvent.setCancelled(structureEvent != null && structureEvent.isCancelled());
                            org.bukkit.Bukkit.getPluginManager().callEvent(fertilizeEvent);

                            if (!fertilizeEvent.isCancelled()) {
                                for (org.bukkit.block.BlockState blockstate : blocks) {
                                    blockstate.update(true);
                                    blockSource.level().checkCapturedTreeStateForObserverNotify(blockPos, (org.bukkit.craftbukkit.block.CraftBlockState) blockstate); // Paper - notify observers even if grow failed
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/primedTnt", """
                        // CraftBukkit start
                        ItemStack singleItemStack = item.copyWithCount(1); // Paper - shrink at end and single item in event
                        org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockSource.pos());
                        org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(singleItemStack);

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector((double) blockPos.getX() + 0.5D, (double) blockPos.getY(), (double) blockPos.getZ() + 0.5D));
                        if (!DispenserBlock.eventFired) {
                            level.getCraftServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            // item.grow(1); // Paper - shrink below
                            return item;
                        }

                        boolean shrink = true; // Paper
                        if (!event.getItem().equals(craftItem)) {
                            shrink = false; // Paper - shrink below
                            // Chain to handler for new item
                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                dispenseBehavior.dispense(blockSource, eventStack);
                                return item;
                            }
                        }

                        PrimedTnt primedTnt = new PrimedTnt(level, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), null);
                        // CraftBukkit end
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use item [26/51]", """
                        if (shrink) item.shrink(1); // Paper - actually handle here
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call canSpawnMob", """
                            // CraftBukkit start
                            org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockSource.pos());
                            org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item.copyWithCount(1)); // Paper - single item in event

                            org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(blockPos));
                            if (!DispenserBlock.eventFired) {
                                level.getCraftServer().getPluginManager().callEvent(event);
                            }

                            if (event.isCancelled()) {
                                return item;
                            }

                            if (!event.getItem().equals(craftItem)) {
                                // Chain to handler for new item
                                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                    dispenseBehavior.dispense(blockSource, eventStack);
                                    return item;
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [34/63]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [34/63]", """
                                this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(blockSource, item, this)); // Paper - fix possible StackOverflowError
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call canSpawnGolem", """
                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockSource.pos());
                        org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item.copyWithCount(1)); // Paper - single item in event

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(blockPos));
                        if (!DispenserBlock.eventFired) {
                            level.getCraftServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            return item;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                dispenseBehavior.dispense(blockSource, eventStack);
                                return item;
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [38/63]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [38/63]", """
                            this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(blockSource, item, this)); // Paper - fix possible StackOverflowError
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [17/26]", """
                            // CraftBukkit start
                            org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, blockSource.pos());
                            org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item.copyWithCount(1)); // Paper - only single item in event

                            org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(blockPos));
                            if (!DispenserBlock.eventFired) {
                                serverLevel.getCraftServer().getPluginManager().callEvent(event);
                            }

                            if (event.isCancelled()) {
                                return item;
                            }

                            if (!event.getItem().equals(craftItem)) {
                                // Chain to handler for new item
                                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                    dispenseBehavior.dispense(blockSource, eventStack);
                                    return item;
                                }
                            }
                            // CraftBukkit end
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call charge", """
                                // Paper start - Call missing BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                                if (result != null) {
                                    this.setSuccess(false);
                                    return result;
                                }
                                // Paper end - Call missing BlockDispenseEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/armadillo", """
                            // CraftBukkit start
                            org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, blockSource.pos());
                            org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item); // Paper - ignore stack size on damageable items

                            org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), entitiesOfClass.get(0).getBukkitLivingEntity());
                            if (!DispenserBlock.eventFired) {
                                serverLevel.getCraftServer().getPluginManager().callEvent(event);
                            }

                            if (event.isCancelled()) {
                                return item;
                            }

                            if (!event.getItem().equals(craftItem)) {
                                // Chain to handler for new item
                                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) { // Paper - fix possible StackOverflowError
                                    dispenseBehavior.dispense(blockSource, eventStack);
                                    return item;
                                }
                            }
                            // CraftBukkit end
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call isPresent", """
                            // Paper start - Call missing BlockDispenseEvent
                            ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                            if (result != null) {
                                this.setSuccess(false);
                                return result;
                            }
                            // Paper end - Call missing BlockDispenseEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [26/26]", """
                                    // Paper start - Call missing BlockDispenseEvent
                                    ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos1, item, this);
                                    if (result != null) {
                                        return result;
                                    }
                                    // Paper end - Call missing BlockDispenseEvent
        """);
    }
}
