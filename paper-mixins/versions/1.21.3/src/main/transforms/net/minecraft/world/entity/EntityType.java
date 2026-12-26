package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityType/spawn(ServerLevel, ItemStack, Player, BlockPos, EntitySpawnReason, boolean, boolean)/return", "tail EntityType/spawn(ServerLevel, ItemStack, Player, BlockPos, EntitySpawnReason, boolean, boolean)", """
                return this.spawn(world, stack, player, pos, spawnReason, alignPosition, invertY, spawnReason == EntitySpawnReason.DISPENSER ? org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DISPENSE_EGG : org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // Paper - use correct spawn reason for dispenser spawn eggs
        """);
        source.insert("before EntityType/spawn(ServerLevel, Consumer<T>, BlockPos, EntitySpawnReason, boolean, boolean, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/t0", """
                // Paper start - PreCreatureSpawnEvent
                com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                    io.papermc.paper.util.MCUtil.toLocation(worldserver, blockposition),
                    org.bukkit.craftbukkit.entity.CraftEntityType.minecraftToBukkit(this),
                    spawnReason
                );
                if (!event.callEvent()) {
                    return null;
                }
                // Paper end - PreCreatureSpawnEvent
        """);
        source.insert("before EntityType/updateCustomEntityTag(Level, Player, Entity, CustomData)/use nbt", """
                            // Paper start - filter out protected tags
                            if (player == null || !player.getBukkitEntity().hasPermission("minecraft.nbt.place")) {
                                nbt = nbt.update((compound) -> {
                                    for (net.minecraft.commands.arguments.NbtPathArgument.NbtPath tag : world.paperConfig().entities.spawning.filteredEntityTagNbtPaths) {
                                        tag.remove(compound);
                                    }
                                });
                            }
                            // Paper end - filter out protected tags

        """);
        source.insert("head EntityType/create(CompoundTag, Level, EntitySpawnReason)", """
            // Paper start - Don't fire sync event during generation
                return create(nbt, world, reason, false);
            }
            public static Optional<Entity> create(CompoundTag nbt, Level world, EntitySpawnReason reason, boolean generation) {
            // Paper end - Don't fire sync event during generation
        """);
        source.insert("before EntityType/create(CompoundTag, Level, EntitySpawnReason)/call load", """
                    if (generation) entity.generation = true; // Paper - Don't fire sync event during generation
        """);
        source.replace("head EntityType/by(CompoundTag)", "tail EntityType/by(CompoundTag)", """
                return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.tryParse(nbt.getString("id"))); // Paper - Validate ResourceLocation
        """);
        source.insert("head EntityType/loadEntitiesRecursive(List<? extends Tag>, Level, EntitySpawnReason)/anonymous", """
                    final java.util.Map<EntityType<?>, Integer> loadedEntityCounts = new java.util.HashMap<>(); // Paper - Entity load/save limit per chunk
        """);
        source.insert("before EntityType/loadEntitiesRecursive(List<? extends Tag>, Level, EntitySpawnReason)/anonymous/tryAdvance(Consumer<? super Entity>)/call accept", """
                                // Paper start - Entity load/save limit per chunk
                                final EntityType<?> entityType = entity.getType();
                                final int saveLimit = world.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
                                if (saveLimit > -1) {
                                    if (this.loadedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                                        return null;
                                    }
                                    this.loadedEntityCounts.merge(entityType, 1, Integer::sum);
                                }
                                // Paper end - Entity load/save limit per chunk
        """);
    }
}
