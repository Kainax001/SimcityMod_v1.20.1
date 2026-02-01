package com.kainax00.simcitymod.manager;

import com.kainax00.simcitymod.data.ServerSpawnData;
import com.kainax00.simcitymod.item.FestivalFireworkItem;
import com.kainax00.simcitymod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.*;

/**
 * Purpose: Manages the Monster Wave Event system.
 * Handles wave scheduling, mob spawning, time management, and reward distribution.
 * Note: Sound effects removed to prevent registry errors.
 */
@SuppressWarnings({"null"})
public class WaveManager {
    
    private static int currentWave = 0;
    private static int remainingMobs = 0;
    private static boolean isWaveActive = false;

    private static final String WAVE_TAG = "SimCityWaveMob";
    private static final Random RANDOM = new Random();
    
    private static Timer spawnTimer;      
    private static Timer waveLimitTimer;  
    private static Timer nextWaveTimer;   

    /**
     * Starts a specific wave level.
     */
    public static void startWave(ServerLevel level, int waveLevel) {
        if (isWaveActive) return; 

        currentWave = waveLevel;
        isWaveActive = true;
        
        GameRules rules = level.getGameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());

        long timeToSet;
        switch (waveLevel) {
            case 1: timeToSet = 13000; break;
            case 7: timeToSet = 18000; break; 
            default: timeToSet = 13000 + (waveLevel * 800); break;
        }
        level.setDayTime(timeToSet);

        BlockPos spawnPos;
        GlobalPos savedHome = ServerSpawnData.getHomeSpawn(level.getServer());

        if (savedHome != null && savedHome.dimension() == Level.OVERWORLD) {
            spawnPos = savedHome.pos();
        } else {
            spawnPos = level.getSharedSpawnPos();
        }

        List<EntityType<?>> mobQueue = new ArrayList<>();
        String title = "";
        String subTitle = "";

        switch (waveLevel) {
            case 1: 
                title = "§aWave 1 Start"; 
                subTitle = "§f좀비 떼가 몰려옵니다!"; 
                addMobs(mobQueue, EntityType.ZOMBIE, 20);
                addMobs(mobQueue, EntityType.SKELETON, 10);
                addMobs(mobQueue, EntityType.ZOMBIE, 20);
                addMobs(mobQueue, EntityType.SKELETON, 10);
                break;

            case 2: 
                title = "§eWave 2 Warning"; 
                subTitle = "§f본격적인 공습이 시작됩니다!"; 
                for(int i=0; i<4; i++) {
                    addMobs(mobQueue, EntityType.ZOMBIE, 15);
                    addMobs(mobQueue, EntityType.SKELETON, 10);
                }
                break;

            case 3: 
                title = "§6Wave 3 Danger"; 
                subTitle = "§f마녀의 저주가 시작됩니다."; 
                addMobs(mobQueue, EntityType.ZOMBIE, 30); 
                addMobs(mobQueue, EntityType.SKELETON, 20); 
                addMobs(mobQueue, EntityType.WITCH, 15);
                break;

            case 4: 
                title = "§cWave 4 Critical"; 
                subTitle = "§f파괴수와 약탈자가 등장합니다!"; 
                addMobs(mobQueue, EntityType.ZOMBIE, 30); 
                addMobs(mobQueue, EntityType.SKELETON, 20); 
                addMobs(mobQueue, EntityType.VINDICATOR, 15); 
                addMobs(mobQueue, EntityType.RAVAGER, 5); 
                break;

            case 5: 
                title = "§5[Wave 5] §d습격자들의 총공세"; 
                subTitle = "§f마녀와 파괴수가 진격을 시작합니다."; 
                addMobs(mobQueue, EntityType.WITCH, 20);
                addMobs(mobQueue, EntityType.VINDICATOR, 15);
                addMobs(mobQueue, EntityType.RAVAGER, 8);
                break;

            case 6: 
                title = "§3[Wave 6] §b재앙의 강림"; 
                subTitle = "§f위더 2마리가 소환되었습니다!"; 
                addMobs(mobQueue, EntityType.WITHER, 2);
                break;

            case 7: 
                title = "§4§l[FINAL WAVE] §c종말의 날"; 
                subTitle = "§4위더 4마리를 처치하고 살아남으세요!"; 
                addMobs(mobQueue, EntityType.WITHER, 4);
                break;
        }

