package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHuman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access base", """
        import com.google.common.base.Predicate; // Paper
        """);
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.entity.CraftItem;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.Player;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.player.PlayerBedEnterEvent;
        import org.bukkit.event.player.PlayerBedLeaveEvent;
        import org.bukkit.event.player.PlayerDropItemEvent;
        import org.bukkit.event.player.PlayerVelocityEvent;
        import org.bukkit.util.Vector;
        // CraftBukkit end
        """);
        source.replace("before EntityHuman/foodData", "before EntityHuman/bw", """
            protected FoodMetaData foodData = new FoodMetaData(this); // CraftBukkit - add "this" to constructor
        """);
        source.insert("after EntityHuman/hookedFish", """

            // Paper start - affectsSpawning API
            public boolean affectsSpawning = true;

            public static Predicate<EntityHuman> affectsSpawningFilter() {
                return new Predicate<EntityHuman>() {
                    @Override
                    public boolean apply(EntityHuman entityHuman) {
                        return entityHuman.affectsSpawning;
                    }
                };
            }
            // Paper end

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
        source.replace("EntityHuman/n()/call heal", """
                        // CraftBukkit - added regain reason of "REGEN" for filtering purposes.
                        this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN);
        """);
        source.replace("after EntityHuman/n()/f", "after EntityHuman/n()/f1", """
                float f1 = (float) ( org.bukkit.craftbukkit.TrigMath.atan(-this.motY * 0.20000000298023224D) * 15.0D); // CraftBukkit
        """);
        source.replace("EntityHuman/b(Entity, int)/collection", """
                    // CraftBukkit - Get our scores instead
                    Collection<ScoreboardScore> collection = this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.f, this.getName(), new java.util.ArrayList<ScoreboardScore>());
        """);
        source.replace("after EntityHuman/b(Entity, int)/access D", "after EntityHuman/b(Entity, int)/access e", """
                        // CraftBukkit - Get our scores instead
                        this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.e, this.getName(), collection);
                        // collection.addAll(this.getScoreboard().getObjectivesForCriteria(IScoreboardCriteria.e));
                        // CraftBukkit end
        """);
        source.replace("after EntityHuman/b(Entity, int)/call d", "after EntityHuman/b(Entity, int)/iterator", """
                    Iterator<ScoreboardScore> iterator = collection.iterator();
        """);
        source.replace("before EntityHuman/b(Entity, int)/type_cast", "after EntityHuman/b(Entity, int)/call getName", """
                        // CraftBukkit start
                        // ScoreboardObjective scoreboardobjective = (ScoreboardObjective) iterator.next();
                        // ScoreboardScore scoreboardscore = this.getScoreboard().getPlayerScoreForObjective(this.getName(), scoreboardobjective);
        """);
        source.replace("EntityHuman/b(Entity, int)/call incrementScore", """
                        iterator.next().incrementScore();
                        // CraftBukkit end
        """);
        source.replace("before EntityHuman/d(Entity)", "after EntityHuman/d(Entity)/s", """
            private Collection<ScoreboardScore> d(Entity entity) { // CraftBukkit
                String s = entity instanceof EntityHuman ? entity.getName() : entity.getUniqueID().toString();
        """);
        source.replace("head EntityHuman/d(Entity)/block [6/6]", "tail EntityHuman/d(Entity)/block [6/6]", """
                        // CraftBukkit - Get our scores instead
                        return this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.m[j], this.getName(), new java.util.ArrayList<ScoreboardScore>());
                        // return this.getScoreboard().getObjectivesForCriteria(IScoreboardCriteria.m[j]);
                        // CraftBukkit end
        """);
        source.insert("after EntityHuman/a(boolean)/flag", """
                // Called only when dropped by Q or CTRL-Q
        """);
        source.insert("after EntityHuman/a(ItemStack, boolean, boolean)/if [3/5]", """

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
                    // Paper start - remove player from map on drop
                    if (itemstack.getItem() == Items.FILLED_MAP) {
                        WorldMap worldmap = Items.FILLED_MAP.getSavedMap(itemstack, this.world);
                        worldmap.updateSeenPlayers(this, itemstack);
                    }
                    // Paper stop
        """);
        source.insert("before EntityHuman/a(NBTTagCompound)/conditional_and", """
                // CraftBukkit start
                this.spawnWorld = nbttagcompound.getString("SpawnWorld");
                if ("".equals(spawnWorld)) {
                    this.spawnWorld = this.world.getServer().getWorlds().get(0).getName();
                }
                // CraftBukkit end

        """);
        source.insert("tail EntityHuman/b(NBTTagCompound)", """
                ItemStack itemstack = this.inventory.getItemInHand();

                if (itemstack != null && itemstack.getItem() != null) {
                    nbttagcompound.set("SelectedItem", itemstack.save(new NBTTagCompound()));
                }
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
        source.replace("before EntityHuman/damageEntity0(DamageSource, float)", "head EntityHuman/damageEntity0(DamageSource, float)", """
            // CraftBukkit start
            protected boolean damageEntity0(DamageSource damagesource, float f) { // void -> boolean
                if (true) {
                    return super.damageEntity0(damagesource, f);
                }
                // CraftBukkit end
        """);
        source.insert("tail EntityHuman/damageEntity0(DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.replace("after EntityHuman/attack(Entity)/call isBurning", "tail EntityHuman/attack(Entity)/block [12/40]", """
                                    // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                                    EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 1);
                                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                                    if (!combustEvent.isCancelled()) {
                                        flag4 = true;
                                        entity.setOnFire(combustEvent.getDuration());
                                    }
                                    // CraftBukkit end
        """);
        source.insert("after EntityHuman/attack(Entity)/call r", """
                                            // CraftBukkit start - Only apply knockback if the damage hits
                                            if (entityliving.damageEntity(DamageSource.playerAttack(this), 1.0F)) {
        """);
        source.replace("after EntityHuman/attack(Entity)/call a [7/19]", "tail EntityHuman/attack(Entity)/block [19/40]", """
                                            }
                                            // CraftBukkit end
        """);
        source.insert("before EntityHuman/attack(Entity)/call sendPacket", """
                                    // CraftBukkit start - Add Velocity Event
                                    boolean cancelled = false;
                                    Player player = (Player) entity.getBukkitEntity();
                                    org.bukkit.util.Vector velocity = new Vector( d1, d2, d3 );

                                    PlayerVelocityEvent event = new PlayerVelocityEvent(player, velocity.clone());
                                    world.getServer().getPluginManager().callEvent(event);

                                    if (event.isCancelled()) {
                                        cancelled = true;
                                    } else if (!velocity.equals(event.getVelocity())) {
                                        player.setVelocity(event.getVelocity());
                                    }

                                    if (!cancelled) {
        """);
        source.insert("after EntityHuman/attack(Entity)/use d3", """
                                    }
                                    // CraftBukkit end
        """);
        source.replace("EntityHuman/attack(Entity)/less_than_equal", """
                                    // CraftBukkit - bypass infinite items; <= 0 -> == 0
                                    if (itemstack3.count == 0) {
        """);
        source.replace("head EntityHuman/attack(Entity)/block [37/40]", "tail EntityHuman/attack(Entity)/block [37/40]", """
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
                    BlockPosition blockposition = this.bedPosition;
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
        source.insert("after EntityHuman/setRespawnPosition(BlockPosition, boolean)/use flag", """
                    this.spawnWorld = this.world.worldData.getName(); // CraftBukkit
        """);
        source.insert("after EntityHuman/setRespawnPosition(BlockPosition, boolean)/boolean_literal", """
                    this.spawnWorld = ""; // CraftBukkit
        """);
        source.replace("after EntityHuman/ci()/parenthesized", "tail EntityHuman/ci()/block [2/3]", """
                    this.applyExhaustion(world.spigotConfig.sprintExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("head EntityHuman/ci()/block [3/3]", "tail EntityHuman/ci()/block [3/3]", """
                    this.applyExhaustion(world.spigotConfig.walkExhaustion); // Spigot - Change to use configurable value
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access q", "tail EntityHuman/checkMovement(double, double, double)/block [4/16]", """
                            this.applyExhaustion(world.paperConfig.playerSwimmingExhaustion); // Paper - Configurable swimming exhaustion
        """);
        source.replace("after EntityHuman/checkMovement(double, double, double)/access m", "tail EntityHuman/checkMovement(double, double, double)/block [6/16]", """
                            this.applyExhaustion(world.paperConfig.playerSwimmingExhaustion); // Paper - Configurable swimming exhaustion
        """);
    }
}
