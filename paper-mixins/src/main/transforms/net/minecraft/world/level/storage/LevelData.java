package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LevelData/RespawnData/pos()", """

                // Paper start
                /**
                 * Equals without checking dimension.
                 *
                 * @param other other object
                 * @return true if position and rotation are equal
                 */
                public boolean positionEquals(Object other) {
                    if (other == this) return true;
                    if (!(other instanceof LevelData.RespawnData otherRespawn)) return false;
                    return this.pos().equals(otherRespawn.pos())
                        && this.yaw == otherRespawn.yaw
                        && this.pitch == otherRespawn.pitch;
                }
                // Paper end
        """);
    }
}
