package io.papermc.paper.transforms.net.minecraft.server.gui;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServerGui implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MinecraftServerGui/showFrameFor(DedicatedServer)/call addWindowListener", """
                // Paper start - Improve ServerGUI
                frame.setName("Minecraft server");
                try {
                    frame.setIconImage(javax.imageio.ImageIO.read(java.util.Objects.requireNonNull(MinecraftServerGui.class.getClassLoader().getResourceAsStream("logo.png"))));
                } catch (java.io.IOException ignore) {
                }
                // Paper end - Improve ServerGUI
        """);
        source.insert("before MinecraftServerGui/<init>(DedicatedServer)/call buildChatPanel", """
                    this.add(this.buildOnboardingPanel(), "North"); // Paper - Add onboarding message for initial server start
        """);
        source.replace("MinecraftServerGui/buildInfoPanel()/comp", """
                com.destroystokyo.paper.gui.GuiStatsComponent comp = new com.destroystokyo.paper.gui.GuiStatsComponent(this.server); // Paper - Make GUI graph fancier
        """);
        source.insert("before MinecraftServerGui/print(JTextArea, JScrollPane, String)", """
            private static final java.util.regex.Pattern ANSI = java.util.regex.Pattern.compile("\\\\e\\\\[[\\\\d;]*[^\\\\d;]"); // CraftBukkit // Paper
        """);
        source.replace("MinecraftServerGui/print(JTextArea, JScrollPane, String)/call getLength", """
                        document.insertString(document.getLength(), MinecraftServerGui.ANSI.matcher(line).replaceAll(""), null); // CraftBukkit
        """);
        source.insert("after MinecraftServerGui/print(JTextArea, JScrollPane, String)", """

            // Paper start - Add onboarding message for initial server start
            private JComponent buildOnboardingPanel() {
                String onboardingLink = "https://docs.papermc.io/paper/next-steps";
                JPanel jPanel = new JPanel();

                javax.swing.JLabel jLabel = new javax.swing.JLabel("If you need help setting up your server you can visit:");
                jLabel.setFont(MinecraftServerGui.MONOSPACED);

                javax.swing.JLabel link = new javax.swing.JLabel("<html><u> " + onboardingLink + "</u></html>");
                link.setFont(MinecraftServerGui.MONOSPACED);
                link.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
                link.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(final java.awt.event.MouseEvent e) {
                        try {
                            java.awt.Desktop.getDesktop().browse(java.net.URI.create(onboardingLink));
                        } catch (java.io.IOException exception) {
                            LOGGER.error("Unable to find a default browser. Please manually visit the website: " + onboardingLink, exception);
                        } catch (UnsupportedOperationException exception) {
                            LOGGER.error("This platform does not support the BROWSE action. Please manually visit the website: " + onboardingLink, exception);
                        } catch (SecurityException exception) {
                            LOGGER.error("This action has been denied by the security manager. Please manually visit the website: " + onboardingLink, exception);
                        }
                    }
                });

                jPanel.add(jLabel);
                jPanel.add(link);

                return jPanel;
            }
            // Paper end - Add onboarding message for initial server start
        """);
    }
}
