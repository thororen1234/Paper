package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class PortalTravelAgentEdits {

    private PortalTravelAgentEdits() {
    }

    public static void verifyEndPortal(final Source source) {
        source.insert("before PortalTravelAgent/b(Entity, float)", """
            // use logic based on creation to verify end portal
            private BlockPosition findEndPortal(BlockPosition portal) {
                int i = portal.getX();
                int j = portal.getY() - 1;
                int k = portal.getZ();
                byte b0 = 1;
                byte b1 = 0;

                for (int l = -2; l <= 2; ++l) {
                    for (int i1 = -2; i1 <= 2; ++i1) {
                        for (int j1 = -1; j1 < 3; ++j1) {
                            int k1 = i + i1 * b0 + l * b1;
                            int l1 = j + j1;
                            int i2 = k + i1 * b1 - l * b0;
                            boolean flag = j1 < 0;

                            if (this.world.getType(new BlockPosition(k1, l1, i2)).getBlock() != (flag ? Blocks.OBSIDIAN : Blocks.AIR)) {
                                return null;
                            }
                        }
                    }
                }
                return new BlockPosition(i, j, k);
            }
            // CraftBukkit end

        """);
    }
}
