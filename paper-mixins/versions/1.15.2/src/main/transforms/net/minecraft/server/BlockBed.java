package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call getBiome", """
                    // CraftBukkit - moved world and biome check into EntityHuman
                    if (true || world.worldProvider.canRespawn() && world.getBiome(blockposition) != Biomes.NETHER) {
        """);
        source.insert("before BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call sleep", """
                            // CraftBukkit start
                            IBlockData finaliblockdata = iblockdata;
                            BlockPosition finalblockposition = blockposition;
                            // CraftBukkit end
        """);
        source.insert("after BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call sleep", """
                                // CraftBukkit start - handling bed explosion from below here
                                if (entityhuman_enumbedresult == EntityHuman.EnumBedResult.NOT_POSSIBLE_HERE) {
                                    this.explodeBed(finaliblockdata, world, finalblockposition);
                                } else
                                // CraftBukkit end
        """);
        source.insert("after BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/if [5/8]", """
                        // CraftBukkit start - moved bed explosion into separate method
        """);
        source.insert("after BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/block [6/13]", """
                        return EnumInteractionResult.SUCCESS;
                    }
                }
            }

            private EnumInteractionResult explodeBed(IBlockData iblockdata, World world, BlockPosition blockposition) {
        """);
        source.replace("tail BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/block [12/13]", "tail BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)", """
                        // CraftBukkit end
        """);
        source.insert("before BlockBed/a(EntityTypes<?>, IWorldReader, BlockPosition, int)/j", """
                // Paper start - configurable bed search radius
                if (entitytypes == EntityTypes.PLAYER) return findSafePosition(entitytypes, (World) iworldreader, enumdirection, blockposition);

        """);
        source.replace("before BlockBed/a(EntityTypes<?>, IWorldReader, BlockPosition)", "head BlockBed/a(EntityTypes<?>, IWorldReader, BlockPosition)", """
            private static Optional<Vec3D> findSafePosition(EntityTypes<?> entitytypes, World world, EnumDirection updirection, BlockPosition blockposition){
                int radius = world.paperConfig.bedSearchRadius;
                double angle = Math.PI / 2;
                int tmpX = (int)(updirection.getAdjacentX() * Math.cos(angle) - updirection.getAdjacentZ() * Math.sin(angle));
                int tmpZ = (int)(updirection.getAdjacentX() * Math.sin(angle) + updirection.getAdjacentZ() * Math.cos(angle));

                EnumDirection rightDirection = EnumDirection.a(tmpX, 0, tmpZ);
                EnumDirection downDirection = updirection.opposite();
                EnumDirection leftDirection = rightDirection.opposite();

                EnumDirection[] corePositionOutDirection = new EnumDirection[6];
                corePositionOutDirection[0] = updirection;
                corePositionOutDirection[1] = leftDirection;
                corePositionOutDirection[2] = leftDirection;
                corePositionOutDirection[3] = downDirection;
                corePositionOutDirection[4] = rightDirection;
                corePositionOutDirection[5] = rightDirection;

                BlockPosition[] corePosition = new BlockPosition[6];
                corePosition[0] = blockposition.add(updirection.getAdjacentX(), 0, updirection.getAdjacentZ());
                corePosition[1] = blockposition.add(leftDirection.getAdjacentX(), 0, leftDirection.getAdjacentZ());
                corePosition[2] = corePosition[1].add(downDirection.getAdjacentX(), 0, downDirection.getAdjacentZ());
                corePosition[3] = blockposition.add(2 * downDirection.getAdjacentX(), 0, 2 * downDirection.getAdjacentZ());
                corePosition[5] = blockposition.add(rightDirection.getAdjacentX(), 0, rightDirection.getAdjacentZ());
                corePosition[4] = corePosition[5].add(downDirection.getAdjacentX(), 0, downDirection.getAdjacentZ());

                BlockPosition[] tmpPosition = new BlockPosition[8];
                EnumDirection[] tmpPositionDirection = new EnumDirection[8];
                tmpPositionDirection[0] = rightDirection;
                tmpPositionDirection[1] = leftDirection;
                tmpPositionDirection[2] = updirection;
                tmpPositionDirection[3] = downDirection;
                tmpPositionDirection[4] = leftDirection;
                tmpPositionDirection[5] = rightDirection;
                tmpPositionDirection[6] = downDirection;
                tmpPositionDirection[7] = updirection;

                BlockPosition pos;
                Optional<Vec3D> vector;
                for (int r = 1; r <= radius; r++) {
                    int h = 0;
                    while (h <= 1) {
                        int numIterated = 0;
                        for (int index = (int)(Math.random() * corePosition.length); numIterated < corePosition.length; index = (index+1) % corePosition.length) {
                            numIterated++;

                            pos = corePosition[index].add(0, h, 0);
                            vector = isSafeRespawn(entitytypes, world, pos, 0);
                            if (vector.isPresent()) {
                                return vector;
                            }
                        }
                        tmpPosition[0] = corePosition[0].add(0, h, 0);
                        tmpPosition[1] = corePosition[0].add(0, h, 0);
                        tmpPosition[2] = corePosition[1].add(0, h, 0);
                        tmpPosition[3] = corePosition[2].add(0, h, 0);
                        tmpPosition[4] = corePosition[3].add(0, h, 0);
                        tmpPosition[5] = corePosition[3].add(0, h, 0);
                        tmpPosition[6] = corePosition[4].add(0, h, 0);
                        tmpPosition[7] = corePosition[5].add(0, h, 0);
                        for (int rr = 1; rr <= r; rr++){
                            numIterated = 0;
                            for (int index = (int)(Math.random() * tmpPosition.length); numIterated < tmpPosition.length; index = (index+1) % tmpPosition.length) {
                                numIterated++;
                                tmpPosition[index] = tmpPosition[index].add(tmpPositionDirection[index].getAdjacentX(), 0, tmpPositionDirection[index].getAdjacentZ());
                                pos = tmpPosition[index];

                                vector = isSafeRespawn(entitytypes, world, pos, 0);
                                if (vector.isPresent()) {
                                    return vector;
                                }
                            }
                        }
                        switch (h) {
                            case 0:
                                h = -1;
                                break;
                            case -1:
                                h = -2;
                                break;
                            case -2:
                                h = Integer.MAX_VALUE;
                                break;
                        }
                    }
                    for (int index = 0; index < corePosition.length; index++) {
                        EnumDirection tmp = corePositionOutDirection[index];
                        corePosition[index] = corePosition[index].add(tmp.getAdjacentX(), 0, tmp.getAdjacentZ());
                    }
                }
                return Optional.empty();
            }
            // Paper end

            // Paper start -- add maxBelow param
            protected static Optional<Vec3D> a(EntityTypes<?> entitytypes, IWorldReader iworldreader, BlockPosition blockposition) { return isSafeRespawn(entitytypes, iworldreader, blockposition, 2); }
            protected static Optional<Vec3D> isSafeRespawn(EntityTypes<?> entitytypes, IWorldReader iworldreader, BlockPosition blockposition, int maxBelow) {
            // Paper end
        """);
        source.replace("before BlockBed/a(EntityTypes<?>, IWorldReader, BlockPosition)/while_loop", "after BlockBed/a(EntityTypes<?>, IWorldReader, BlockPosition)/int_literal", """
                    while (blockposition_mutableblockposition.getY() >= 0 && blockposition.getY() - blockposition_mutableblockposition.getY() <= maxBelow && iworldreader.getType(blockposition_mutableblockposition).getCollisionShape(iworldreader, blockposition_mutableblockposition).isEmpty()) { // Paper -- configurable max distance to search below
        """);
    }
}
