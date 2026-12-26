package io.papermc.paper.transforms.net.minecraft.network.syncher;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SynchedEntityData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SynchedEntityData/isDirty", """
            // Paper start - Perf: array backed synched entity data
            private static final int DEFAULT_ENTRY_COUNT = 10;
            private static final int GROW_FACTOR = 8;
            private SynchedEntityData.DataItem<?>[] itemsArray = new SynchedEntityData.DataItem<?>[DEFAULT_ENTRY_COUNT];
            // Paper end - Perf: array backed synched entity data
        """);
        source.insert("tail SynchedEntityData/createDataItem(EntityDataAccessor<T>, T)", """
                // Paper start - Perf: array backed synched entity data
                if (this.itemsArray.length <= key.getId()) {
                    final int newSize = Math.min(key.getId() + GROW_FACTOR, MAX_ID_VALUE);

                    this.itemsArray = java.util.Arrays.copyOf(this.itemsArray, newSize);
                }

                this.itemsArray[key.getId()] = datawatcher_item;
                // Paper end - Perf: array backed synched entity data
        """);
        source.replace("SynchedEntityData/getItem(EntityDataAccessor<T>)/return", """
                // Paper start - Perf: array backed synched entity data
                final int id = key.getId();

                if (id < 0 || id >= this.itemsArray.length) {
                    return null;
                }

                return (DataItem<T>) this.itemsArray[id];
                // Paper end - Perf: array backed synched entity data
        """);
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

                if (player.getBukkitEntity().canSee(entity.getBukkitEntity())) {
                    net.minecraft.server.level.ServerEntity serverEntity = this.entity.tracker.serverEntity;

                    List<net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener>> list = new ArrayList<>();
                    serverEntity.sendPairingData(player, list::add);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundBundlePacket(list));
                }
            }

            // This method allows you to specifically resend certain data accessor keys to the client
            public void resendPossiblyDesyncedDataValues(List<EntityDataAccessor<?>> keys, ServerPlayer to) {
                if (!to.getBukkitEntity().canSee(this.entity.getBukkitEntity())) {
                    return;
                }
                List<SynchedEntityData.DataValue<?>> values = new ArrayList<>(keys.size());
                for (EntityDataAccessor<?> key : keys) {
                    SynchedEntityData.DataItem<?> synchedValue = this.getItem(key);
                    values.add(synchedValue.value());
                }

                to.connection.send(new ClientboundSetEntityDataPacket(this.entity.getId(), values));
            }
            // Paper end

        """);
    }
}
