package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call level [1/25]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [2/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [3/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [1/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [3/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [4/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [2/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [4/92]", """
                            // Paper start - track changed items in the dispense event
                            itemstack1 = CraftItemStack.unwrap(event.getItem()); // unwrap is safe because the stack won't be modified
                            entitytypes = ((SpawnEggItem) itemstack1.getItem()).getType(itemstack1.getTag());
                            // Paper end - track changed item from dispense event
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/access UP", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/catch", """
                            entitytypes.spawn(pointer.level(), itemstack1, (Player) null, pointer.pos().relative(enumdirection), MobSpawnType.DISPENSER, enumdirection != Direction.UP, false); // Paper - track changed item in dispense event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/try", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call pos [4/36]", """

                        if (shrink) stack.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [2/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [10/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [10/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [5/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [7/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [11/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [4/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/consumer", """
                        final ItemStack newStack = CraftItemStack.unwrap(event.getItem()); // Paper - use event itemstack (unwrap is fine here because the stack won't be modified)
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call toYRot", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/use consumer", """
                        }, worldserver, newStack, (Player) null); // Paper - track changed items in the dispense event
                        ArmorStand entityarmorstand = (ArmorStand) EntityType.ARMOR_STAND.spawn(worldserver, newStack.getTag(), consumer, blockposition, MobSpawnType.DISPENSER, false, false); // Paper - track changed items in the dispense event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [14/141]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [14/141]", """
                            if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [3/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [1/3]", """
                            ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [21/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [10/68]", """
                                // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [14/95]", """
                            boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [22/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [6/14]", """
                                shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [15/95]", "head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [23/141]", """
                                if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call equipSaddle", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/boolean_literal [4/25]", """
                            ((Saddleable) list.get(0)).equipSaddle(SoundSource.BLOCKS, CraftItemStack.asNMSCopy(event.getItem())); // Paper - Fix saddles losing nbt data - MC-191591
                            if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [4/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [2/3]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [30/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [16/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [19/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [31/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [8/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [20/95]", "head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [32/141]", """
                            if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call set [1/2]", """
                        if (shrink) stack.shrink(1); // Paper - shrink here
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [39/152]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [3/3]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below
        """);
        source.insert("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [38/141]", """
                            // stack.grow(1); // Paper - shrink below (this was actually missing and should be here, added it commented out to be consistent)
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [24/95]", """
                        boolean shrink = true; // Paper
        """);
        source.insert("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [39/141]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [25/95]", "head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [40/141]", """
                            if (idispensebehavior != DispenseItemBehavior.NOOP && idispensebehavior != this) { // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call set [2/2]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/boolean_literal [6/25]", """
                        // CraftBukkit end

                        if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [6/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [47/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [43/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [24/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [28/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [44/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [10/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/vec3d", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/entityfireworks", """
                        FireworkRocketEntity entityfireworks = new FireworkRocketEntity(pointer.level(), itemstack1, vec3d.x(), vec3d.y(), vec3d.z(), true); // Paper - GH-2871 - fix last firework in stack having no effects when dispensed
                        entityfireworks.projectileSource = new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource(pointer.blockEntity()); // Paper - Track projectile source for fireworks from dispensers
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call level [13/25]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [26/68]", """
                        if (shrink) stack.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [7/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [53/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [48/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [27/68]", """
                            // stack.grow(1); // Paper - shrink at end
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [32/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [49/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [12/14]", """
                            shrink = false; // Paper - shrink at end
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/new SmallFireball", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource", """
                        entitysmallfireball.setItem(CraftItemStack.unwrap(event.getItem())); // Paper - track changed items in the dispense event (unwrap is save cause setItem already copies)
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call addFreshEntity [2/3]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [29/68]", """
                        if (shrink) stack.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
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
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [60/152]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [8/15]", """
                            CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/type_cast [38/83]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [52/141]", """
                            // Paper start - track changed item from dispense event
                            dispensedItem = CraftItemStack.unwrap(event.getItem()); // unwrap is safe here as the stack isn't mutated
                            dispensiblecontaineritem = (DispensibleContainerItem) dispensedItem.getItem();
                            // Paper end - track changed item from dispense event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call emptyContents", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call checkExtraContent", """
                            dispensiblecontaineritem.checkExtraContent((Player) null, worldserver, dispensedItem, blockposition); // Paper - track changed item from dispense event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [58/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [41/95]", """
                                stack = new ItemStack(item); // Paper - Clear bucket NBT after dispense
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [9/15]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [9/15]", """
                                CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [10/15]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [10/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack); // Paper - ignore stack size on damageable items
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [95/152]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [11/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call update", """
                                    worldserver.checkCapturedTreeStateForObserverNotify(blockposition, (org.bukkit.craftbukkit.block.CraftBlockState) blockstate); // Paper - notify observers even if grow failed
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [9/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [107/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink at end and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [98/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [46/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [70/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [99/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [14/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/type_cast [61/83]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [48/68]", """
                        if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/stack [13/19]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [49/68]", """
                        this.setSuccess(ArmorItem.dispenseArmor(pointer, stack, this)); // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [13/15]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [13/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [109/141]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [109/141]", """
                            this.setSuccess(ArmorItem.dispenseArmor(pointer, stack, this)); // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [14/15]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [14/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [117/141]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [117/141]", """
                            this.setSuccess(ArmorItem.dispenseArmor(pointer, stack, this)); // Paper - fix possible StackOverflowError
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call at [15/15]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [15/15]", """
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
        source.insert("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call isPresent", """
                            // Paper start - Call missing BlockDispenseEvent
                            ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(pointer, blockposition, stack, this);
                            if (result != null) {
                                this.setSuccess(false);
                                return result;
                            }
                            // Paper end - Call missing BlockDispenseEvent
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [95/95]", """
                                // Paper start - Call missing BlockDispenseEvent
                                ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(pointer, blockposition1, stack, this);
                                if (result != null) {
                                    return result;
                                }
                                // Paper end - Call missing BlockDispenseEvent
        """);
    }
}
