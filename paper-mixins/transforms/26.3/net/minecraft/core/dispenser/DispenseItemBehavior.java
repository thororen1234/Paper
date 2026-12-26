package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call appendDefaultStackConfig", """
                            // CraftBukkit start
                            ItemStack singleItemStack = dispensed.copyWithCount(1);
                            org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, source.pos());
                            org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                            org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                            serverLevel.getCraftServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return dispensed;
                            }

                            boolean shrink = true;
                            if (!event.getItem().equals(craftItem)) {
                                shrink = false;
                                // Chain to handler for new item
                                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                                if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                    dispenseBehavior.dispense(source, eventStack);
                                    return dispensed;
                                }
                            }
                            // CraftBukkit end

                            final ItemStack newStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem()); // Paper - use event itemstack (unwrap is fine here because the stack won't be modified)
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call toYRot", """
                                armorStandx -> armorStandx.setYRot(direction.toYRot()), serverLevel, newStack, null // Paper - track changed items in the dispense event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call shrink [1/7]", """
                                if (shrink) dispensed.shrink(1); // Paper
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call set", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call shrink [2/7]", """
                                    // CraftBukkit start
                                    if (slot != null/* && slot.set(dispensed)*/) {
                                        ItemStack singleCopy = dispensed.copyWithCount(1);
                                        org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(source.level(), source.pos());
                                        org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleCopy);
                                        org.bukkit.event.block.BlockDispenseArmorEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), abstractChestedHorse.getBukkitEntity());

                                        if (!event.callEvent()) {
                                            this.setSuccess(false);
                                            return dispensed;
                                        }

                                        boolean shrink = true;
                                        if (!event.getItem().equals(craftItem)) {
                                            shrink = false;
                                            // Chain to handler for new item
                                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                                dispenseBehavior.dispense(source, eventStack);
                                                return dispensed;
                                            }
                                        }
                                        slot.set(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()));
                                        // CraftBukkit end

                                        if (shrink) dispensed.shrink(1); // Paper - actually handle here
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call emptyContents", """
                        // CraftBukkit start
                        BlockState state = level.getBlockState(target);
                        ItemStack dispensedItem = dispensed; // Paper - track changed item from the dispense event
                        // Paper start - correctly check if the bucket place will succeed
                        /* Taken from SolidBucketItem#emptyContents */
                        boolean willEmptyContentsSolidBucketItem = bucket instanceof net.minecraft.world.item.SolidBucketItem && level.isInWorldBounds(target) && state.isAir();
                        /* Taken from BucketItem#emptyContents */
                        boolean willEmptyBucketItem = bucket instanceof final net.minecraft.world.item.BucketItem bucketItem && bucketItem.getContent() instanceof net.minecraft.world.level.material.FlowingFluid && (state.isAir() || state.canBeReplaced(bucketItem.getContent()) || (state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlockContainer liquidBlockContainer && liquidBlockContainer.canPlaceLiquid(null, level, target, state, bucketItem.getContent())));
                        if (willEmptyContentsSolidBucketItem || willEmptyBucketItem) {
                        // Paper end - correctly check if the bucket place will succeed
                            org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                            org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(dispensed.copyWithCount(1)); // Paper - single item in event

                            org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(target));
                            level.getCraftServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return dispensed;
                            }

                            if (!event.getItem().equals(craftItem)) {
                                // Chain to handler for new item
                                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                                DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                                if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                    dispenseBehavior.dispense(source, eventStack);
                                    return dispensed;
                                }
                            }

                            // Paper start - track changed item from dispense event
                            dispensedItem = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem()); // unwrap is safe here as the stack isn't mutated
                            bucket = (DispensibleContainerItem)dispensedItem.getItem();
                            // Paper end - track changed item from dispense event
                        }
                        // CraftBukkit end

        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call checkExtraContent", """
                            bucket.checkExtraContent(null, level, dispensedItem, target); // Paper - track changed item from dispense event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call pickupBlock", """
                            ItemStack pickup = bucket.pickupBlock(null, org.bukkit.craftbukkit.util.DummyLevelAccessor.INSTANCE, target, blockState); // CraftBukkit
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access FLUID_PICKUP", """
                            // Paper start - Call BlockDispenseEvent
                            ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                            if (result != null) {
                                return result;
                            }
                            // Paper end - Call BlockDispenseEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use targetType", """
                            pickup = bucket.pickupBlock(null, level, target, blockState); // CraftBukkit - from above
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call growCrop", """
                        // Paper start - Call BlockDispenseEvent
                        ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                        if (result != null) {
                            this.setSuccess(false);
                            return result;
                        }
                        // Paper end - Call BlockDispenseEvent
                        List<org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates; // Paper
                        org.bukkit.TreeType treeType; // Paper
                        level.captureTreeGeneration = true; // CraftBukkit
                        try { // Paper
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [7/22]", """
                        // Paper start
                        } finally {
                            level.captureTreeGeneration = false;

                            capturedBlockStates = new java.util.ArrayList<>(level.capturedBlockStates.values());
                            level.capturedBlockStates.clear();

                            treeType = net.minecraft.world.level.block.SaplingBlock.treeType;
                            net.minecraft.world.level.block.SaplingBlock.treeType = null;
                        }
                        // Paper end
                        // CraftBukkit start
                        if (!capturedBlockStates.isEmpty()) {
                            org.bukkit.Location location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(target, level);
                            org.bukkit.event.world.StructureGrowEvent structureEvent = null;
                            if (treeType != null) {
                                structureEvent = new org.bukkit.event.world.StructureGrowEvent(location, treeType, false, null, (List<org.bukkit.block.BlockState>) (List<? extends org.bukkit.block.BlockState>) capturedBlockStates);
                                org.bukkit.Bukkit.getPluginManager().callEvent(structureEvent);
                            }

                            org.bukkit.event.block.BlockFertilizeEvent fertilizeEvent = new org.bukkit.event.block.BlockFertilizeEvent(location.getBlock(), null, (List<org.bukkit.block.BlockState>) (List<? extends org.bukkit.block.BlockState>) capturedBlockStates);
                            fertilizeEvent.setCancelled(structureEvent != null && structureEvent.isCancelled());
                            org.bukkit.Bukkit.getPluginManager().callEvent(fertilizeEvent);

                            if (!fertilizeEvent.isCancelled()) {
                                for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                                    snapshot.place(snapshot.getFlags());
                                    source.level().checkCapturedTreeStateForObserverNotify(target, snapshot); // Paper - notify observers even if grow failed
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call dispenseBlock", """

                        if (SulfurCubeBlockDispenseItemBehavior.dispenseBlock(level, target, dispensed, source, this)) { // Paper
                            return dispensed;
                        }

                        // CraftBukkit start
                        ItemStack singleItemStack = dispensed.copyWithCount(1); // Paper - shrink at end and single item in event
                        org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                        org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector((double) target.getX() + 0.5D, (double) target.getY(), (double) target.getZ() + 0.5D));
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/tnt", """
                        boolean shrink = true;
                        if (!event.getItem().equals(craftItem)) {
                            shrink = false;
                            // Chain to handler for new item
                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                dispenseBehavior.dispense(source, eventStack);
                                return dispensed;
                            }
                        }
                        // CraftBukkit end

                        PrimedTnt tnt = new PrimedTnt(level, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), null); // CraftBukkit
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access ENTITY_PLACE", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call shrink [3/7]", """
                        level.gameEvent(null, GameEvent.ENTITY_PLACE, org.bukkit.craftbukkit.util.CraftVector.toBlockPos(event.getVelocity())); // Paper - update game event position
                        if (shrink) dispensed.shrink(1); // Paper
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call canSpawnMob", """
                                // Paper start - Call BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                                if (result != null) {
                                    this.setSuccess(false);
                                    return result;
                                }
                                // Paper end - Call BlockDispenseEvent
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call setSuccess [7/17]", """
                                this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(source, dispensed, this)); // Paper - fix possible StackOverflowError
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call canSpawnGolem", """
                            // Paper start - Call BlockDispenseEvent
                            ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                            if (result != null) {
                                this.setSuccess(false);
                                return result;
                            }
                            // Paper end - Call BlockDispenseEvent
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call setSuccess [9/17]", """
                            this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(source, dispensed, this)); // Paper - fix possible StackOverflowError
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call releaseBeesAndResetHoneyLevel", """
                                // Paper start - Call BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                                if (result != null) {
                                    return result;
                                }
                                // Paper end - Call BlockDispenseEvent
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call getFluidState", """
                                // Paper start - Call BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                                if (result != null) {
                                    return result;
                                }
                                // Paper end - Call BlockDispenseEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call charge", """
                                // Paper start - Call BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, pos, dispensed, this);
                                if (result != null) {
                                    this.setSuccess(false);
                                    return result;
                                }
                                // Paper end - Call BlockDispenseEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/armadillo", """
                        // CraftBukkit start
                        org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                        org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(dispensed); // Paper - ignore stack size on damageable items

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), armadillos.get(0).getBukkitEntity());
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            this.setSuccess(false);
                            return dispensed;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                dispenseBehavior.dispense(source, eventStack);
                                return dispensed;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call isPresent", """
                            // Paper start - Call BlockDispenseEvent
                            ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, pos, dispensed, this);
                            if (result != null) {
                                this.setSuccess(false);
                                return result;
                            }
                            // Paper end - Call BlockDispenseEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call isClientSide [3/3]", """
                            // Paper start - Call BlockDispenseEvent
                            ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                            if (result != null) {
                                return result;
                            }
                            // Paper end - Call BlockDispenseEvent
        """);
    }
}
