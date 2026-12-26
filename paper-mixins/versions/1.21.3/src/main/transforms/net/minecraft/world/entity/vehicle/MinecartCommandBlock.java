package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head MinecartCommandBlock/MinecartCommandBase/createCommandSourceStack()/block", "tail MinecartCommandBlock/MinecartCommandBase/createCommandSourceStack()", """
                    return new CommandSourceStack(this, MinecartCommandBlock.this.position(), MinecartCommandBlock.this.getRotationVector(), this.getLevel(), this.getLevel().paperConfig().commandBlocks.permissionsLevel, this.getName().getString(), MinecartCommandBlock.this.getDisplayName(), this.getLevel().getServer(), MinecartCommandBlock.this); // Paper - configurable command block perm level
        """);
    }
}
