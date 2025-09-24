package com.seu.plugin.manager;

import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import com.seu.plugin.HideAndSeek;
import org.bukkit.Bukkit;

public class LocationManager {
    private final HideAndSeek plugin;
    private Location seekerLocation;
    private Location hidersLocation;
    private Location huntersLocation;
    private Location finalLocation;

    public LocationManager(HideAndSeek plugin) {
        this.plugin = plugin;
        loadLocations();
    }

    private void loadLocations() {
        FileConfiguration config = plugin.getConfig();
        
        // Carrega as localizações com mundo
        if (config.contains("locations.seeker")) {
            double x = config.getDouble("locations.seeker.x");
            double y = config.getDouble("locations.seeker.y");
            double z = config.getDouble("locations.seeker.z");
            seekerLocation = new Location(Bukkit.getWorlds().get(0), x, y, z);
        }
        
        if (config.contains("locations.hiders")) {
            double x = config.getDouble("locations.hiders.x");
            double y = config.getDouble("locations.hiders.y");
            double z = config.getDouble("locations.hiders.z");
            hidersLocation = new Location(Bukkit.getWorlds().get(0), x, y, z);
        }
        
        if (config.contains("locations.hunters")) {
            double x = config.getDouble("locations.hunters.x");
            double y = config.getDouble("locations.hunters.y");
            double z = config.getDouble("locations.hunters.z");
            huntersLocation = new Location(Bukkit.getWorlds().get(0), x, y, z);
        }
        
        if (config.contains("locations.final")) {
            double x = config.getDouble("locations.final.x");
            double y = config.getDouble("locations.final.y");
            double z = config.getDouble("locations.final.z");
            finalLocation = new Location(Bukkit.getWorlds().get(0), x, y, z);
        }
    }

    public void setSeekerLocation(Location location) {
        this.seekerLocation = location;
        saveLocation("seeker", location);
        Bukkit.getLogger().info("[HideAndSeek] Localização do pegador definida em: " + formatLocation(location));
    }

    public void setHidersLocation(Location location) {
        this.hidersLocation = location;
        saveLocation("hiders", location);
        Bukkit.getLogger().info("[HideAndSeek] Localização dos escondidos definida em: " + formatLocation(location));
    }

    public void setHuntersLocation(Location location) {
        this.huntersLocation = location;
        saveLocation("hunters", location);
        Bukkit.getLogger().info("[HideAndSeek] Localização dos caçadores definida em: " + formatLocation(location));
    }

    public void setFinalLocation(Location location) {
        this.finalLocation = location;
        saveLocation("final", location);
        Bukkit.getLogger().info("[HideAndSeek] Localização final definida em: " + formatLocation(location));
    }

    private void saveLocation(String type, Location location) {
        FileConfiguration config = plugin.getConfig();
        config.set("locations." + type + ".x", location.getX());
        config.set("locations." + type + ".y", location.getY());
        config.set("locations." + type + ".z", location.getZ());
        config.set("locations." + type + ".world", location.getWorld().getName());
        plugin.saveConfig();
    }

    private String formatLocation(Location loc) {
        return String.format("x: %.2f, y: %.2f, z: %.2f (mundo: %s)", 
            loc.getX(), loc.getY(), loc.getZ(), loc.getWorld().getName());
    }

    public Location getSeekerLocation() {
        return seekerLocation;
    }

    public Location getHidersLocation() {
        return hidersLocation;
    }

    public Location getHuntersLocation() {
        return huntersLocation;
    }

    public Location getFinalLocation() {
        return finalLocation;
    }
} 