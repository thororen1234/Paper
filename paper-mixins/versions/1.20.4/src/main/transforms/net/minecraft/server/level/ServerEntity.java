package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerEntity/<init>(ServerLevel, Entity, int, boolean, Consumer<Packet<?>>, Set<ServerPlayerConnection>)/call emptyList", """
                this.lastPassengers = com.google.common.collect.ImmutableList.of(); // Paper - optimize passenger checks
        """);
        source.replace("before ServerEntity/sendChanges()/if [3/26]", "before ServerEntity/sendChanges()/entityitemframe", """
                if (!this.trackedPlayers.isEmpty() && entity instanceof ItemFrame) { // Paper - Perf: Only tick item frames if players can see it
        """);
        source.replace("before ServerEntity/sendChanges()/if [5/26]", "after ServerEntity/sendChanges()/integer", """
                        if (this.level.paperConfig().maps.itemFrameCursorUpdateInterval > 0 && this.tickCount % this.level.paperConfig().maps.itemFrameCursorUpdateInterval == 0 && itemstack.getItem() instanceof MapItem) { // CraftBukkit - Moved this.tickCounter % 10 logic here so item frames do not enter the other blocks // Paper - Make item frame map cursor update interval configurable
                            Integer integer = entityitemframe.cachedMapId; // Paper - Perf: Cache map ids on item frames
        """);
        source.replace("after ServerEntity/sendChanges()/vec3d", "after ServerEntity/sendChanges()/flag1", """
                        // Paper start - reduce allocation of Vec3D here
                        Vec3 base = this.positionCodec.base;
                        double vec3d_dx = vec3d.x - base.x;
                        double vec3d_dy = vec3d.y - base.y;
                        double vec3d_dz = vec3d.z - base.z;
                        boolean flag1 = (vec3d_dx * vec3d_dx + vec3d_dy * vec3d_dy + vec3d_dz * vec3d_dz) >= 7.62939453125E-6D;
                        // Paper end - reduce allocation of Vec3D here
        """);
        source.replace("before ServerEntity/sendChanges()/if [11/26]", "before ServerEntity/sendChanges()/k", """
                        if (!(this.entity instanceof net.minecraft.world.entity.decoration.HangingEntity) || this.tickCount > 0 || this.entity instanceof AbstractArrow) { // Paper - Always update position to fix first-tick teleports
        """);
        source.replace("ServerEntity/sendChanges()/less_than_equal", """
                            if (!flag6 && this.teleportDelay <= 400 && !this.wasRiding && this.wasOnGround == this.entity.onGround()&& !(io.papermc.paper.configuration.GlobalConfiguration.get().collisions.sendFullPosForHardCollidingEntities && this.entity.hardCollides())) { // Paper - send full pos for hard colliding entities to prevent collision problems due to desync
        """);
        source.replace("ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/call of", """
                            // Paper start - prevent oversized data
                            final ItemStack sanitized = LivingEntity.sanitizeItemStack(itemstack.copy(), false);
                            list.add(Pair.of(enumitemslot, ((LivingEntity) this.entity).stripMeta(sanitized, false))); // Paper - Hide unnecessary item meta
                            // Paper end - prevent oversized data
        """);
    }
}
