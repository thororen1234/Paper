package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.EntityPlayerEdits;

public final class EntityPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityPlayer", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.WeatherType;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.InventoryType;
        import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
        // CraftBukkit end

        """);
        source.replace("after EntityPlayer/bH", "after EntityPlayer/locale", """
            public String locale = "en_US"; // Spigot
        """);
        source.insert("before EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """
            // CraftBukkit start
            public String displayName;
            public IChatBaseComponent listName;
            public org.bukkit.Location compassTarget;
            public int newExp = 0;
            public int newLevel = 0;
            public int newTotalExp = 0;
            public boolean keepLevel = false;
            public double maxHealthCache;
            public boolean joining = true;
            // CraftBukkit end
            // Spigot start
            public boolean collidesWithEntities = true;
            public int viewDistance; // PaperSpigot - Player view distance API
            private int containerUpdateDelay; // PaperSpigot

            @Override
            public boolean ad()
            {
                return this.collidesWithEntities && super.ad(); // (first !this.isDead near bottom of EntityLiving)
            }

            @Override
            public boolean ae()
            {
                return this.collidesWithEntities && super.ae(); // (second !this.isDead near bottom of EntityLiving)
            }
            // Spigot end

        """);
        source.insert("after EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)/call super", """
                this.viewDistance = world.spigotConfig.viewDistance; // PaperSpigot - Player view distance API
        """);
        source.insert("tail EntityPlayer/<init>(MinecraftServer, WorldServer, GameProfile, PlayerInteractManager)", """
                // CraftBukkit start
                this.displayName = this.getName();
                // this.canPickUpLoot = true; TODO
                this.maxHealthCache = this.getMaxHealth();
                // CraftBukkit end
        """);
        source.insert("tail EntityPlayer/a(NBTTagCompound)", """
                this.getBukkitEntity().readExtraData(nbttagcompound); // CraftBukkit
        """);
        source.insert("tail EntityPlayer/b(NBTTagCompound)", """

                this.getBukkitEntity().setExtraData(nbttagcompound); // CraftBukkit
        """);
        EntityPlayerEdits.selectFallbackWorld(source);
        source.insert("head EntityPlayer/t_()", """
                // CraftBukkit start
                if (this.joining) {
                    this.joining = false;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityPlayer/t_()/if [1/11]", "after EntityPlayer/t_()/call b", """
        \s\s\s\s\s\s\s\s
                // PaperSpigot start - Configurable container update tick rate
                if (--containerUpdateDelay <= 0) {
                    this.activeContainer.b();
                    containerUpdateDelay = world.paperSpigotConfig.containerUpdateTickRate;
                }
                // PaperSpigot end
        """);
        source.replace("before EntityPlayer/t_()/block [7/20]", "before EntityPlayer/t_()/chunkcoordintpair", """
                    while (iterator1.hasNext() && arraylist.size() < this.world.spigotConfig.maxBulkChunk) { // Spigot
        """);
        source.replace("EntityPlayer/t_()/plus", """
                                    arraylist1.addAll(chunk.tileEntities.values()); // CraftBukkit - Get tile entities directly from the chunk instead of the world
        """);
        source.insert("before EntityPlayer/l()/conditional_or", """
                    // CraftBukkit - Optionally scale health
        """);
        source.replace("after EntityPlayer/l()/conditional_or", "after EntityPlayer/l()/new PacketPlayOutUpdateHealth", """
                        this.playerConnection.sendPacket(new PacketPlayOutUpdateHealth(this.getBukkitEntity().getScaledHealth(), this.foodData.getFoodLevel(), this.foodData.getSaturationLevel()));
        """);
        source.insert("after EntityPlayer/l()/while_loop", """
                        // CraftBukkit - Update ALL the scores!
                        this.world.getServer().getScoreboardManager().updateAllScoresForList(IScoreboardCriteria.g, this.getName(), com.google.common.collect.ImmutableList.of(this));
        """);
        source.insert("after EntityPlayer/l()/if [4/6]", """
                    // CraftBukkit start - Force max health updates
                    if (this.maxHealthCache != this.getMaxHealth()) {
                        this.getBukkitEntity().updateScaledHealth();
                    }
                    // CraftBukkit end
        """);
        EntityPlayerEdits.fireLevelChangeEvent(source, "before EntityPlayer/l()/catch");
        source.replace("head EntityPlayer/die(DamageSource)", "after EntityPlayer/die(DamageSource)/scoreboardteambase", """
                // CraftBukkit start - fire PlayerDeathEvent
                if (this.dead) {
                    return;
                }
                java.util.List<org.bukkit.inventory.ItemStack> loot = new java.util.ArrayList<org.bukkit.inventory.ItemStack>();
                boolean keepInventory = this.world.getGameRules().getBoolean("keepInventory");
        """);
        source.replace("before EntityPlayer/die(DamageSource)/conditional_and", "tail EntityPlayer/die(DamageSource)/block [5/10]", """
                if (!keepInventory) {
                    for (int i = 0; i < this.inventory.items.length; ++i) {
                        if (this.inventory.items[i] != null) {
                            loot.add(CraftItemStack.asCraftMirror(this.inventory.items[i]));
        """);
        source.replace("after EntityPlayer/die(DamageSource)/if [3/6]", "after EntityPlayer/die(DamageSource)/call sendMessage", """
                    }

                    for (int i = 0; i < this.inventory.armor.length; ++i) {
                        if (this.inventory.armor[i] != null) {
                            loot.add(CraftItemStack.asCraftMirror(this.inventory.armor[i]));
                        }
        """);
        source.replace("before EntityPlayer/die(DamageSource)/logical_complement", "after EntityPlayer/die(DamageSource)/call n", """
                IChatBaseComponent chatmessage = this.bs().b();

                String deathmessage = chatmessage.c();
                org.bukkit.event.entity.PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, loot, deathmessage, keepInventory);

                String deathMessage = event.getDeathMessage();

                if (deathMessage != null && deathMessage.length() > 0 && this.world.getGameRules().getBoolean("showDeathMessages")) { // TODO: allow plugins to override?
                    if (deathMessage.equals(deathmessage)) {
                        this.server.getPlayerList().sendMessage(chatmessage);
                    } else {
                        this.server.getPlayerList().sendMessage(org.bukkit.craftbukkit.util.CraftChatMessage.fromString(deathMessage));
                    }
        """);
        source.replace("before EntityPlayer/die(DamageSource)/collection", "before EntityPlayer/die(DamageSource)/iterator", """
                // we clean the player's inventory after the EntityDeathEvent is called so plugins can get the exact state of the inventory.
                if (!event.getKeepInventory()) {
                    for (int i = 0; i < this.inventory.items.length; ++i) {
                        this.inventory.items[i] = null;
                    }

                    for (int i = 0; i < this.inventory.armor.length; ++i) {
                        this.inventory.armor[i] = null;
                    }
                }

                this.closeInventory();
                this.setSpectatorTarget(this); // Remove spectated target
                // CraftBukkit end

                // CraftBukkit - Get our scores instead
                Collection collection = this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.d, this.getName(), new java.util.ArrayList<ScoreboardScore>());
        """);
        source.replace("before EntityPlayer/die(DamageSource)/call next", "after EntityPlayer/die(DamageSource)/call getName", """
                    ScoreboardScore scoreboardscore = (ScoreboardScore) iterator.next(); // CraftBukkit - Use our scores instead
        """);
        source.replace("head EntityPlayer/cr()", "tail EntityPlayer/cr()", """
                // CraftBukkit - this.server.getPvP() -> this.world.pvpMode
                return this.world.pvpMode;
        """);
        source.replace("head EntityPlayer/c(int)", "before EntityPlayer/c(int)/access D", """
                // PaperSpigot start - Allow configurable end portal credits
                boolean endPortal = this.dimension == 1 && i == 1;
                if (endPortal) {
        """);
        source.replace("before EntityPlayer/c(int)/call kill", "after EntityPlayer/c(int)/call sendPacket", """
                    if (!world.paperSpigotConfig.disableEndCredits) {
                        this.world.kill(this);
                        this.viewingCredits = true;
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(4, 0.0F));
                    }
                // PaperSpigot end
        """);
        source.insert("before EntityPlayer/c(int)/blockposition", """
                        // CraftBukkit start - Rely on custom portal management
                        /*
        """);
        source.insert("tail EntityPlayer/c(int)/block [4/6]", """
                        */
                        // CraftBukkit end
        """);
        source.insert("after EntityPlayer/c(int)/if [2/3]", """
                }
        """);
        source.replace("EntityPlayer/c(int)/call getPlayerList", """
                // PaperSpigot start - Allow configurable end portal credits
                if (!endPortal || world.paperSpigotConfig.disableEndCredits) {
                    // CraftBukkit start
                    TeleportCause cause = (endPortal || (this.dimension == 1 || i == 1)) ? TeleportCause.END_PORTAL : TeleportCause.NETHER_PORTAL;
                    this.server.getPlayerList().changeDimension(this, i, cause);
                    // CraftBukkit end
        """);
        source.insert("after EntityPlayer/c(int)/if [1/3]", """
                // PaperSpigot end
        """);
        source.insert("head EntityPlayer/a(boolean, boolean, boolean)", """
                if (!this.sleeping) return; // CraftBukkit - Can't leave bed if not in one!
        """);
        source.replace("before EntityPlayer/mount(Entity)/if", "after EntityPlayer/mount(Entity)/not_equal_to", """
                if (this.vehicle != entity1) { // CraftBukkit
        """);
        source.replace("before EntityPlayer/nextContainerCounter()", "head EntityPlayer/nextContainerCounter()", """
            public int nextContainerCounter() { // CraftBukkit - private void -> public int
        """);
        source.insert("tail EntityPlayer/nextContainerCounter()", """
                return containerCounter; // CraftBukkit
        """);
        source.insert("head EntityPlayer/openTileEntity(ITileEntityContainer)", """
                // CraftBukkit start - Inventory open hook
                Container container = CraftEventFactory.callInventoryOpenEvent(this, itileentitycontainer.createContainer(this.inventory, this));
                if (container == null) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityPlayer/openTileEntity(ITileEntityContainer)/call sendPacket", "after EntityPlayer/openTileEntity(ITileEntityContainer)/call createContainer", """
                this.activeContainer = container; // CraftBukkit
        """);
        source.insert("head EntityPlayer/openContainer(IInventory)", """
                // CraftBukkit start - Inventory open hook
                // Copied from below
                boolean cancelled = false;
                if (iinventory instanceof ITileInventory) {
                    ITileInventory itileinventory = (ITileInventory) iinventory;
                    cancelled = itileinventory.r_() && !this.a(itileinventory.i()) && !this.isSpectator();
                }

                Container container;
                if (iinventory instanceof ITileEntityContainer) {
                    container = ((ITileEntityContainer)iinventory).createContainer(this.inventory, this);
                } else {
                    container = new ContainerChest(this.inventory, iinventory, this);
                }
                container = CraftEventFactory.callInventoryOpenEvent(this, container, cancelled);
                if (container == null && !cancelled) { // Let pre-cancelled events fall through
                    iinventory.closeContainer(this);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("EntityPlayer/openContainer(IInventory)/call a", """
                    if (itileinventory.r_() && !this.a(itileinventory.i()) && !this.isSpectator() && container == null) { // CraftBukkit - allow plugins to uncancel the lock
        """);
        source.insert("before EntityPlayer/openContainer(IInventory)/return", """

                        iinventory.closeContainer(this); // CraftBukkit
        """);
        source.replace("after EntityPlayer/openContainer(IInventory)/call getContainerName", "after EntityPlayer/openContainer(IInventory)/call createContainer", """
                    this.activeContainer = container; // CraftBukkit
        """);
        source.replace("EntityPlayer/openContainer(IInventory)/new ContainerChest", """
                    this.activeContainer = container; // CraftBukkit
        """);
        source.insert("head EntityPlayer/openTrade(IMerchant)", """
                // CraftBukkit start - Inventory open hook
                Container container = CraftEventFactory.callInventoryOpenEvent(this, new ContainerMerchant(this.inventory, imerchant, this.world));
                if (container == null) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("EntityPlayer/openTrade(IMerchant)/new ContainerMerchant", """
                this.activeContainer = container; // CraftBukkit
        """);
        source.insert("head EntityPlayer/openHorseInventory(EntityHorse, IInventory)", """
                // CraftBukkit start - Inventory open hook
                Container container = CraftEventFactory.callInventoryOpenEvent(this, new ContainerHorse(this.inventory, iinventory, entityhorse, this));
                if (container == null) {
                    iinventory.closeContainer(this);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityPlayer/openHorseInventory(EntityHorse, IInventory)/call getId", "after EntityPlayer/openHorseInventory(EntityHorse, IInventory)/new ContainerHorse", """
                this.activeContainer = container;
        """);
        source.insert("tail EntityPlayer/a(Container, List<ItemStack>)", """
                // CraftBukkit start - Send a Set Slot to update the crafting result slot
                if (java.util.EnumSet.of(InventoryType.CRAFTING,InventoryType.WORKBENCH).contains(container.getBukkitView().getType())) {
                    this.playerConnection.sendPacket(new PacketPlayOutSetSlot(container.windowId, 0, container.getSlot(0).getItem()));
                }
                // CraftBukkit end
        """);
        source.insert("head EntityPlayer/closeInventory()", """
                CraftEventFactory.handleInventoryCloseEvent(this); // CraftBukkit
        """);
        source.insert("tail EntityPlayer/triggerHealthUpdate()", """
                this.lastSentExp = -1; // CraftBukkit - Added to reset
        """);
        EntityPlayerEdits.sendMultilineMessages(source);
        source.insert("head EntityPlayer/a(WorldSettings.EnumGamemode)", """
                getBukkitEntity().setGameMode(org.bukkit.GameMode.getByValue(worldsettings_enumgamemode.getId()));
                /* CraftBukkit start - defer to our setGameMode
        """);
        source.insert("tail EntityPlayer/a(WorldSettings.EnumGamemode)", """
                // CraftBukkit end */
        """);
        source.replace("head EntityPlayer/a(int, String)", "after EntityPlayer/a(int, String)/call ae", """
                /* CraftBukkit start
                if ("seed".equals(s) && !this.server.ad()) {
        """);
        source.insert("tail EntityPlayer/a(int, String)", """
                */
                if ("@".equals(s)) {
                    return getBukkitEntity().hasPermission("minecraft.command.selector");
                }
                return true;
                // CraftBukkit end
        """);
        source.insert("head EntityPlayer/a(PacketPlayInSettings)", """
                // PaperSpigot start - Add PlayerLocaleChangeEvent
                String oldLocale = this.locale;
        """);
        source.insert("after EntityPlayer/a(PacketPlayInSettings)/call a", """
                if (!this.locale.equals(oldLocale)) {
                    CraftEventFactory.callPlayerLocaleChangeEvent(this, oldLocale, this.locale);
                }
                // PaperSpigot end
        """);
        source.replace("head EntityPlayer/getPlayerListName()", "tail EntityPlayer/getPlayerListName()", """
                return listName; // CraftBukkit
        """);
        EntityPlayerEdits.addPlayerTimeAndWeather(source);
    }
}
