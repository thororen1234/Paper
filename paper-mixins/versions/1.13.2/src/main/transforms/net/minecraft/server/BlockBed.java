package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/call getBiome", """
                    // CraftBukkit - moved world and biome check into EntityHuman
                    if (true || world.worldProvider.canRespawn() && world.getBiome(blockposition) != Biomes.NETHER) {
        """);
        source.insert("after BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [8/9]", """
                            // CraftBukkit start - handling bed explosion from below here
                            else if (entityhuman_enumbedresult == EntityHuman.EnumBedResult.NOT_POSSIBLE_HERE) {
                                this.explodeBed(iblockdata, world, blockposition);
                            }
                            // CraftBukkit end
        """);
        source.insert("after BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [7/9]", """
                        // CraftBukkit start - moved bed explosion into separate method
        """);
        source.insert("after BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/block [6/15]", """
                        return true;
                    }
                }
            }

            private boolean explodeBed(IBlockData iblockdata, World world, BlockPosition blockposition) {
        """);
        source.replace("tail BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/block [14/15]", "tail BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)", """
                        // CraftBukkit end
        """);
        source.insert("before BlockBed/a(IBlockAccess, BlockPosition, int)/j", """
                // Paper start - replace whole method
                return findSafePosition((World)iblockaccess, enumdirection, blockposition);
            }
                /* // Paper comment out
        """);
        source.insert("tail BlockBed/a(IBlockAccess, BlockPosition, int)", """
            }*/ // Paper comment out

            private static BlockPosition findSafePosition(World world, EnumDirection updirection, BlockPosition blockposition){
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
                boolean foundPosition;
                for (int r = 1; r <= radius; r++) {
                    int h = 0;
                    while (h <= 1) {
                        int numIterated = 0;
                        for (int index = (int)(Math.random() * corePosition.length); numIterated < corePosition.length; index = (index+1) % corePosition.length) {
                            numIterated++;

                            pos = corePosition[index].add(0, h, 0);
                            foundPosition = isSafeRespawn(world, pos);
                            if (foundPosition) {
                                return pos;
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

                                foundPosition = isSafeRespawn(world, pos);
                                if (foundPosition) {
                                    return pos;
                                }
                            }
                        }
                        switch (h) {
                            case -1:
                                h = 1;
                                break;
                            case 0:
                                h = -1;
                                break;
                            case 1:
                                h = Integer.MAX_VALUE;
                                break;
                        }
                    }
                    for (int index = 0; index < corePosition.length; index++) {
                        EnumDirection tmp = corePositionOutDirection[index];
                        corePosition[index] = corePosition[index].add(tmp.getAdjacentX(), 0, tmp.getAdjacentZ());
                    }
                }
                return null;
        """);
        source.insert("after BlockBed/a(IBlockAccess, BlockPosition, int)", """
            // Paper end
        """);
        source.insert("before BlockBed/a(IBlockAccess, BlockPosition)", """
            protected static boolean isSafeRespawn(IBlockAccess iblockaccess, BlockPosition blockposition) { // Paper - OBFHELPER + behavior improvement
                return a(iblockaccess, blockposition) && iblockaccess.getType(blockposition.down()).getMaterial().isBuildable(); // Paper - ensure solid block
            }
        """);
    }
}
