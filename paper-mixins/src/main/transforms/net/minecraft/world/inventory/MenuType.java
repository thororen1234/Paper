package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MenuType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MenuType/LECTERN", "    public static final MenuType<LecternMenu> LECTERN = register(\"lectern\", LecternMenu::new); // CraftBukkit\n");
    }
}
