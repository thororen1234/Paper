package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.vault;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VaultServerData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VaultServerData/addToRewardedPlayers(Player)/call add", """
            // Paper start - Vault API
                addToRewardedPlayers(player.getUUID());
            }
            public boolean addToRewardedPlayers(final java.util.UUID player) {
                final boolean removed = this.rewardedPlayers.add(player);
            // Paper end - Vault API
        """);
        source.insert("after VaultServerData/addToRewardedPlayers(Player)/call markChanged", "        return removed; // Paper - Vault API\n");
        source.insert("after VaultServerData/ejectionProgress()", """

            // Paper start - Vault API
            public boolean removeFromRewardedPlayers(final UUID uuid) {
                if (this.rewardedPlayers.remove(uuid)) {
                    this.markChanged();
                    return true;
                }

                return false;
            }
            // Paper end - Vault API
        """);
    }
}
