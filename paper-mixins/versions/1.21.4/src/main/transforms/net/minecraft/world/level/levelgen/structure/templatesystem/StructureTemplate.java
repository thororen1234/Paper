package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureTemplate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access DiscreteVoxelShape", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
        import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
        // CraftBukkit end
        """);
        source.insert("after StructureTemplate/author", """
            // CraftBukkit start - data containers
            private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
            public CraftPersistentDataContainer persistentDataContainer = new CraftPersistentDataContainer(StructureTemplate.DATA_TYPE_REGISTRY);
            // CraftBukkit end
        """);
        source.insert("before StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/list", """
                    // CraftBukkit start
                    // We only want the TransformerGeneratorAccess at certain locations because in here are many "block update" calls that shouldn't be transformed
                    ServerLevelAccessor wrappedAccess = serverLevel;
                    org.bukkit.craftbukkit.util.CraftStructureTransformer structureTransformer = null;
                    if (wrappedAccess instanceof org.bukkit.craftbukkit.util.TransformerGeneratorAccess transformerAccess) {
                        serverLevel = transformerAccess.getHandle();
                        structureTransformer = transformerAccess.getStructureTransformer();
                        // The structureTransformer is not needed if we can not transform blocks therefore we can save a little bit of performance doing this
                        if (structureTransformer != null && !structureTransformer.canTransformBlocks()) {
                            structureTransformer = null;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call tryClear", """
                                    // Paper start - Fix NBT pieces overriding a block entity during worldgen deadlock
                                    if (!(serverLevel instanceof net.minecraft.world.level.WorldGenLevel)) {
                                        Clearable.tryClear(blockEntity);
                                    }
                                    // Paper end - Fix NBT pieces overriding a block entity during worldgen deadlock
        """);
        source.insert("before StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/if [5/22]", """
                                // CraftBukkit start
                                if (structureTransformer != null) {
                                    org.bukkit.craftbukkit.block.CraftBlockState craftBlockState = (org.bukkit.craftbukkit.block.CraftBlockState) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(serverLevel, blockPos, blockState, null);
                                    if (structureBlockInfo.nbt != null && craftBlockState instanceof org.bukkit.craftbukkit.block.CraftBlockEntityState<?> entityState) {
                                        entityState.loadData(structureBlockInfo.nbt);
                                        if (craftBlockState instanceof org.bukkit.craftbukkit.block.CraftLootable<?> craftLootable) {
                                            craftLootable.setSeed(random.nextLong());
                                        }
                                    }
                                    craftBlockState = structureTransformer.transformCraftState(craftBlockState);
                                    blockState = craftBlockState.getHandle();
                                    structureBlockInfo = new StructureTemplate.StructureBlockInfo(blockPos, blockState, (craftBlockState instanceof org.bukkit.craftbukkit.block.CraftBlockEntityState<?> craftBlockEntityState ? craftBlockEntityState.getSnapshotNBT() : null));
                                }
                                // CraftBukkit end

        """);
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/use RandomizableContainer", """
                                            if (structureTransformer == null && blockEntity instanceof RandomizableContainer) { // CraftBukkit - only process if don't have a transformer access (Was already set above) - SPIGOT-7520: Use structureTransformer as check, so that it is the same as above
        """);
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call setChanged", """
                                        // Paper start - Fix NBT pieces overriding a block entity during worldgen deadlock
                                        if (!(serverLevel instanceof net.minecraft.world.level.WorldGenLevel)) {
                                            blockEntity.setChanged();
                                        }
                                        // Paper end - Fix NBT pieces overriding a block entity during worldgen deadlock
        """);
        source.replace("after StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/access placeEntities", "after StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/use serverLevel [19/19]", """
                                wrappedAccess, // CraftBukkit
        """);
        source.replace("head StructureTemplate/createEntityIgnoreException(ServerLevelAccessor, CompoundTag)", "tail StructureTemplate/createEntityIgnoreException(ServerLevelAccessor, CompoundTag)", """
                // CraftBukkit start
                // try {
                return EntityType.create(tag, level.getLevel(), EntitySpawnReason.STRUCTURE, true); // Paper - Don't fire sync event during generation
                // } catch (Exception var3) {
                //     return Optional.empty();
                // }
                // CraftBukkit end
        """);
        source.insert("before StructureTemplate/save(CompoundTag)/return", """
                // CraftBukkit start - PDC
                if (!this.persistentDataContainer.isEmpty()) {
                    tag.put("BukkitValues", this.persistentDataContainer.toTagCompound());
                }
                // CraftBukkit end
        """);
        source.insert("tail StructureTemplate/load(HolderGetter<Block>, CompoundTag)", """

                // CraftBukkit start - PDC
                if (tag.get("BukkitValues") instanceof CompoundTag compoundTag) {
                    this.persistentDataContainer.putAll(compoundTag);
                }
                // CraftBukkit end
        """);
        source.replace("StructureTemplate/Palette/cache", """
                private final Map<Block, List<StructureTemplate.StructureBlockInfo>> cache = Maps.newConcurrentMap(); // Paper - Fix CME due to this collection being shared across threads
        """);
    }
}
