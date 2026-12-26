package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.vault;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VaultBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VaultBlockEntity/Server/tryInsertKey(ServerLevel, BlockPos, BlockState, VaultConfig, VaultServerData, VaultSharedData, Player, ItemStack)/call unlock", """
                                // CraftBukkit start
                                LootTable sourceLootTable = serverLevel.getServer().reloadableRegistries().getLootTable(config.lootTable());
                                org.bukkit.event.block.BlockDispenseLootEvent vaultDispenseLootEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockDispenseLootEvent(serverLevel, pos, player, itemsToEject, sourceLootTable);
                                if (vaultDispenseLootEvent.isCancelled()) return;
                                itemsToEject = vaultDispenseLootEvent.getDispensedLoot().stream().map(org.bukkit.craftbukkit.inventory.CraftItemStack::asNMSCopy).toList();
                                // CraftBukkit end
                                unlock(serverLevel, blockState, pos, config, serverData, sharedData, itemsToEject, player); // Paper - Vault API
        """);
        source.insert("before VaultBlockEntity/Server/setVaultState(ServerLevel, BlockPos, BlockState, BlockState, VaultConfig, VaultSharedData)/block", """
                ) {
                    // Paper start - Vault API
                    setVaultState(serverLevel, pos, currentBlockState, newBlockState, config, sharedData, null);
                }

                static void setVaultState(
                    final ServerLevel serverLevel,
                    final BlockPos pos,
                    final BlockState currentBlockState,
                    final BlockState newBlockState,
                    final VaultConfig config,
                    final VaultSharedData sharedData,
                    final @Nullable Player associatedPlayer
        """);
        source.insert("before VaultBlockEntity/Server/setVaultState(ServerLevel, BlockPos, BlockState, BlockState, VaultConfig, VaultSharedData)/call setBlockAndUpdate", """
                    final VaultState oldVaultState = currentVaultState;
                    org.bukkit.entity.Player apiAssociatedPlayer = null;
                    if (associatedPlayer != null) {
                        apiAssociatedPlayer = (org.bukkit.entity.Player) associatedPlayer.getBukkitEntity();
                    } else if (newVaultState == VaultState.ACTIVE) {
                        final Set<UUID> connectedPlayers = sharedData.getConnectedPlayers();
                        if (!connectedPlayers.isEmpty()) { // Used over sharedData#hasConnectedPlayers to ensure belows iterator#next is always okay.
                            apiAssociatedPlayer = serverLevel.getCraftServer().getPlayer(connectedPlayers.iterator().next());
                        }
                    }
                    final io.papermc.paper.event.block.VaultChangeStateEvent event = new io.papermc.paper.event.block.VaultChangeStateEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, pos),
                        apiAssociatedPlayer,
                        org.bukkit.craftbukkit.block.data.CraftBlockData.fromVanilla(oldVaultState, org.bukkit.block.data.type.Vault.State.class),
                        org.bukkit.craftbukkit.block.data.CraftBlockData.fromVanilla(newVaultState, org.bukkit.block.data.type.Vault.State.class)
                    );
                    if (!event.callEvent()) return;
                    // Paper end - Vault API
        """);
        source.insert("before VaultBlockEntity/Server/cycleDisplayItemFromLootTable(ServerLevel, VaultState, VaultConfig, VaultSharedData, BlockPos)/use displayItem", """
                        // CraftBukkit start
                        org.bukkit.event.block.VaultDisplayItemEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callVaultDisplayItemEvent(serverLevel, pos, displayItem);
                        if (event.isCancelled()) return;
                        displayItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDisplayItem());
                        // CraftBukkit end
        """);
        source.insert("before VaultBlockEntity/Server/unlock(ServerLevel, BlockState, BlockPos, VaultConfig, VaultServerData, VaultSharedData, List<ItemStack>)/call setItemsToEject", """
                    // Paper start - Vault API
                    unlock(serverLevel, blockState, pos, config, serverData, sharedData, itemsToEject, null);
                }

                private static void unlock(
                    final ServerLevel serverLevel,
                    final BlockState blockState,
                    final BlockPos pos,
                    final VaultConfig config,
                    final VaultServerData serverData,
                    final VaultSharedData sharedData,
                    final List<ItemStack> itemsToEject,
                    final @Nullable Player associatedPlayer
                ) {
                    // Paper end - Vault API
        """);
        source.replace("VaultBlockEntity/Server/unlock(ServerLevel, BlockState, BlockPos, VaultConfig, VaultServerData, VaultSharedData, List<ItemStack>)/call setValue", """
                    setVaultState(serverLevel, pos, blockState, blockState.setValue(VaultBlock.STATE, VaultState.UNLOCKING), config, sharedData, associatedPlayer); // Paper - Vault API
        """);
    }
}
