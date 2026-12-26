package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHuman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityHuman", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.entity.CraftItem;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.Player;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.player.PlayerBedEnterEvent;
        import org.bukkit.event.player.PlayerBedLeaveEvent;
        import org.bukkit.event.player.PlayerDropItemEvent;
        import org.bukkit.event.player.PlayerItemConsumeEvent;
        import org.bukkit.event.player.PlayerVelocityEvent;
        import org.bukkit.util.Vector;
        // CraftBukkit end

        """);
        source.replace("before EntityHuman/foodData", "before EntityHuman/bm", """
            protected FoodMetaData foodData = new FoodMetaData(this); // CraftBukkit - add "this" to constructor
        """);
        source.insert("after EntityHuman/hookedFish", """
            public boolean affectsSpawning = true; // PaperSpigot

            // CraftBukkit start
            public boolean fauxSleeping;
            public String spawnWorld = "";
            public int oldLevel = -1;

            @Override
            public CraftHumanEntity getBukkitEntity() {
                return (CraftHumanEntity) super.getBukkitEntity();
            }
            // CraftBukkit end
        """);
        source.insert("after EntityHuman/s()/i", """

                    // CraftBukkit start - fire PlayerItemConsumeEvent
                    org.bukkit.inventory.ItemStack craftItem = CraftItemStack.asBukkitCopy(this.g);
                    PlayerItemConsumeEvent event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem);
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        // Update client
                        if (this instanceof EntityPlayer) {
                            ((EntityPlayer) this).playerConnection.sendPacket(new PacketPlayOutSetSlot((byte) 0, activeContainer.getSlot((IInventory) this.inventory, this.inventory.itemInHandIndex).index, this.g));
                            // Spigot Start
                            ((EntityPlayer) this).getBukkitEntity().updateInventory();
                            ((EntityPlayer) this).getBukkitEntity().updateScaledHealth();
                            // Spigot End
                        }
                        return;
                    }

                    // Plugin modified the item, process it but don't remove it
                    if (!craftItem.equals(event.getItem())) {
                        CraftItemStack.asNMSCopy(event.getItem()).b(this.world, this);

                        // Update client
                        if (this instanceof EntityPlayer) {
                            ((EntityPlayer) this).playerConnection.sendPacket(new PacketPlayOutSetSlot((byte) 0, activeContainer.getSlot((IInventory) this.inventory, this.inventory.itemInHandIndex).index, this.g));
                        }
                        return;
                    }
                    // CraftBukkit end
        \s\s\s\s\s\s\s\s\s\s\s\s
        """);
        source.replace("EntityHuman/m()/call heal", """
                        // CraftBukkit - added regain reason of "REGEN" for filtering purposes.
                        this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN);
        """);
        source.replace("after EntityHuman/m()/f", "after EntityHuman/m()/f1", """
                float f1 = (float) ( org.bukkit.craftbukkit.TrigMath.atan(-this.motY * 0.20000000298023224D) * 15.0D); // CraftBukkit
        """);
        source.insert("before EntityHuman/m()/i", """
                    if (this.ae()) { // Spigot: Add this.ae() condition (second !this.isDead near bottom of EntityLiving)
        """);
        source.insert("after EntityHuman/m()/for_loop", """
                    } // Spigot\s
        """);
        source.replace("EntityHuman/b(Entity, int)/collection", """
                // CraftBukkit - Get our scores instead
                Collection<ScoreboardScore> collection = this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.f, this.getName(), new java.util.ArrayList<ScoreboardScore>());
        """);
        source.replace("after EntityHuman/b(Entity, int)/access B", "before EntityHuman/b(Entity, int)/call e", """
                    // CraftBukkit - Get our scores instead
                    this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.e, this.getName(), collection);
        """);
        source.replace("before EntityHuman/b(Entity, int)/type_cast", "after EntityHuman/b(Entity, int)/call getName", """
                    ScoreboardScore scoreboardscore = (ScoreboardScore) iterator.next(); // CraftBukkit - Use our scores instead
        """);
        source.replace("before EntityHuman/e(Entity)", "head EntityHuman/e(Entity)", """
            private Collection e(Entity entity) { // CraftBukkit - TODO: Check me?
        """);
        source.insert("head EntityHuman/a(boolean)", """
                // Called only when dropped by Q or CTRL-Q
        """);
        source.insert("after EntityHuman/a(ItemStack, boolean, boolean)/if [3/4]", """

                    // CraftBukkit start - fire PlayerDropItemEvent
                    Player player = (Player) this.getBukkitEntity();
                    CraftItem drop = new CraftItem(this.world.getServer(), entityitem);

                    PlayerDropItemEvent event = new PlayerDropItemEvent(player, drop);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        org.bukkit.inventory.ItemStack cur = player.getInventory().getItemInHand();
                        if (flag1 && (cur == null || cur.getAmount() == 0)) {
                            // The complete stack was dropped
                            player.getInventory().setItemInHand(drop.getItemStack());
                        } else if (flag1 && cur.isSimilar(drop.getItemStack()) && drop.getItemStack().getAmount() == 1) {
                            // Only one item is dropped
                            cur.setAmount(cur.getAmount() + 1);
                            player.getInventory().setItemInHand(cur);
                        } else {
                            // Fallback
                            player.getInventory().addItem(drop.getItemStack());
                        }
                        return null;
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityHuman/a(NBTTagCompound)/conditional_and", """
                // CraftBukkit start
                this.spawnWorld = nbttagcompound.getString("SpawnWorld");
                if ("".equals(spawnWorld)) {
                    this.spawnWorld = this.world.getServer().getWorlds().get(0).getName();
                }
                // CraftBukkit end

        """);
        source.insert("after EntityHuman/b(NBTTagCompound)/if [2/2]", """
                nbttagcompound.setString("SpawnWorld", spawnWorld); // CraftBukkit - fixes bed spawns for multiworld worlds
        """);
        source.replace("after EntityHuman/damageEntity(DamageSource, float)/access PEACEFUL", "tail EntityHuman/damageEntity(DamageSource, float)/block [9/14]", """
                                return false; // CraftBukkit - f = 0.0f -> return false
        """);
        source.replace("before EntityHuman/damageEntity(DamageSource, float)/if [9/10]", "head EntityHuman/damageEntity(DamageSource, float)/block [12/14]", """
                        if (false && f == 0.0F) { // CraftBukkit - Don't filter out 0 damage
        """);
        source.replace("head EntityHuman/a(EntityHuman)", "after EntityHuman/a(EntityHuman)/scoreboardteambase1", """
                // CraftBukkit start - Change to check OTHER player's scoreboard team according to API
                // To summarize this method's logic, it's "Can parameter hurt this"
                org.bukkit.scoreboard.Team team;
                if (entityhuman instanceof EntityPlayer) {
                    EntityPlayer thatPlayer = (EntityPlayer) entityhuman;
                    team = thatPlayer.getBukkitEntity().getScoreboard().getPlayerTeam(thatPlayer.getBukkitEntity());
                    if (team == null || team.allowFriendlyFire()) {
                        return true;
                    }
                } else {
                    // This should never be called, but is implemented anyway
                    org.bukkit.OfflinePlayer thisPlayer = entityhuman.world.getServer().getOfflinePlayer(entityhuman.getName());
                    team = entityhuman.world.getServer().getScoreboardManager().getMainScoreboard().getPlayerTeam(thisPlayer);
                    if (team == null || team.allowFriendlyFire()) {
                        return true;
                    }
                }
        """);
        source.replace("before EntityHuman/a(EntityHuman)/return", "tail EntityHuman/a(EntityHuman)", """
                if (this instanceof EntityPlayer) {
                    return !team.hasPlayer(((EntityPlayer) this).getBukkitEntity());
                }
                return !team.hasPlayer(this.world.getServer().getOfflinePlayer(this.getName()));
                // CraftBukkit end
        """);
        source.replace("before EntityHuman/d(DamageSource, float)", "head EntityHuman/d(DamageSource, float)", """
            // CraftBukkit start
            protected boolean d(DamageSource damagesource, float f) { // void -> boolean
                if (true) {
                    return super.d(damagesource, f);
                }
                // CraftBukkit end
        """);
        source.replace("EntityHuman/d(DamageSource, float)/plus", """
                        f = (1.0F + f) * this.world.paperSpigotConfig.playerBlockingDamageMultiplier; // PaperSpigot - Configurable damage multiplier for blocking;
        """);
        source.insert("tail EntityHuman/d(DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.replace("after EntityHuman/u(Entity)/call a", "head EntityHuman/u(Entity)/block [9/13]", """
                                // CraftBukkit - bypass infinite items; <= 0 -> == 0
                                if (itemstack.count == 0 && !this.abilities.canInstantlyBuild) {
        """);
        source.replace("EntityHuman/attack(Entity)/flag", """
                            boolean flag = !world.paperSpigotConfig.disablePlayerCrits && this.fallDistance > 0.0F && !this.onGround && !this.k_() && !this.V() && !this.hasEffect(MobEffectList.BLINDNESS) && this.vehicle == null && entity instanceof EntityLiving; // PaperSpigot
        """);
        source.replace("after EntityHuman/attack(Entity)/call isBurning", "tail EntityHuman/attack(Entity)/block [9/23]", """
                                // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                                EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 1);
                                org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                                if (!combustEvent.isCancelled()) {
                                    flag1 = true;
                                    entity.setOnFire(combustEvent.getDuration());
                                }
                                // CraftBukkit end
        """);
        source.replace("before EntityHuman/attack(Entity)/call sendPacket", "after EntityHuman/attack(Entity)/use d2", """
                                    // CraftBukkit start - Add Velocity Event
                                    boolean cancelled = false;
                                    Player player = (Player) entity.getBukkitEntity();
                                    org.bukkit.util.Vector velocity = new Vector( d0, d1, d2 );

                                    PlayerVelocityEvent event = new PlayerVelocityEvent(player, velocity.clone());
                                    world.getServer().getPluginManager().callEvent(event);

                                    if (event.isCancelled()) {
                                        cancelled = true;
                                    } else if (!velocity.equals(event.getVelocity())) {
                                        player.setVelocity(event.getVelocity());
                                    }

                                    if (!cancelled) {
                                        ( (EntityPlayer) entity ).playerConnection.sendPacket( new PacketPlayOutEntityVelocity( entity ) );
                                        entity.velocityChanged = false;
                                        entity.motX = d0;
                                        entity.motY = d1;
                                        entity.motZ = d2;
                                    }
                                    // CraftBukkit end
        """);
        source.replace("before EntityHuman/attack(Entity)/less_than_equal", "before EntityHuman/attack(Entity)/call ca", """
                                    // CraftBukkit - bypass infinite items; <= 0 -> == 0
                                    if (itemstack.count == 0) {
        """);
        source.replace("head EntityHuman/attack(Entity)/block [22/23]", "tail EntityHuman/attack(Entity)/block [22/23]", """
                                        // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                                        EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), j * 4);
                                        org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                                        if (!combustEvent.isCancelled()) {
                                            entity.setOnFire(combustEvent.getDuration());
                                        }
                                        // CraftBukkit end
        """);
        source.replace("EntityHuman/attack(Entity)/call applyExhaustion", """
                                this.applyExhaustion(world.spigotConfig.combatExhaustion); // Spigot - Change to use configurable value
        """);
        source.insert("after EntityHuman/a(BlockPosition)/if [7/9]", """

                // CraftBukkit start - fire PlayerBedEnterEvent
                if (this.getBukkitEntity() instanceof Player) {
                    Player player = (Player) this.getBukkitEntity();
                    org.bukkit.block.Block bed = this.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    PlayerBedEnterEvent event = new PlayerBedEnterEvent(player, bed);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return EnumBedResult.OTHER_PROBLEM;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before EntityHuman/a(boolean, boolean, boolean)/conditional_expression", """
                // CraftBukkit start - fire PlayerBedLeaveEvent
                if (this.getBukkitEntity() instanceof Player) {
                    Player player = (Player) this.getBukkitEntity();

                    org.bukkit.block.Block bed;
                    BlockPosition blockposition = this.bx;
                    if (blockposition != null) {
                        bed = this.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    } else {
                        bed = this.world.getWorld().getBlockAt(player.getLocation());
                    }

                    PlayerBedLeaveEvent event = new PlayerBedLeaveEvent(player, bed);
                    this.world.getServer().getPluginManager().callEvent(event);
                }
                // CraftBukkit end

        """);
        source.insert("before EntityHuman/getBed(World, BlockPosition, boolean)", """
            // PaperSpigot start - SPIGOT-1387: Resolve bed issues on unloaded chunks
        """);
        source.insert("head EntityHuman/getBed(World, BlockPosition, boolean)", """
                boolean before = ((WorldServer) world).chunkProviderServer.forceChunkLoad;
                ((WorldServer) world).chunkProviderServer.forceChunkLoad = true;
                final BlockPosition result = getBed0(world, blockposition, flag);
                ((WorldServer) world).chunkProviderServer.forceChunkLoad = before;
                return result;
            }

            private static BlockPosition getBed0(World world, BlockPosition blockposition, boolean flag) {
                // PaperSpigot end
                ((ChunkProviderServer) world.chunkProvider).getChunkAt(blockposition.getX() >> 4, blockposition.getZ() >> 4); // CraftBukkit
        """);
        source.insert("after EntityHuman/setRespawnPosition(BlockPosition, boolean)/use flag", """
                    this.spawnWorld = this.world.worldData.getName(); // CraftBukkit
        """);
        source.insert("after EntityHuman/setRespawnPosition(BlockPosition, boolean)/boolean_literal", """
                    this.spawnWorld = ""; // CraftBukkit
        """);
        source.replace("after EntityHuman/bF()/parenthesized", "tail EntityHuman/bF()/block [2/3]", """
                    this.applyExhaustion(world.spigotConfig.sprintExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("head EntityHuman/bF()/block [3/3]", "tail EntityHuman/bF()/block [3/3]", """
                    this.applyExhaustion(world.spigotConfig.walkExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access p", "tail EntityHuman/checkMovement(double, double, double)/block [4/15]", """
                            this.applyExhaustion(world.paperSpigotConfig.playerSwimmingExhaustion * (float) i * 0.01F); // PaperSpigot - Configurable swimming exhaustion
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access l", "tail EntityHuman/checkMovement(double, double, double)/block [6/15]", """
                            this.applyExhaustion(world.paperSpigotConfig.playerSwimmingExhaustion * (float) i * 0.01F); // PaperSpigot - Configurable swimming (diving) exhaustion
        """);
        source.insert("head EntityHuman/getScoreboardDisplayName()", """
                // CraftBukkit - todo: fun
        """);
    }
}
