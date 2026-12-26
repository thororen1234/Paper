package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call split [1/5]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [3/128]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [1/8]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [3/84]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [4/128]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [2/8]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [1/17]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.insert("tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [4/128]", """
                            // Paper start - track changed items in the dispense event
                            itemstack1 = CraftItemStack.unwrap(event.getItem()); // unwrap is safe because the stack won't be modified
                            entitytypes = ((SpawnEggItem) itemstack1.getItem()).getType(itemstack1);
                            // Paper end - track changed item from dispense event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access UP", """
                            entitytypes.spawn(pointer.level(), itemstack1, (Player) null, pointer.pos().relative(enumdirection), EntitySpawnReason.DISPENSER, enumdirection != Direction.UP, false); // Paper - track changed item in dispense event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/try", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call pos [4/34]", """

                        if (shrink) stack.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call split [2/5]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [10/128]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [3/8]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [7/84]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [11/128]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [4/8]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [2/17]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/consumer", """
                        final ItemStack newStack = CraftItemStack.unwrap(event.getItem()); // Paper - use event itemstack (unwrap is fine here because the stack won't be modified)
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call toYRot", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/consumer", """
                        }, worldserver, newStack, (Player) null); // Paper - track changed items in the dispense event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [14/128]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [14/128]", """
                            if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call split [3/5]", """
                            ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [21/128]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [5/8]", """
                                // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [14/84]", """
                            boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [22/128]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [6/8]", """
                                shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [4/17]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access NOOP [3/13]", """
                                DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call equipSaddle", """
                            ((Saddleable) list.get(0)).equipSaddle(CraftItemStack.asNMSCopy(event.getItem()), SoundSource.BLOCKS); // Paper - track changed items in dispense event
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use this [3/37]", """
                            if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call isTamed", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call split [4/5]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below
        """);
        source.insert("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [30/128]", """
                            // stack.grow(1); // Paper - shrink below (this was actually missing and should be here, added it commented out to be consistent)
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [19/84]", """
                        boolean shrink = true; // Paper
        """);
        source.insert("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [31/128]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [6/17]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access NOOP [4/13]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
                            if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call set", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use this [4/37]", """
                        // CraftBukkit end

                        if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call isAir", """
                        ItemStack dispensedItem = stack; // Paper - track changed item from the dispense event
                        // Paper start - correctly check if the bucket place will succeed
                        /* Taken from SolidBucketItem#emptyContents */
                        boolean willEmptyContentsSolidBucketItem = dispensiblecontaineritem instanceof net.minecraft.world.item.SolidBucketItem && worldserver.isInWorldBounds(blockposition) && iblockdata.isAir();
                        /* Taken from BucketItem#emptyContents */
                        boolean willEmptyBucketItem = dispensiblecontaineritem instanceof final BucketItem bucketItem && bucketItem.content instanceof net.minecraft.world.level.material.FlowingFluid && (iblockdata.isAir() || iblockdata.canBeReplaced(bucketItem.content) || (iblockdata.getBlock() instanceof LiquidBlockContainer liquidBlockContainer && liquidBlockContainer.canPlaceLiquid(null, worldserver, blockposition, iblockdata, bucketItem.content)));
                        if (willEmptyContentsSolidBucketItem || willEmptyBucketItem) {
                        // Paper end - correctly check if the bucket place will succeed
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [5/13]", """
                            CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [7/17]", """
                                DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/assignment [2/8]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [34/128]", """
                            // Paper start - track changed item from dispense event
                            dispensedItem = CraftItemStack.unwrap(event.getItem()); // unwrap is safe here as the stack isn't mutated
                            dispensiblecontaineritem = (DispensibleContainerItem) dispensedItem.getItem();
                            // Paper end - track changed item from dispense event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call checkExtraContent", """
                            dispensiblecontaineritem.checkExtraContent((Player) null, worldserver, dispensedItem, blockposition); // Paper - track changed item from dispense event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [6/13]", """
                                CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [8/17]", """
                                    DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [7/13]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack); // Paper - ignore stack size on damageable items
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [9/17]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [8/13]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [10/17]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call update", """
                                    worldserver.checkCapturedTreeStateForObserverNotify(blockposition, (org.bukkit.craftbukkit.block.CraftBlockState) blockstate); // Paper - notify observers even if grow failed
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call split [5/5]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink at end and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [76/128]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [7/8]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [53/84]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [77/128]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [8/8]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [11/17]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use Entity [5/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [36/60]", """
                        if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [10/13]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [12/17]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [86/128]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [86/128]", """
                            this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(pointer, stack, this)); // Paper - fix possible StackOverflowError
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [11/13]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [13/17]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [94/128]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [94/128]", """
                            this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(pointer, stack, this)); // Paper - fix possible StackOverflowError
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [12/13]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - only single item in event
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [14/17]", """
                            DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call charge", """
                                // Paper start - Call missing BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(pointer, blockposition, stack, this);
                                if (result != null) {
                                    this.setSuccess(false);
                                    return result;
                                }
                                // Paper end - Call missing BlockDispenseEvent
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [13/13]", """
                            CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1); // Paper - ignore stack size on damageable items
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call get [16/17]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access NOOP [13/13]", """
                                DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
                                if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call isPresent", """
                            // Paper start - Call missing BlockDispenseEvent
                            ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(pointer, blockposition, stack, this);
                            if (result != null) {
                                this.setSuccess(false);
                                return result;
                            }
                            // Paper end - Call missing BlockDispenseEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [84/84]", """
                                // Paper start - Call missing BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(pointer, blockposition1, stack, this);
                                if (result != null) {
                                    return result;
                                }
                                // Paper end - Call missing BlockDispenseEvent
        """);
    }
}
