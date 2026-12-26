package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoomMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LoomMenu/inputContainer", "after LoomMenu/anonymous/setChanged()/call run [2/2]", """
            private final Container inputContainer; // Paper - Add missing InventoryHolders - move down
            private final Container outputContainer; // Paper - Add missing InventoryHolders - move down
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftLoomView view = null;
            private final org.bukkit.entity.Player player;

            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftLoomView getBukkitView() {
                if (this.view != null) {
                    return this.view;
        """);
        source.replace("after LoomMenu/anonymous/setChanged() [2/2]", "after LoomMenu/outputContainer", """

                org.bukkit.craftbukkit.inventory.CraftInventoryLoom inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryLoom(this.inputContainer, this.outputContainer);
                this.view = new org.bukkit.craftbukkit.inventory.view.CraftLoomView(this.player, inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
        source.insert("before LoomMenu/<init>(int, Inventory, ContainerLevelAccess)/access bannerSlot", """
                this.inputContainer = new SimpleContainer(this.createBlockHolder(access), 3) { // Paper - Add missing InventoryHolders
                    @Override
                    public void setChanged() {
                        super.setChanged();
                        LoomMenu.this.slotsChanged(this);
                        LoomMenu.this.slotUpdateListener.run();
                    }

                    // CraftBukkit start
                    @Override
                    public org.bukkit.Location getLocation() {
                        return access.getLocation();
                    }
                    // CraftBukkit end
                };
                this.outputContainer = new SimpleContainer(this.createBlockHolder(access), 1) { // Paper - Add missing InventoryHolders
                    @Override
                    public void setChanged() {
                        super.setChanged();
                        LoomMenu.this.slotUpdateListener.run();
                    }

                    // CraftBukkit start
                    @Override
                    public org.bukkit.Location getLocation() {
                        return access.getLocation();
                    }
                    // CraftBukkit end
                };
        """);
        source.insert("after LoomMenu/<init>(int, Inventory, ContainerLevelAccess)/call lookupOrThrow", """
                this.player = (org.bukkit.entity.Player) inventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before LoomMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.replace("before LoomMenu/clickMenuButton(Player, int)/call set", "after LoomMenu/clickMenuButton(Player, int)/call get", """
                    // Paper start - Add PlayerLoomPatternSelectEvent
                    int selectablePatternIndex = buttonId;
                    io.papermc.paper.event.player.PlayerLoomPatternSelectEvent event = new io.papermc.paper.event.player.PlayerLoomPatternSelectEvent((org.bukkit.entity.Player) player.getBukkitEntity(), this.getBukkitView().getTopInventory(), org.bukkit.craftbukkit.block.banner.CraftPatternType.minecraftHolderToBukkit(this.selectablePatterns.get(selectablePatternIndex)));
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
        source.replace("LoomMenu/setupResultSlot(Holder<BannerPattern>)/call add", """
                            // CraftBukkit start
                            layers -> {
                                if (layers.layers().size() > 20) {
                                    layers = new BannerPatternLayers(List.copyOf(layers.layers().subList(0, 20)));
                                }
                                return new BannerPatternLayers.Builder().addAll(layers).add(pattern, patternColor).build();
                            }
                            // CraftBukkit end
        """);
    }
}
