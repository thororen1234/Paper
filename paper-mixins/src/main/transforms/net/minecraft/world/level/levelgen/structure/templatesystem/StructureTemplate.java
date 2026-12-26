package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureTemplate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after StructureTemplate/author", """
            // CraftBukkit start - data containers
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer persistentDataContainer = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(StructureTemplate.DATA_TYPE_REGISTRY);
            // CraftBukkit end
        """);
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/level", """
                ServerLevelAccessor level, // Paper - make non-final
        """);
        source.insert("before StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call blocks", """
                // CraftBukkit start
                // We only want the TransformerLevelAccessor at certain locations because in here are many "block update" calls that shouldn't be transformed
                ServerLevelAccessor wrappedAccessor = level;
                org.bukkit.craftbukkit.util.CraftStructureTransformer structureTransformer = null;
                if (wrappedAccessor instanceof org.bukkit.craftbukkit.util.TransformerLevelAccessor transformerAccessor) {
                    level = transformerAccessor.getDelegate();
                    structureTransformer = transformerAccessor.getStructureTransformer();
                    // The structureTransformer is not needed if we can not transform blocks therefore we can save a little bit of performance doing this
                    if (structureTransformer != null && !structureTransformer.canTransformBlocks()) {
                        structureTransformer = null;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call setBlock [2/3]", """
                                // CraftBukkit start
                                if (structureTransformer != null) {
                                    org.bukkit.craftbukkit.block.CraftBlockState craftBlockState = (org.bukkit.craftbukkit.block.CraftBlockState) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(level, blockPos, state, null);
                                    if (blockInfo.nbt != null && craftBlockState instanceof org.bukkit.craftbukkit.block.CraftBlockEntityState<?> entityState) {
                                        entityState.loadData(blockInfo.nbt);
                                        if (craftBlockState instanceof org.bukkit.craftbukkit.block.CraftLootable<?> craftLootable) {
                                            craftLootable.setSeed(random.nextLong());
                                        }
                                    }
                                    craftBlockState = structureTransformer.transformCraftState(craftBlockState);
                                    state = craftBlockState.getHandle();
                                    blockInfo = new StructureTemplate.StructureBlockInfo(blockPos, state, (craftBlockState instanceof org.bukkit.craftbukkit.block.CraftBlockEntityState<?> craftBlockEntityState ? craftBlockEntityState.getSnapshotNBT() : null));
                                }
                                // CraftBukkit end
        """);
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/use SharedConstants", """
                                            if (structureTransformer == null && !SharedConstants.DEBUG_STRUCTURE_EDIT_MODE && blockEntity instanceof RandomizableContainer) { // CraftBukkit - only process if don't have a transformer access (Was already set above) - SPIGOT-7520: Use structureTransformer as check, so that it is the same as above
        """);
        source.insert("before StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call setChanged", """
                                        if (!(level instanceof net.minecraft.world.level.WorldGenLevel)) { // Paper - Fix NBT pieces overriding a block entity during worldgen deadlock
        """);
        source.insert("after StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call setChanged", """
                                        } // Paper - Fix NBT pieces overriding a block entity during worldgen deadlock
        """);
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/use level [18/18]", """
                                wrappedAccessor, // CraftBukkit
        """);
        source.insert("after StructureTemplate/placeEntities(ServerLevelAccessor, BlockPos, Mirror, Rotation, BlockPos, BoundingBox, boolean, ProblemReporter)/enhanced_for_loop", """

        """);
        source.replace("StructureTemplate/createEntityIgnoreException(ProblemReporter, ServerLevelAccessor, CompoundTag)/try", """
                // CraftBukkit start
                // try {
                    return EntityType.create(TagValueInput.create(reporter, level.registryAccess(), tag), level.getLevel(), new EntitySpawnRequest(EntitySpawnReason.STRUCTURE, false), true); // Paper - Don't fire sync event during generation
                // } catch (Exception ignored) {
                //     return Optional.empty();
                // }
                // CraftBukkit end
        """);
        source.insert("before StructureTemplate/save(CompoundTag)/call addCurrentDataVersion", """
                // CraftBukkit start - PDC
                if (!this.persistentDataContainer.isEmpty()) {
                    tag.put("BukkitValues", this.persistentDataContainer.toTagCompound());
                }
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after StructureTemplate/load(HolderGetter<Block>, CompoundTag)/call forEach", """
                    // CraftBukkit start - PDC
                    if (tag.get("BukkitValues") instanceof CompoundTag compoundTag) {
                        this.persistentDataContainer.putAll(compoundTag);
                    }
                    // CraftBukkit end
            """);
            source.replace("StructureTemplate/Palette/call newHashMap", """
                    private final Map<Block, List<StructureTemplate.StructureBlockInfo>> cache = Maps.newConcurrentMap(); // Paper - Fix CME due to this collection being shared across threads
            """);
        } else {
            source.insert("after StructureTemplate/loadFrom(HolderGetter<Block>, CompoundTag)/call forEach", """
                    // CraftBukkit start - PDC
                    if (tag.get("BukkitValues") instanceof CompoundTag compoundTag) {
                        this.persistentDataContainer.putAll(compoundTag);
                    }
                    // CraftBukkit end
            """);
        }
    }
}
