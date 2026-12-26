package io.papermc.paper.transforms.net.minecraft.server.gui;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerGUI implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // Paper start
        import java.io.IOException;
        import java.util.Objects;
        import javax.imageio.ImageIO;
        // Paper end
        """);
        source.insert("before ServerGUI/a(DedicatedServer)/anonymous", """
                jframe.setName("Minecraft server"); // Paper

                // Paper start - Add logo as frame image
                try {
                    jframe.setIconImage(ImageIO.read(Objects.requireNonNull(ServerGUI.class.getClassLoader().getResourceAsStream("logo.png"))));
                } catch (IOException ignore) {
                }
                // Paper end

        """);
        source.replace("after ServerGUI/c()/jpanel", "after ServerGUI/c()/guistatscomponent", """
                com.destroystokyo.paper.gui.GuiStatsComponent guistatscomponent = new com.destroystokyo.paper.gui.GuiStatsComponent(this.c); // Paper
        """);
        source.insert("before ServerGUI/a(JTextArea, JScrollPane, String)", """
            private static final java.util.regex.Pattern ANSI = java.util.regex.Pattern.compile("\\\\x1B\\\\[([0-9]{1,2}(;[0-9]{1,2})*)?[m|K]"); // CraftBukkit
        """);
        source.replace("before ServerGUI/a(JTextArea, JScrollPane, String)/null_literal", "before ServerGUI/a(JTextArea, JScrollPane, String)/catch", """
                        document.insertString(document.getLength(), ANSI.matcher(s).replaceAll(""), (AttributeSet) null); // CraftBukkit
        """);
    }
}
