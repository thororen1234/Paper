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
        source.replace("after LoomMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/less_than", "after LoomMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call get", """
                    // Paper start - Add PlayerLoomPatternSelectEvent
                    int selectablePatternIndex = id;
                    io.papermc.paper.event.player.PlayerLoomPatternSelectEvent event = new io.papermc.paper.event.player.PlayerLoomPatternSelectEvent((Player) player.getBukkitEntity(), ((CraftInventoryLoom) getBukkitView().getTopInventory()), org.bukkit.block.banner.PatternType.getByIdentifier(this.selectablePatterns.get(selectablePatternIndex).value().getHashname()));
                    if (!event.callEvent()) {
                        player.containerMenu.sendAllDataToRemote();
                        return false;
                    }
                    Holder<BannerPattern> selectedPattern = null;
                    for (int i = 0; i < this.selectablePatterns.size(); i++) {
                        final Holder<BannerPattern> holder = this.selectablePatterns.get(i);
                        if (event.getPatternType().getIdentifier().equals(holder.value().getHashname())) {
                            selectablePatternIndex = i;
                            selectedPattern = holder;
                            break;
                        }
                    }
                    if (selectedPattern == null) {
                        for (BannerPattern pattern : BuiltInRegistries.BANNER_PATTERN) {
                            if (event.getPatternType().getIdentifier().equals(pattern.getHashname())) {
                                selectedPattern = BuiltInRegistries.BANNER_PATTERN.wrapAsHolder(pattern);
                                break;
                            }
                        }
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