        remainingMobs = mobQueue.size();
        notifyPlayers(level, title, subTitle);
        
        if (waveLevel >= 5) {
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§4§l[!] 고난도 웨이브: 제한 시간 없음! §f모든 적을 처치해야 끝납니다!"), false);
        } else {
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§c§l[!] 웨이브 " + waveLevel + " 시작: 10분 내에 " + remainingMobs + "마리를 처치하세요!"), false);
        }

        startSpawnTask(level, spawnPos, mobQueue);
        
        if (waveLevel < 5) {
            startLimitTimer(level);
        }
    }

    public static void stopWave(ServerLevel level) {
        if (!isWaveActive) {
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§c[System] 현재 진행 중인 웨이브가 없습니다."), false);
            return;
        }

        isWaveActive = false;
        
        if (spawnTimer != null) spawnTimer.cancel();
        if (waveLimitTimer != null) waveLimitTimer.cancel();
        if (nextWaveTimer != null) nextWaveTimer.cancel();

        List<Entity> toRemove = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity.getTags().contains(WAVE_TAG)) {
                toRemove.add(entity);
            }
        }
        for (Entity entity : toRemove) {
            entity.remove(Entity.RemovalReason.DISCARDED);
        }

        GameRules rules = level.getGameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(true, level.getServer());

        notifyPlayers(level, "§c§lSTOPPED", "§f관리자에 의해 웨이브가 중단되었습니다.");
        level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§c§l[!] 관리자에 의해 웨이브가 강제 중단되었습니다. (제거된 몬스터: " + toRemove.size() + "마리)"), false);
    }

    public static void onMobDeath(ServerLevel level) {
        if (!isWaveActive) return;

        remainingMobs--;

        if (remainingMobs > 0 && remainingMobs % 10 == 0) {
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§e[System] 남은 몬스터: " + remainingMobs + "마리"), false);
        }

        if (remainingMobs <= 0) {
            finishWave(level, true);
        }
    }

    private static void finishWave(ServerLevel level, boolean isClear) {
        if (!isWaveActive) return; 

        isWaveActive = false;
        
        if (spawnTimer != null) spawnTimer.cancel();
        if (waveLimitTimer != null) waveLimitTimer.cancel();

        BlockPos center;
        GlobalPos savedHome = ServerSpawnData.getHomeSpawn(level.getServer());
        if (savedHome != null && savedHome.dimension() == Level.OVERWORLD) {
            center = savedHome.pos();
        } else {
            center = level.getSharedSpawnPos();
        }

        boolean isFinal = (currentWave == 7);

        String msgTitle;
        String msgSub;

        if (isClear) {
            msgTitle = isFinal ? "§6§l🎉 THE END 🎉" : "§bWave " + currentWave + " CLEAR!";
            msgSub = isFinal ? "§f모든 위협을 제거했습니다!" : "§f잠시 후 다음 웨이브가 시작됩니다.";
        } else {
            msgTitle = "§c§lTIME OVER";
            msgSub = "§f제한 시간이 지나 다음 웨이브로 강제 이동합니다.";
        }

        notifyPlayers(level, msgTitle, msgSub);
        
        level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§b-----------------------------------------"), false);
        level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§b[System] " + currentWave + "단계 종료. (" + (isClear ? "클리어" : "시간초과") + ")"), false);
        level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§b-----------------------------------------"), false);

        if (isFinal && isClear) {
            GameRules rules = level.getGameRules();
            rules.getRule(GameRules.RULE_DAYLIGHT).set(true, level.getServer());
            level.setDayTime(1000); 
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§e☀ 긴 밤이 지나고 아침이 밝았습니다! ☀"), false);

            ItemStack rewardStack = new ItemStack(ModItems.FESTIVAL_FIREWORK.get(), 64); 
            for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                if (!player.getInventory().add(rewardStack.copy())) {
                    player.drop(rewardStack.copy(), false);
                }
                player.sendSystemMessage(Component.literal("§a[Reward] §e최종 보상§a이 지급되었습니다!"));
            }
            spawnCelebrationFireworks(level, center, 50, 40);
        } else {
            spawnCelebrationFireworks(level, center, 10, 15);
        }

        if (!isFinal) {
            scheduleNextWave(level);
        } else {
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§6[System] 모든 이벤트가 종료되었습니다. 감사합니다!"), false);
        }
    }

    private static void startLimitTimer(ServerLevel level) {
        waveLimitTimer = new Timer("Wave-Limit-Timer", true);
        waveLimitTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (!level.getServer().isStopped()) {
                    level.getServer().execute(() -> {
                        if (isWaveActive) {
                            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§c[!] 제한 시간(10분)이 경과했습니다!"), false);
                            finishWave(level, false); 
                        }
                    });
                }
            }
        }, 10 * 60 * 1000); 
    }

    private static void scheduleNextWave(ServerLevel level) {
        nextWaveTimer = new Timer("Next-Wave-Timer", true);
        nextWaveTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (!level.getServer().isStopped()) {
                    level.getServer().execute(() -> {
                        startWave(level, currentWave + 1);
                    });
                }
            }
        }, 5000); 
    }

    private static void startSpawnTask(ServerLevel level, BlockPos center, List<EntityType<?>> mobQueue) {
        spawnTimer = new Timer("Wave-Spawn-Timer", true);
        spawnTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (mobQueue.isEmpty() || level.getServer().isStopped()) {
                    this.cancel();
                    return;
                }
                level.getServer().execute(() -> {
                    int limit = (currentWave <= 3) ? 20 : 10; 
                    
                    int count = 0;
                    while (count < limit && !mobQueue.isEmpty()) {
                        EntityType<?> type = mobQueue.remove(0);
                        boolean spawned = spawnMob(level, center, type);
                        if (!spawned) {
                            onMobDeath(level); 
                        }
                        count++;
                    }
                });
            }
        }, 0, 10000); 
    }

    private static boolean spawnMob(ServerLevel level, BlockPos center, EntityType<?> type) {
        double offsetX = (RANDOM.nextDouble() * 32) - 16;
        double offsetZ = (RANDOM.nextDouble() * 32) - 16;
        
        double x = center.getX() + 0.5 + offsetX;
        double z = center.getZ() + 0.5 + offsetZ;
        
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)x, (int)z);

        Entity entity = type.create(level);
        if (entity instanceof Mob mob) {
            mob.setPos(x, y + 1, z);
            mob.addTag(WAVE_TAG); 
            mob.setPersistenceRequired(); 
            return level.addFreshEntity(mob);
        }
        return false;
    }

    private static void addMobs(List<EntityType<?>> queue, EntityType<?> type, int count) {
        for (int i = 0; i < count; i++) queue.add(type);
    }

    private static void spawnCelebrationFireworks(ServerLevel level, BlockPos center, int count, int radius) {
        for (int i = 0; i < count; i++) {
            double x = center.getX() + (RANDOM.nextDouble() * radius * 2 - radius);
            double z = center.getZ() + (RANDOM.nextDouble() * radius * 2 - radius);
            double y = center.getY() + 5 + RANDOM.nextInt(10);
            FestivalFireworkItem.spawnRandomFirework(level, x, y, z);
        }
    }

    private static void notifyPlayers(ServerLevel level, String title, String sub) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title)));
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(sub)));
        }
    }
    
    public static boolean isWaveMob(Entity entity) {
        return entity.getTags().contains(WAVE_TAG);
    }
}