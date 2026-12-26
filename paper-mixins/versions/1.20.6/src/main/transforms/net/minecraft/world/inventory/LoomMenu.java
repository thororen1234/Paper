package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoomMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LoomMenu/<init>(int, Inventory, ContainerLevelAccess)/lambda_expression", "head LoomMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous [1/6]", """
                this.inputContainer = new SimpleContainer(this.createBlockHolder(context), 3) { // Paper - Add missing InventoryHolders
        """);
        source.replace("after LoomMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous [1/6]", "head LoomMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous [2/6]", """
                this.outputContainer = new SimpleContainer(this.createBlockHolder(context), 1) { // Paper - Add missing InventoryHolders
        """);
        source.insert("before LoomMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)", """
            private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger(); // Paper - handle custom banner pattern, skip the event
            private static boolean PRINTED_PATTERN_TYPE_NAG = false; // Paper - handle custom banner pattern, skip the event

        """);
        source.replace("after LoomMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/less_than", "after LoomMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call get", """
                    // Paper start - handle custom banner pattern, skip the event (todo remove once this is supported)
                    java.util.Optional<org.bukkit.block.banner.PatternType> patternType = org.bukkit.craftbukkit.CraftRegistry.unwrapAndConvertHolder(org.bukkit.Registry.BANNER_PATTERN, this.selectablePatterns.get(id));
                    if (patternType.isEmpty()) {
                        if (!PRINTED_PATTERN_TYPE_NAG) {
                            LOGGER.warn("A datapack added a custom banner pattern, those are not supported yet in the API, skipping the PlayerLoomPatternSelectEvent for {}.", player.getScoreboardName());
                            PRINTED_PATTERN_TYPE_NAG = true;
                        }
                        this.selectedBannerPatternIndex.set(id);
                        this.setupResultSlot((Holder) this.selectablePatterns.get(id));
                        return true;
                    }
                    // Paper end - handle custom banner pattern

                    // Paper start - Add PlayerLoomPatternSelectEvent
                    int selectablePatternIndex = id;
                    io.papermc.paper.event.player.PlayerLoomPatternSelectEvent event = new io.papermc.paper.event.player.PlayerLoomPatternSelectEvent((Player) player.getBukkitEntity(), ((CraftInventoryLoom) getBukkitView().getTopInventory()), patternType.get());
                    if (!event.callEvent()) {
                        player.containerMenu.sendAllDataToRemote();
                        return false;
                    }
                    final Holder<BannerPattern> eventPattern = org.bukkit.craftbukkit.block.banner.CraftPatternType.bukkitToMinecraftHolder(event.getPatternType());
                    Holder<BannerPattern> selectedPattern = null;
                    for (int i = 0; i < this.selectablePatterns.size(); i++) {
                        final Holder<BannerPattern> holder = this.selectablePatterns.get(i);
                        if (eventPattern.equals(holder)) {
                            selectablePatternIndex = i;
                            selectedPattern = holder;
                            break;
                        }
                    }
                    if (selectedPattern == null) {
                        selectedPattern = eventPattern;
                        selectablePatternIndex = -1;
                    }

                    player.containerMenu.sendAllDataToRemote();
                    this.selectedBannerPatternIndex.set(selectablePatternIndex);
                    this.setupResultSlot(java.util.Objects.requireNonNull(selectedPattern, "selectedPattern was null, this is unexpected"));
                    // Paper end - Add PlayerLoomPatternSelectEvent
        """);
        source.replace("LoomMenu/slotsChanged(Container)/call broadcastChanges", """
                    // this.broadcastChanges(); // Paper - Add PrepareResultEvent; done below
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 3); // Paper - Add PrepareResultEvent
        """);
    }
}
