package com.idreesinc.celeste;

import com.idreesinc.celeste.config.CelesteConfig;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Random;

public class Astronomer {

    private final Celeste celeste;
    private final Random random = new Random();

    public Astronomer(Celeste celeste) {
        this.celeste = celeste;
    }

    public void tick() {
        if (celeste.getServer().getOnlinePlayers().isEmpty()) {
            return;
        }
        List<World> worlds = celeste.getServer().getWorlds();
        for (World world : worlds) {
            if (world.getPlayers().isEmpty()) {
                continue;
            }
            // Pick a player in this world; all world checks below will be done on the region thread
            Player sample = world.getPlayers().get(random.nextInt(world.getPlayers().size()));
            Bukkit.getRegionScheduler().execute(celeste, sample.getLocation(), () -> {
                World w = sample.getWorld();
                CelesteConfig config = celeste.configManager.getConfigForWorld(w.getName());
                if (!celeste.configManager.doesWorldHaveOverrides(w.getName())
                        && !w.getEnvironment().equals(World.Environment.NORMAL)) {
                    // Only run on normal worlds unless overridden
                    return;
                }
                long time = w.getTime();
                if (!(time >= config.beginSpawningStarsTime && time <= config.endSpawningStarsTime)) {
                    return;
                }
                if (w.hasStorm()) {
                    return;
                }

                double shootingStarChance;
                double fallingStarChance;
                if (config.newMoonMeteorShower && (w.getFullTime() / 24000) % 8 == 4) {
                    shootingStarChance = config.shootingStarsPerMinuteMeteorShower / 120d;
                    fallingStarChance = config.fallingStarsPerMinuteMeteorShower / 120d;
                } else {
                    shootingStarChance = config.shootingStarsPerMinute / 120d;
                    fallingStarChance = config.fallingStarsPerMinute / 120d;
                }

                if (config.shootingStarsEnabled && random.nextDouble() <= shootingStarChance) {
                    CelestialSphere.createShootingStar(celeste, sample);
                }
                if (config.fallingStarsEnabled && random.nextDouble() <= fallingStarChance) {
                    CelestialSphere.createFallingStar(celeste, sample);
                }
            });
        }
    }
}
