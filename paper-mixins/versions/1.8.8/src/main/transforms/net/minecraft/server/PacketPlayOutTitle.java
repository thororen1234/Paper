package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutTitle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketPlayOutTitle/a", """
            private EnumTitleAction a;
        """);
        source.insert("tail PacketPlayOutTitle/<init>()", """
            // Paper start
            public net.md_5.bungee.api.chat.BaseComponent[] components;

            public PacketPlayOutTitle(EnumTitleAction action, net.md_5.bungee.api.chat.BaseComponent[] components, int fadeIn, int stay, int fadeOut) {
                this.a = action;
                this.components = components;
                this.c = fadeIn;
                this.d = stay;
                this.e = fadeOut;
            }
            // Paper end

        """);
        source.replace("before PacketPlayOutTitle/<init>(PacketPlayOutTitle.EnumTitleAction, IChatBaseComponent)", "head PacketPlayOutTitle/<init>(PacketPlayOutTitle.EnumTitleAction, IChatBaseComponent)", """
            public PacketPlayOutTitle(EnumTitleAction packetplayouttitle_enumtitleaction, IChatBaseComponent ichatbasecomponent) {
        """);
        source.replace("head PacketPlayOutTitle/<init>(int, int, int)", "tail PacketPlayOutTitle/<init>(int, int, int)", """
                this(EnumTitleAction.TIMES, (IChatBaseComponent) null, i, j, k);
        """);
        source.replace("before PacketPlayOutTitle/<init>(PacketPlayOutTitle.EnumTitleAction, IChatBaseComponent, int, int, int)", "head PacketPlayOutTitle/<init>(PacketPlayOutTitle.EnumTitleAction, IChatBaseComponent, int, int, int)", """
            public PacketPlayOutTitle(EnumTitleAction packetplayouttitle_enumtitleaction, IChatBaseComponent ichatbasecomponent, int i, int j, int k) {
        """);
        source.replace("head PacketPlayOutTitle/a(PacketDataSerializer)", "before PacketPlayOutTitle/a(PacketDataSerializer)/call d", """
                this.a = (EnumTitleAction) packetdataserializer.a(EnumTitleAction.class);
                if (this.a == EnumTitleAction.TITLE || this.a == EnumTitleAction.SUBTITLE) {
        """);
        source.replace("before PacketPlayOutTitle/a(PacketDataSerializer)/access TIMES", "before PacketPlayOutTitle/a(PacketDataSerializer)/access c", """
                if (this.a == EnumTitleAction.TIMES) {
        """);
        source.replace("after PacketPlayOutTitle/b(PacketDataSerializer)/type_cast", "after PacketPlayOutTitle/b(PacketDataSerializer)/access b", """
                if (this.a == EnumTitleAction.TITLE || this.a == EnumTitleAction.SUBTITLE) {
                    // Paper start
                    if (this.components != null) {
                        packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(components));
                    } else {
                        packetdataserializer.a(this.b);
                    }
                    // Paper end
        """);
        source.replace("before PacketPlayOutTitle/b(PacketDataSerializer)/access TIMES", "before PacketPlayOutTitle/b(PacketDataSerializer)/access c", """
                if (this.a == EnumTitleAction.TIMES) {
        """);
        source.insert("before PacketPlayOutTitle/a(PacketListener)", """
            // PaperSpigot start - fix compile error
            /*
        """);
        source.insert("after PacketPlayOutTitle/a(PacketListener)", """
            */
            // PaperSpigot end
        """);
        source.replace("before PacketPlayOutTitle/EnumTitleAction/a(String)", "before PacketPlayOutTitle/EnumTitleAction/a(String)/i", """
                public static EnumTitleAction a(String s) {
                    EnumTitleAction[] apacketplayouttitle_enumtitleaction = values();
        """);
        source.replace("after PacketPlayOutTitle/EnumTitleAction/a(String)/j", "after PacketPlayOutTitle/EnumTitleAction/a(String)/array_access", """
                        EnumTitleAction packetplayouttitle_enumtitleaction = apacketplayouttitle_enumtitleaction[j];
        """);
        source.replace("before PacketPlayOutTitle/EnumTitleAction/a(String)/access TITLE", "tail PacketPlayOutTitle/EnumTitleAction/a(String)", """
                    return EnumTitleAction.TITLE;
        """);
        source.replace("after PacketPlayOutTitle/EnumTitleAction/a()/i", "before PacketPlayOutTitle/EnumTitleAction/a()/j", """
                    EnumTitleAction[] apacketplayouttitle_enumtitleaction = values();
        """);
        source.replace("after PacketPlayOutTitle/EnumTitleAction/a()/k", "after PacketPlayOutTitle/EnumTitleAction/a()/packetplayouttitle_enumtitleaction", """
                        EnumTitleAction packetplayouttitle_enumtitleaction = apacketplayouttitle_enumtitleaction[k];
        """);
    }
}
