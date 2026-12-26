package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call level [1/23]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [2/147]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [3/137]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [1/66]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [3/89]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [4/137]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [2/10]", """
                            shrink = false; // Paper - shrink below
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [4/87]", """
                            // Paper start - track changed items in the dispense event
                            itemstack1 = CraftItemStack.unwrap(event.getItem()); // unwrap is safe because the stack won't be modified
                            entitytypes = ((SpawnEggItem) itemstack1.getItem()).getType(itemstack1);
                            // Paper end - track changed item from dispense event
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access UP", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/catch", """
                            entitytypes.spawn(pointer.level(), itemstack1, (Player) null, pointer.pos().relative(enumdirection), MobSpawnType.DISPENSER, enumdirection != Direction.UP, false); // Paper - track changed item in dispense event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/try", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call pos [4/36]", """

                        if (shrink) stack.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [2/8]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [10/147]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [10/137]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [5/66]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [7/89]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [11/137]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [4/10]", """
                            shrink = false; // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/consumer", """
                        final ItemStack newStack = CraftItemStack.unwrap(event.getItem()); // Paper - use event itemstack (unwrap is fine here because the stack won't be modified)
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call toYRot", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/consumer", """
                        }, worldserver, newStack, (Player) null); // Paper - track changed items in the dispense event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [14/137]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [14/137]", """
                            if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [3/8]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [1/4]", """
                            ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [21/137]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [10/66]", """
                                // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [14/89]", """
                            boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [22/137]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [6/10]", """
                                shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [15/89]", "head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [23/137]", """
                                if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call equipSaddle", """
                            ((Saddleable) list.get(0)).equipSaddle(CraftItemStack.asNMSCopy(event.getItem()), SoundSource.BLOCKS); // Paper - track changed items in dispense event
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/boolean_literal [4/26]", """
                            if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [4/8]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [2/4]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [30/137]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [16/66]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [19/89]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [31/137]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [8/10]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [20/89]", "head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [32/137]", """
                            if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call setBodyArmorItem", """
                        if (shrink) stack.shrink(1); // Paper - shrink here
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [39/147]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [3/4]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below
        """);
        source.insert("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [38/137]", """
                            // stack.grow(1); // Paper - shrink below (this was actually missing and should be here, added it commented out to be consistent)
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [24/89]", """
                        boolean shrink = true; // Paper
        """);
        source.insert("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [39/137]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [25/89]", "head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [40/137]", """
                            if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call set", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/boolean_literal [6/26]", """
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
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [48/147]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [6/14]", """
                            CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/assignment [3/9]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [42/137]", """
                            // Paper start - track changed item from dispense event
                            dispensedItem = CraftItemStack.unwrap(event.getItem()); // unwrap is safe here as the stack isn't mutated
                            dispensiblecontaineritem = (DispensibleContainerItem) dispensedItem.getItem();
                            // Paper end - track changed item from dispense event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call emptyContents", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call checkExtraContent", """
                            dispensiblecontaineritem.checkExtraContent((Player) null, worldserver, dispensedItem, blockposition); // Paper - track changed item from dispense event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [7/14]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [7/14]", """
                                CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [8/14]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [8/14]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack); // Paper - ignore stack size on damageable items
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [79/147]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [9/14]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call update", """
                                    worldserver.checkCapturedTreeStateForObserverNotify(blockposition, (org.bukkit.craftbukkit.block.CraftBlockState) blockstate); // Paper - notify observers even if grow failed
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [7/8]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [91/147]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink at end and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [84/137]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [39/66]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [58/89]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [85/137]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [10/10]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/type_cast [48/76]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [41/66]", """
                        if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/stack [11/18]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [42/66]", """
                        this.setSuccess(ArmorItem.dispenseArmor(pointer, stack, this)); // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [11/14]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [11/14]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [95/137]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [95/137]", """
                            this.setSuccess(ArmorItem.dispenseArmor(pointer, stack, this)); // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [12/14]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [12/14]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [103/137]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [103/137]", """
                            this.setSuccess(ArmorItem.dispenseArmor(pointer, stack, this)); // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [13/14]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [13/14]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - only single item in event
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
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [84/89]", "head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [124/137]", """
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
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [89/89]", """
                                // Paper start - Call missing BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(pointer, blockposition1, stack, this);
                                if (result != null) {
                                    return result;
                                }
                                // Paper end - Call missing BlockDispenseEvent
        """);
    }
}
