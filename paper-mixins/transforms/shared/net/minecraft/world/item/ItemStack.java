package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemStack/createOptionalStreamCodec(StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch>)/anonymous/encode(RegistryFriendlyByteBuf, ItemStack)/call getCount", """
                            output.writeVarInt(io.papermc.paper.util.sanitizer.ItemComponentSanitizer.sanitizeCount(io.papermc.paper.util.sanitizer.ItemObfuscationSession.currentSession(), itemStack, itemStack.getCount())); // Paper - potentially sanitize count
        """);
        source.insert("before ItemStack/createOptionalStreamCodec(StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch>)/anonymous/encode(RegistryFriendlyByteBuf, ItemStack)/call asPatch", """
                            // Paper start - adventure; conditionally render translatable components
                            boolean prev = net.minecraft.network.chat.ComponentSerialization.DONT_RENDER_TRANSLATABLES.get();
                            try (final io.papermc.paper.util.SafeAutoClosable ignored = io.papermc.paper.util.sanitizer.ItemObfuscationSession.withContext(c -> c.itemStack(itemStack))) { // pass the itemstack as context to the obfuscation session
                                net.minecraft.network.chat.ComponentSerialization.DONT_RENDER_TRANSLATABLES.set(true);
        """);
        source.insert("after ItemStack/createOptionalStreamCodec(StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch>)/anonymous/encode(RegistryFriendlyByteBuf, ItemStack)/call asPatch", """
                            } finally {
                                net.minecraft.network.chat.ComponentSerialization.DONT_RENDER_TRANSLATABLES.set(prev);
                            }
                            // Paper end - adventure; conditionally render translatable components
        """);
        if (source.version().equals("26.3")) {
            source.replace("ItemStack/validatedStreamCodec(StreamCodec<RegistryFriendlyByteBuf, ItemStack>)/anonymous/decode(RegistryFriendlyByteBuf)/call registryAccess", """
                                RegistryOps<io.papermc.paper.util.CountingOps.Value> ops = input.registryAccess().createSerializationContext(io.papermc.paper.util.CountingOps.INSTANCE); // Paper - Track codec depth
            """);
            source.replace("ItemStack/useOn(UseOnContext)/call useOn", """
                        // CraftBukkit start - handle all block place event logic here
                        DataComponentPatch previousPatch = this.components.asPatch();
                        int previousCount = this.getCount();
                        ServerLevel level = (ServerLevel) context.getLevel();
                        boolean isBonemeal = usedItem == Items.BONE_MEAL;

                        if (!(usedItem instanceof BucketItem)) {
                            level.captureBlockStates = true;
                            level.captureTreeGeneration = isBonemeal;
                        }

                        List<org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates;
                        List<net.minecraft.world.level.block.entity.BlockEntity> capturedBlockEntities;
                        org.bukkit.TreeType treeType;
                        InteractionResult result;
                        try {
                            result = usedItem.useOn(context);
                        } finally {
                            level.captureBlockStates = false;
                            level.captureTreeGeneration = false;

                            capturedBlockStates = new java.util.ArrayList<>(level.capturedBlockStates.values());
                            level.capturedBlockStates.clear();

                            capturedBlockEntities = new java.util.ArrayList<>(level.capturedBlockEntities.values());
                            level.capturedBlockEntities.clear();

                            treeType = net.minecraft.world.level.block.SaplingBlock.treeType;
                            net.minecraft.world.level.block.SaplingBlock.treeType = null;
                        }

                        DataComponentPatch newPatch = this.components.asPatch();
                        int newCount = this.getCount();
                        this.setCount(previousCount);
                        this.restorePatch(previousPatch);

                        if (result.consumesAction() && isBonemeal && !capturedBlockStates.isEmpty()) {
                            org.bukkit.Location location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level);
                            org.bukkit.event.world.StructureGrowEvent structureEvent = null;
                            if (treeType != null) {
                                structureEvent = new org.bukkit.event.world.StructureGrowEvent(location, treeType, true, (org.bukkit.entity.Player) player.getBukkitEntity(), (List<org.bukkit.block.BlockState>) (List<? extends org.bukkit.block.BlockState>) capturedBlockStates);
                                org.bukkit.Bukkit.getPluginManager().callEvent(structureEvent);
                            }

                            org.bukkit.event.block.BlockFertilizeEvent fertilizeEvent = new org.bukkit.event.block.BlockFertilizeEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), (org.bukkit.entity.Player) player.getBukkitEntity(), (List<org.bukkit.block.BlockState>) (List<? extends org.bukkit.block.BlockState>) capturedBlockStates);
                            fertilizeEvent.setCancelled(structureEvent != null && structureEvent.isCancelled());
                            org.bukkit.Bukkit.getPluginManager().callEvent(fertilizeEvent);

                            if (!fertilizeEvent.isCancelled()) {
                                // Change the stack to its new contents if it hasn't been tampered with.
                                if (this.getCount() == previousCount && Objects.equals(this.components.asPatch(), previousPatch)) {
                                    this.restorePatch(newPatch);
                                    this.setCount(newCount);
                                }
                                for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                                    // SPIGOT-7572 - Move fix for SPIGOT-7248 to CapturedBlockState, to allow bees in bee nest
                                    snapshot.place(snapshot.getFlags());
                                    level.checkCapturedTreeStateForObserverNotify(pos, snapshot); // Paper - notify observers even if grow failed
                                }
                                player.awardStat(Stats.ITEM_USED.get(usedItem)); // SPIGOT-7236 - award stat
                            }
                            return result;
                        }

            """);
            source.replace("before ItemStack/useOn(UseOnContext)/call get", "after ItemStack/useOn(UseOnContext)/use resultItemStack", """
                            InteractionHand hand = context.getHand();
                            org.bukkit.event.block.BlockPlaceEvent placeEvent = null;
                            if (capturedBlockStates.size() > 1) {
                                placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockMultiPlaceEvent(level, player, hand, (List<org.bukkit.block.BlockState>) (List<? extends org.bukkit.block.BlockState>) capturedBlockStates, pos);
                            } else if (capturedBlockStates.size() == 1 && usedItem != Items.POWDER_SNOW_BUCKET) { // Paper - Fix cancelled powdered snow bucket placement
                                placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent(level, player, hand, capturedBlockStates.getFirst(), pos);
                            }

                            if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                                result = InteractionResult.FAIL; // cancel placement
                                // PAIL: Remove this when MC-99075 fixed
                                player.containerMenu.forceHeldSlot(hand);
                                // revert back all captured blocks
                                for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                                    snapshot.revertPlace(true); // poi updates needs to be skipped since the poi were never registered as part of the capture
                                }
                            } else {
                                // Change the stack to its new contents if it hasn't been tampered with.
                                if (this.getCount() == previousCount && Objects.equals(this.components.asPatch(), previousPatch)) {
                                    this.restorePatch(newPatch);
                                    this.setCount(newCount);
                                }

                                for (net.minecraft.world.level.block.entity.BlockEntity blockEntity : capturedBlockEntities) {
                                    level.setBlockEntity(blockEntity);
                                }

                                for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                                    net.minecraft.world.level.block.state.BlockState oldBlock = snapshot.getHandle();
                                    BlockPos newPos = snapshot.getPosition();
                                    net.minecraft.world.level.block.state.BlockState block = level.getBlockState(newPos);

                                    if (!(block.getBlock() instanceof net.minecraft.world.level.block.BaseEntityBlock)) { // Containers get placed automatically
                                        block.onPlace(level, newPos, oldBlock, true, context);
                                    }

                                    level.notifyAndUpdatePhysics(newPos, null, oldBlock, block, level.getBlockState(newPos), snapshot.getFlags(), net.minecraft.world.level.block.Block.UPDATE_LIMIT); // send null chunk as chunk.k() returns false by this point
                                }

                                BlockPos placedPos = success.paperSuccessContext().placedPos();
                                if (usedItem == Items.WITHER_SKELETON_SKULL && placedPos != null) { // Special case skulls to allow wither spawns to be cancelled
                                    net.minecraft.world.level.block.entity.BlockEntity blockEntity = level.getBlockEntity(placedPos);
                                    if (blockEntity instanceof net.minecraft.world.level.block.entity.SkullBlockEntity placedSkull) {
                                        net.minecraft.world.level.block.WitherSkullBlock.checkSpawn(level, placedPos, placedSkull);
                                    }
                                }

                                if (placedPos != null) {
                                    if (level.getBlockState(placedPos).getBlock() instanceof net.minecraft.world.level.block.SignBlock sign
                                        && level.getBlockEntity(placedPos) instanceof net.minecraft.world.level.block.entity.SignBlockEntity signEntity
                                        && !signEntity.isWaxed()
                                        && signEntity.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).hasEditableText(player.isTextFilteringEnabled())
                                        && !signEntity.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).hasMessage(player.isTextFilteringEnabled()) // Paper - don't open editor for signs placed with existing text, re-submitting would strip formatting
                                    ) {
                                        sign.openTextEdit(player, signEntity, net.minecraft.world.level.block.entity.SignTextSlot.FRONT, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.PLACE);
                                    }
                                }

                                if (usedItem instanceof BlockItem blockItem && placedPos != null) {
                                    BlockState placedState = level.getBlockState(placedPos);
                                    net.minecraft.world.level.block.SoundType soundType = placedState.getSoundType();
                                    level.playSound(player, pos, blockItem.getPlaceSound(placedState), net.minecraft.sounds.SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
                                }

                                player.awardStat(Stats.ITEM_USED.get(usedItem));
                                ItemStack transformTo = success.heldItemTransformedTo() == null ? this : success.heldItemTransformedTo();
                                ItemStack resultItemStack = transformTo.applyAfterUseComponentSideEffects(player, stackBeforeUse);
                                return success.heldItemTransformedTo(resultItemStack);
                            }
                            return result;
                            // CraftBukkit end
            """);
        } else {
            source.replace("ItemStack/validatedStreamCodec(StreamCodec<RegistryFriendlyByteBuf, ItemStack>)/anonymous/decode(RegistryFriendlyByteBuf)/call registries", """
                                RegistryOps<io.papermc.paper.util.CountingOps.Value> ops = input.registries().createSerializationContext(io.papermc.paper.util.CountingOps.INSTANCE); // Paper - Track codec depth
            """);
            source.replace("ItemStack/useOn(UseOnContext)/call useOn", """
                        // CraftBukkit start - handle all block place event logic here
                        DataComponentPatch previousPatch = this.components.asPatch();
                        int previousCount = this.getCount();
                        ServerLevel level = (ServerLevel) context.getLevel();
                        boolean isBonemeal = usedItem == Items.BONE_MEAL;

                        if (!(usedItem instanceof BucketItem)) {
                            level.captureBlockStates = true;
                            level.captureTreeGeneration = isBonemeal;
                        }
                        List<net.minecraft.world.entity.item.ItemEntity> previousCapturedDrops = level.captureDrops; // Paper - Don't leak drops of reverted block changes
                        level.captureDrops = new java.util.ArrayList<>(); // Paper - Don't leak drops of reverted block changes

                        List<org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates;
                        List<net.minecraft.world.level.block.entity.BlockEntity> capturedBlockEntities;
                        List<net.minecraft.world.entity.item.ItemEntity> capturedDrops; // Paper - Don't leak drops of reverted block changes
                        org.bukkit.TreeType treeType;
                        InteractionResult result;
                        try {
                            result = usedItem.useOn(context);
                        } finally {
                            level.captureBlockStates = false;
                            level.captureTreeGeneration = false;
                            // Paper start - Don't leak drops of reverted block changes
                            capturedDrops = level.captureDrops;
                            level.captureDrops = previousCapturedDrops;
                            // Paper end - Don't leak drops of reverted block changes

                            capturedBlockStates = new java.util.ArrayList<>(level.capturedBlockStates.values());
                            level.capturedBlockStates.clear();

                            capturedBlockEntities = new java.util.ArrayList<>(level.capturedBlockEntities.values());
                            level.capturedBlockEntities.clear();

                            treeType = net.minecraft.world.level.block.SaplingBlock.treeType;
                            net.minecraft.world.level.block.SaplingBlock.treeType = null;
                        }

                        DataComponentPatch newPatch = this.components.asPatch();
                        int newCount = this.getCount();
                        this.setCount(previousCount);
                        this.restorePatch(previousPatch);

                        if (result.consumesAction() && isBonemeal && !capturedBlockStates.isEmpty()) {
                            org.bukkit.Location location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level);
                            org.bukkit.event.world.StructureGrowEvent structureEvent = null;
                            if (treeType != null) {
                                structureEvent = new org.bukkit.event.world.StructureGrowEvent(location, treeType, true, (org.bukkit.entity.Player) player.getBukkitEntity(), (List<org.bukkit.block.BlockState>) (List<? extends org.bukkit.block.BlockState>) capturedBlockStates);
                                org.bukkit.Bukkit.getPluginManager().callEvent(structureEvent);
                            }

                            org.bukkit.event.block.BlockFertilizeEvent fertilizeEvent = new org.bukkit.event.block.BlockFertilizeEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), (org.bukkit.entity.Player) player.getBukkitEntity(), (List<org.bukkit.block.BlockState>) (List<? extends org.bukkit.block.BlockState>) capturedBlockStates);
                            fertilizeEvent.setCancelled(structureEvent != null && structureEvent.isCancelled());
                            org.bukkit.Bukkit.getPluginManager().callEvent(fertilizeEvent);

                            if (!fertilizeEvent.isCancelled()) {
                                // Change the stack to its new contents if it hasn't been tampered with.
                                if (this.getCount() == previousCount && Objects.equals(this.components.asPatch(), previousPatch)) {
                                    this.restorePatch(newPatch);
                                    this.setCount(newCount);
                                }
                                for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                                    // SPIGOT-7572 - Move fix for SPIGOT-7248 to CapturedBlockState, to allow bees in bee nest
                                    snapshot.place(snapshot.getFlags());
                                    level.checkCapturedTreeStateForObserverNotify(pos, snapshot); // Paper - notify observers even if grow failed
                                }
                                capturedDrops.forEach(level::addFreshEntity); // Paper - Don't leak drops of reverted block changes
                                player.awardStat(Stats.ITEM_USED.get(usedItem)); // SPIGOT-7236 - award stat
                            }
                            return result;
                        }

            """);
            source.replace("before ItemStack/useOn(UseOnContext)/call get", "after ItemStack/useOn(UseOnContext)/call transformAfterSuccessfulInteraction", """
                            InteractionHand hand = context.getHand();
                            org.bukkit.event.block.BlockPlaceEvent placeEvent = null;
                            if (capturedBlockStates.size() > 1) {
                                placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockMultiPlaceEvent(level, player, hand, (List<org.bukkit.block.BlockState>) (List<? extends org.bukkit.block.BlockState>) capturedBlockStates, pos);
                            } else if (capturedBlockStates.size() == 1 && usedItem != Items.POWDER_SNOW_BUCKET) { // Paper - Fix cancelled powdered snow bucket placement
                                placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent(level, player, hand, capturedBlockStates.getFirst(), pos);
                            }

                            if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                                result = InteractionResult.FAIL; // cancel placement
                                // PAIL: Remove this when MC-99075 fixed
                                player.containerMenu.forceHeldSlot(hand);
                                // revert back all captured blocks
                                for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                                    snapshot.revertPlace(true); // poi updates needs to be skipped since the poi were never registered as part of the capture
                                }
                            } else {
                                // Change the stack to its new contents if it hasn't been tampered with.
                                if (this.getCount() == previousCount && Objects.equals(this.components.asPatch(), previousPatch)) {
                                    this.restorePatch(newPatch);
                                    this.setCount(newCount);
                                }

                                for (net.minecraft.world.level.block.entity.BlockEntity blockEntity : capturedBlockEntities) {
                                    level.setBlockEntity(blockEntity);
                                }
                                capturedDrops.forEach(level::addFreshEntity); // Paper - Don't leak drops of reverted block changes

                                for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                                    net.minecraft.world.level.block.state.BlockState oldBlock = snapshot.getHandle();
                                    BlockPos newPos = snapshot.getPosition();
                                    net.minecraft.world.level.block.state.BlockState block = level.getBlockState(newPos);

                                    if (!(block.getBlock() instanceof net.minecraft.world.level.block.BaseEntityBlock)) { // Containers get placed automatically
                                        block.onPlace(level, newPos, oldBlock, true, context);
                                    }

                                    level.notifyAndUpdatePhysics(newPos, null, oldBlock, block, level.getBlockState(newPos), snapshot.getFlags(), net.minecraft.world.level.block.Block.UPDATE_LIMIT); // send null chunk as chunk.k() returns false by this point
                                }

                                BlockPos placedPos = success.paperSuccessContext().placedPos();
                                if (usedItem == Items.WITHER_SKELETON_SKULL && placedPos != null) { // Special case skulls to allow wither spawns to be cancelled
                                    net.minecraft.world.level.block.entity.BlockEntity blockEntity = level.getBlockEntity(placedPos);
                                    if (blockEntity instanceof net.minecraft.world.level.block.entity.SkullBlockEntity placedSkull) {
                                        net.minecraft.world.level.block.WitherSkullBlock.checkSpawn(level, placedPos, placedSkull);
                                    }
                                }

                                if (placedPos != null) {
                                    if (level.getBlockState(placedPos).getBlock() instanceof net.minecraft.world.level.block.SignBlock sign
                                        && level.getBlockEntity(placedPos) instanceof net.minecraft.world.level.block.entity.SignBlockEntity signEntity
                                        && !signEntity.isWaxed()
                                        && signEntity.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).hasEditableText(player.isTextFilteringEnabled())
                                        && !signEntity.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).hasMessage(player.isTextFilteringEnabled()) // Paper - don't open editor for signs placed with existing text, re-submitting would strip formatting
                                    ) {
                                        sign.openTextEdit(player, signEntity, net.minecraft.world.level.block.entity.SignTextSlot.FRONT, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.PLACE);
                                    }
                                }

                                if (usedItem instanceof BlockItem blockItem && placedPos != null) {
                                    BlockState placedState = level.getBlockState(placedPos);
                                    final net.minecraft.world.level.block.sounds.BlockSoundSet sounds = placedState.getSounds(level);
                                    final net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> placeSound = blockItem.getPlaceSound(sounds);
                                    if (placeSound != null) level.playSound(player, pos, placeSound, net.minecraft.sounds.SoundSource.BLOCKS, (sounds.volume() + 1.0F) / 2.0F, sounds.pitch() * 0.8F);
                                }

                                player.awardStat(Stats.ITEM_USED.get(usedItem));
                                return this.transformAfterSuccessfulInteraction(success, player, stackBeforeUse);
                            }
                            return result;
                            // CraftBukkit end
            """);
            source.insert("before ItemStack/useOn(UseOnContext)/use result [2/2]", """
                            capturedDrops.forEach(level::addFreshEntity); // Paper - Don't leak drops of reverted block changes
            """);
        }
        source.replace("before ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<ItemStack>)", "after ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<ItemStack>)/not_equal_to", """
            public void hurtAndBreak(final int amount, final ServerLevel level, final @Nullable LivingEntity player, final Consumer<ItemStack> onBreak) { // Paper - Add EntityDamageItemEvent
                // Paper start - add force boolean overload
                this.hurtAndBreak(amount, level, player, onBreak, false);
            }

            public void hurtAndBreak(final int amount, final ServerLevel level, final @Nullable LivingEntity player, final Consumer<ItemStack> onBreak, final boolean force) { // Paper - Add EntityDamageItemEvent
                // Paper end
                final int originalDamage = amount; // Paper - Expand PlayerItemDamageEvent
                int newAmount = this.processDurabilityChange(amount, level, player, force); // Paper
                // CraftBukkit start
                if (newAmount > 0 && player instanceof final ServerPlayer serverPlayer) { // Paper - Add EntityDamageItemEvent - limit to positive damage and run for player
                    org.bukkit.event.player.PlayerItemDamageEvent event = new org.bukkit.event.player.PlayerItemDamageEvent(serverPlayer.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(this), newAmount, originalDamage); // Paper - Add EntityDamageItemEvent
                    event.getPlayer().getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }

                    newAmount = event.getDamage();
                    // Paper start - Add EntityDamageItemEvent
                } else if (newAmount > 0 && player != null) {
                    io.papermc.paper.event.entity.EntityDamageItemEvent event = new io.papermc.paper.event.entity.EntityDamageItemEvent(player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(this), newAmount);
                    if (!event.callEvent()) {
                        return;
                    }
                    newAmount = event.getDamage();
                    // Paper end - Add EntityDamageItemEvent
                }
                // CraftBukkit end
                if (newAmount != 0) { // Paper - Add EntityDamageItemEvent - diff on change for above event ifs.
        """);
        source.replace("ItemStack/processDurabilityChange(int, ServerLevel, ServerPlayer)/level", """
            private int processDurabilityChange(final int amount, final ServerLevel level, final @Nullable LivingEntity player) { // Paper - Add EntityDamageItemEvent
                // Paper start - itemstack damage api
                return this.processDurabilityChange(amount, level, player, false);
            }
            private int processDurabilityChange(final int amount, final ServerLevel level, final @Nullable LivingEntity player, final boolean force) {
                // Paper end - itemstack damage api
        """);
        source.replace("ItemStack/processDurabilityChange(int, ServerLevel, ServerPlayer)/call hasInfiniteMaterials", """
                } else if (player instanceof ServerPlayer && player.hasInfiniteMaterials() && !force) { // Paper - Add EntityDamageItemEvent
        """);
        source.replace("before ItemStack/applyDamage(int, ServerPlayer, Consumer<ItemStack>)", "after ItemStack/applyDamage(int, ServerPlayer, Consumer<ItemStack>)/call trigger", """
            private void applyDamage(final int newDamage, final @Nullable LivingEntity player, final Consumer<ItemStack> onBreak) { // Paper - Add EntityDamageItemEvent
                if (player instanceof final ServerPlayer serverPlayer) { // Paper - Add EntityDamageItemEvent
                    CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(serverPlayer, this, newDamage); // Paper - Add EntityDamageItemEvent
        """);
        source.insert("before ItemStack/applyDamage(int, ServerPlayer, Consumer<ItemStack>)/call shrink", """
                    // CraftBukkit start - Check for item breaking
                    if (this.getCount() == 1 && player instanceof final ServerPlayer serverPlayer) { // Paper - Add EntityDamageItemEvent
                        org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerItemBreakEvent(serverPlayer, this); // Paper - Add EntityDamageItemEvent
                    }
                    // CraftBukkit end
        """);
        source.replace("ItemStack/hurtWithoutBreaking(int, Player)/call min", """
                    int newDamage = Math.min(this.getDamageValue() + newAmount, this.getMaxDamage() - 1); // Paper - Expand PlayerItemDamageEvent - diff on change as min computation is copied post event.

                    // Paper start - Expand PlayerItemDamageEvent
                    if (newDamage - this.getDamageValue() > 0) {
                        org.bukkit.event.player.PlayerItemDamageEvent event = new org.bukkit.event.player.PlayerItemDamageEvent(
                            serverPlayer.getBukkitEntity(),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(this),
                            newDamage - this.getDamageValue(),
                            amount
                        );
                        if (!event.callEvent() || event.getDamage() == 0) {
                            return;
                        }

                        // Prevent breaking the item in this code path as callers may expect the item to survive
                        // (given the method name)
                        newDamage = Math.min(this.getDamageValue() + event.getDamage(), this.getMaxDamage() - 1);
                    }
                    // Paper end - Expand PlayerItemDamageEvent

        """);
        source.insert("before ItemStack/hurtAndBreak(int, LivingEntity, EquipmentSlot)/call level", """
                // Paper start - add param to skip infinite mats check
                this.hurtAndBreak(amount, owner, slot, false);
            }
            public void hurtAndBreak(final int amount, final LivingEntity owner, final EquipmentSlot slot, final boolean force) {
                // Paper end - add param to skip infinite mats check
        """);
        source.replace("ItemStack/hurtAndBreak(int, LivingEntity, EquipmentSlot)/call onEquippedItemBroken", """
                        amount, serverLevel, owner, brokenItem -> {if (slot != null) owner.onEquippedItemBroken(brokenItem, slot); }, force // Paper - Add EntityDamageItemEvent & itemstack damage API - do not process entity related callbacks when damaging from API
        """);
        source.replace("ItemStack/copy()/call isEmpty", """
                // Paper start - Perf: Optimize Hoppers
                return this.copy(false);
            }

            public ItemStack copy(final boolean originalItem) {
                if (!originalItem && this.isEmpty()) {
                    // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("ItemStack/copy()/call copy", """
                ItemStack copy = new ItemStack(originalItem ? this.item : this.typeHolder(), this.count, this.components.copy()); // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before ItemStack/set(DataComponentType<T>, T)", """
            // CraftBukkit start
            public void restorePatch(DataComponentPatch datacomponentpatch) {
                this.components.restorePatch(datacomponentpatch);
            }
            // CraftBukkit end

        """);
        source.insert("before ItemStack/getDisplayName()", """
            // CraftBukkit start
            @Deprecated
            public void setItem(Item item) {
                this.item = item.builtInRegistryHolder();
                // Paper start - change base component prototype
                final DataComponentPatch patch = this.getComponentsPatch();
                this.components = new PatchedDataComponentMap(this.item.components());
                this.applyComponents(patch);
                // Paper end - change base component prototype
            }
            // CraftBukkit end

        """);
        source.replace("ItemStack/consume(int, LivingEntity)/call hasInfiniteMaterials", "        if ((owner == null || !owner.hasInfiniteMaterials())) {\n");
    }
}
