package io.papermc.paper.transforms.net.minecraft.network.syncher;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SynchedEntityData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SynchedEntityData/refresh(ServerPlayer)/list", """
                    List<SynchedEntityData.DataValue<?>> list = this.packAll(); // Paper - Update EVERYTHING not just not default
        """);
        source.insert("before SynchedEntityData/refresh(ServerPlayer)/call send", """
                        if (to.getBukkitEntity().canSee(this.entity.getBukkitEntity())) { // Paper
        """);
        source.insert("after SynchedEntityData/refresh(ServerPlayer)/call send", """
                        } // Paper
        """);
        source.replace("after SynchedEntityData/refresh(ServerPlayer)", "before SynchedEntityData/DataItem", """
            // CraftBukkit end
            // Paper start
            // We need to pack all as we cannot rely on "non default values" or "dirty" ones.
            // Because these values can possibly be desynced on the client.
            @Nullable
            private List<SynchedEntityData.DataValue<?>> packAll() {
                if (this.isEmpty()) {
                    return null;
                }

                List<SynchedEntityData.DataValue<?>> list = new ArrayList<>();
                for (DataItem<?> dataItem : this.itemsById.values()) {
                    list.add(dataItem.value());
                }

                return list;
            }

            // This method should only be used if the data of an entity could have became desynced
            // due to interactions on the client.
            public void resendPossiblyDesyncedEntity(ServerPlayer player) {
                if (this.entity.tracker == null) {
                    return;
                }

                net.minecraft.server.level.ServerEntity serverEntity = this.entity.tracker.serverEntity;
                if (player.getBukkitEntity().canSee(entity.getBukkitEntity())) {
                    serverEntity.sendPairingData(player.connection::send, player);
                }
            }
            // Paper end

        """);
    }
}
