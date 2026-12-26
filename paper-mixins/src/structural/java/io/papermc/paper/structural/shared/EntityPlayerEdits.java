package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityPlayerEdits {

    private EntityPlayerEdits() {
    }

    public static void addPlayerTimeAndWeather(final Source source) {
        source.insert("tail EntityPlayer", """

            // CraftBukkit start - Add per-player time and weather.
            public long timeOffset = 0;
            public boolean relativeTime = true;

            public long getPlayerTime() {
                if (this.relativeTime) {
                    // Adds timeOffset to the current server time.
                    return this.world.getDayTime() + this.timeOffset;
                } else {
                    // Adds timeOffset to the beginning of this day.
                    return this.world.getDayTime() - (this.world.getDayTime() % 24000) + this.timeOffset;
                }
            }

            public WeatherType weather = null;

            public WeatherType getPlayerWeather() {
                return this.weather;
            }

            public void setPlayerWeather(WeatherType type, boolean plugin) {
                if (!plugin && this.weather != null) {
                    return;
                }

                if (plugin) {
                    this.weather = type;
                }

                if (type == WeatherType.DOWNFALL) {
                    this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(2, 0));
                } else {
                    this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(1, 0));
                }
            }

            private float pluginRainPosition;
            private float pluginRainPositionPrevious;

            public void updateWeather(float oldRain, float newRain, float oldThunder, float newThunder) {
                if (this.weather == null) {
                    // Vanilla
                    if (oldRain != newRain) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, newRain));
                    }
                } else {
                    // Plugin
                    if (pluginRainPositionPrevious != pluginRainPosition) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, pluginRainPosition));
                    }
                }

                if (oldThunder != newThunder) {
                    if (weather == WeatherType.DOWNFALL || weather == null) {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, newThunder));
                    } else {
                        this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, 0));
                    }
                }
            }

            public void tickWeather() {
                if (this.weather == null) return;

                pluginRainPositionPrevious = pluginRainPosition;
                if (weather == WeatherType.DOWNFALL) {
                    pluginRainPosition += 0.01;
                } else {
                    pluginRainPosition -= 0.01;
                }

                pluginRainPosition = MathHelper.a(pluginRainPosition, 0.0F, 1.0F);
            }

            public void resetPlayerWeather() {
                this.weather = null;
                this.setPlayerWeather(this.world.getWorldData().hasStorm() ? WeatherType.DOWNFALL : WeatherType.CLEAR, false);
            }

            @Override
            public String toString() {
                return super.toString() + "(" + this.getName() + " at " + this.locX + "," + this.locY + "," + this.locZ + ")";
            }

            public void reset() {
                float exp = 0;
                boolean keepInventory = this.world.getGameRules().getBoolean("keepInventory");

                if (this.keepLevel || keepInventory) {
                    exp = this.exp;
                    this.newTotalExp = this.expTotal;
                    this.newLevel = this.expLevel;
                }

                this.setHealth(this.getMaxHealth());
                this.fireTicks = 0;
                this.fallDistance = 0;
                this.foodData = new FoodMetaData(this);
                this.expLevel = this.newLevel;
                this.expTotal = this.newTotalExp;
                this.exp = 0;
                this.deathTicks = 0;
                this.removeAllEffects();
                this.updateEffects = true;
                this.activeContainer = this.defaultContainer;
                this.killer = null;
                this.lastDamager = null;
                this.combatTracker = new CombatTracker(this);
                this.lastSentExp = -1;
                if (this.keepLevel || keepInventory) {
                    this.exp = exp;
                } else {
                    this.giveExp(this.newExp);
                }
                this.keepLevel = false;
            }

            @Override
            public CraftPlayer getBukkitEntity() {
                return (CraftPlayer) super.getBukkitEntity();
            }
            // CraftBukkit end
        """);
    }

    public static void fireLevelChangeEvent(final Source source, final String location) {
        source.insert(location, """
                    // CraftBukkit start - initialize oldLevel and fire PlayerLevelChangeEvent
                    if (this.oldLevel == -1) {
                        this.oldLevel = this.expLevel;
                    }

                    if (this.oldLevel != this.expLevel) {
                        CraftEventFactory.callPlayerLevelChangeEvent(this.world.getServer().getPlayer((EntityPlayer) this), this.oldLevel, this.expLevel);
                        this.oldLevel = this.expLevel;
                    }
                    // CraftBukkit end
        """);
    }

    public static void processDeathInventory(final Source source) {
        source.insert("before EntityPlayer/die(DamageSource)", """
            // Paper start - process inventory
            private static void processKeep(org.bukkit.event.entity.PlayerDeathEvent event, NonNullList<ItemStack> inv) {
                List<org.bukkit.inventory.ItemStack> itemsToKeep = event.getItemsToKeep();
                if (inv == null) {
                    // remainder of items left in toKeep - plugin added stuff on death that wasn't in the initial loot?
                    if (!itemsToKeep.isEmpty()) {
                        for (org.bukkit.inventory.ItemStack itemStack : itemsToKeep) {
                            event.getEntity().getInventory().addItem(itemStack);
                        }
                    }

                    return;
                }

                for (int i = 0; i < inv.size(); ++i) {
                    ItemStack item = inv.get(i);
                    if (EnchantmentManager.shouldNotDrop(item) || itemsToKeep.isEmpty() || item.isEmpty()) {
                        inv.set(i, ItemStack.NULL_ITEM);
                        continue;
                    }

                    final org.bukkit.inventory.ItemStack bukkitStack = item.getBukkitStack();
                    boolean keep = false;
                    final Iterator<org.bukkit.inventory.ItemStack> iterator = itemsToKeep.iterator();
                    while (iterator.hasNext()) {
                        final org.bukkit.inventory.ItemStack itemStack = iterator.next();
                        if (bukkitStack.equals(itemStack)) {
                            iterator.remove();
                            keep = true;
                            break;
                        }
                    }

                    if (!keep) {
                        inv.set(i, ItemStack.NULL_ITEM);
                    }
                }
            }
            // Paper end

        """);
    }

    public static void selectFallbackWorld(final Source source) {
        source.insert("after EntityPlayer/b(NBTTagCompound)", """

            // CraftBukkit start - World fallback code, either respawn location or global spawn
            public void spawnIn(World world) {
                super.spawnIn(world);
                if (world == null) {
                    this.dead = false;
                    BlockPosition position = null;
                    if (this.spawnWorld != null && !this.spawnWorld.equals("")) {
                        CraftWorld cworld = (CraftWorld) Bukkit.getServer().getWorld(this.spawnWorld);
                        if (cworld != null && this.getBed() != null) {
                            world = cworld.getHandle();
                            position = EntityHuman.getBed(cworld.getHandle(), this.getBed(), false);
                        }
                    }
                    if (world == null || position == null) {
                        world = ((CraftWorld) Bukkit.getServer().getWorlds().get(0)).getHandle();
                        position = world.getSpawn();
                    }
                    this.world = world;
                    this.setPosition(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
                }
                this.dimension = ((WorldServer) this.world).dimension;
                this.playerInteractManager.a((WorldServer) world);
            }
            // CraftBukkit end
        """);
    }

    public static void sendMultilineMessages(final Source source) {
        source.insert("after EntityPlayer/triggerHealthUpdate()", """

            // CraftBukkit start - Support multi-line messages
            public void sendMessage(IChatBaseComponent[] ichatbasecomponent) {
                for (IChatBaseComponent component : ichatbasecomponent) {
                    this.sendMessage(component);
                }
            }
            // CraftBukkit end
        """);
    }
}
