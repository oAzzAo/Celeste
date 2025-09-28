package com.idreesinc.celeste;

import com.idreesinc.celeste.config.CelesteConfig;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.bukkit.Bukkit;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Random;

public class CelestialSphere {

    public static void createShootingStar(Celeste celeste, Player player) {
        createShootingStar(celeste, player, true);
    }

    public static void createShootingStar(Celeste celeste, Player player, boolean approximate) {
        createShootingStar(celeste, player.getLocation(), approximate);
    }

    public static void createShootingStar(Celeste celeste, Location location) {
        createShootingStar(celeste, location, true);
    }

    public static void createShootingStar(Celeste celeste, Location location, boolean approximate) {
        Location starLocation;
        CelesteConfig config = celeste.configManager.getConfigForWorld(location.getWorld().getName());
        double w = 100 * Math.sqrt(new Random().nextDouble());
        double t = 2d * Math.PI * new Random().nextDouble();
        double x = w * Math.cos(t);
        double range = Math.max(0, config.shootingStarsMaxHeight - config.shootingStarsMinHeight);
        double y = Math.max(new Random().nextDouble() * range + config.shootingStarsMinHeight, location.getY() + 50);
        double z = w * Math.sin(t);
        if (approximate) {
            starLocation = new Location(location.getWorld(), location.getX() + x, y, location.getZ() + z);
        } else {
            starLocation = new Location(location.getWorld(), location.getX(), y, location.getZ());
        }
        Vector direction = new Vector(new Random().nextDouble() * 2 - 1, new Random().nextDouble() * -0.75d, new Random().nextDouble() * 2 - 1);
        direction.normalize();
        double speed = new Random().nextDouble() * 2 + 0.75;

        // Execute particle spawn on the region thread for the target location
        Bukkit.getRegionScheduler().execute(celeste, starLocation, () -> {
            location.getWorld().spawnParticle(Particle.FIREWORK, starLocation, 0, direction.getX(),
                    direction.getY(), direction.getZ(), speed, null, true);
            if (new Random().nextDouble() >= 0.5) {
                location.getWorld().spawnParticle(Particle.EXPLOSION, starLocation, 0, direction.getX(),
                        direction.getY(), direction.getZ(), speed, null, true);
            }
        });
        if (celeste.getConfig().getBoolean("debug")) {
            celeste.getLogger().info("Shooting star at " + stringifyLocation(starLocation) + " in world " + starLocation.getWorld().getName());
        }
    }

    public static void createFallingStar(Celeste celeste, Player player) {
        createFallingStar(celeste, player, true);
    }

    public static void createFallingStar(Celeste celeste, Player player, boolean approximate) {
        createFallingStar(celeste, player.getLocation(), approximate);
    }

    public static void createFallingStar(Celeste celeste, final Location location) {
        createFallingStar(celeste, location, true);
    }

    public static void createFallingStar(Celeste celeste, final Location location, boolean approximate) {
        Location target = location;
        CelesteConfig config = celeste.configManager.getConfigForWorld(location.getWorld().getName());
        if (approximate) {
            double fallingStarRadius = config.fallingStarsRadius;
            double w = fallingStarRadius * Math.sqrt(new Random().nextDouble());
            double t = 2d * Math.PI * new Random().nextDouble();
            double x = w * Math.cos(t);
            double z = w * Math.sin(t);
            target = new Location(location.getWorld(), location.getX() + x, location.getY(), location.getZ() + z);
        }
        // Ensure the chunk is loaded, then schedule the animation on the region thread
        final Location scheduleLoc = target;
        final int cx = scheduleLoc.getBlockX() >> 4;
        final int cz = scheduleLoc.getBlockZ() >> 4;
        scheduleLoc.getWorld().getChunkAtAsync(cx, cz).thenAccept(chunk -> {
            // Run on the region thread for this location
            Bukkit.getRegionScheduler().execute(celeste, scheduleLoc, () -> {
                final FallingStar star = new FallingStar(celeste, scheduleLoc);
                Bukkit.getRegionScheduler().runAtFixedRate(celeste, scheduleLoc, task -> {
                    star.tick(task);
                }, 1L, 1L);
            });
        });
        if (celeste.getConfig().getBoolean("debug")) {
            celeste.getLogger().info("Falling star at " + stringifyLocation(target) + " in world " + target.getWorld().getName());
        }
    }

    private static String stringifyLocation(Location location) {
        DecimalFormat format = new DecimalFormat("##.00");
        format.setRoundingMode(RoundingMode.HALF_UP);
        return "x: " + format.format(location.getX()) + " y: " + format.format(location.getY()) + " z: " + format.format(location.getZ());
    }
}
