package io.papermc.paper.transforms.net.minecraft.server.gui;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServerGui implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // Paper start
        import java.io.IOException;
        import java.util.Objects;
        import javax.imageio.ImageIO;
        // Paper end
        """);
        source.insert("before MinecraftServerGui/showFrameFor(DedicatedServer)/anonymous", """
                jframe.setName("Minecraft server"); // Paper

                // Paper start - Add logo as frame image
                try {
                    jframe.setIconImage(ImageIO.read(Objects.requireNonNull(MinecraftServerGui.class.getClassLoader().getResourceAsStream("logo.png"))));
                } catch (IOException ignore) {
                }
                // Paper end

        """);
        source.replace("after MinecraftServerGui/buildInfoPanel()/jpanel", "before MinecraftServerGui/buildInfoPanel()/collection", """
                com.destroystokyo.paper.gui.GuiStatsComponent guistatscomponent = new com.destroystokyo.paper.gui.GuiStatsComponent(this.server); // Paper
        """);
    }
}
