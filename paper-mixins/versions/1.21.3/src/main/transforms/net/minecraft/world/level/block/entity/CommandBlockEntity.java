package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandBlockEntity/anonymous/createCommandSourceStack()/return", "tail CommandBlockEntity/anonymous/createCommandSourceStack()", """
                    return new CommandSourceStack(this, Vec3.atCenterOf(CommandBlockEntity.this.worldPosition), new Vec2(0.0F, enumdirection.toYRot()), this.getLevel(), this.getLevel().paperConfig().commandBlocks.permissionsLevel, this.getName().getString(), this.getName(), this.getLevel().getServer(), (Entity) null); // Paper - configurable command block perm level
        """);
    }
}
