package com.seu.plugin;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import com.seu.plugin.manager.GameManager;
import com.seu.plugin.manager.LocationManager;
import com.seu.plugin.manager.ConfigManager;
import com.seu.plugin.commands.HideAndSeekCommand;
import com.seu.plugin.listeners.GameListener;
import com.seu.plugin.menu.AdminMenu;
import com.seu.plugin.listeners.MenuListener;

public class HideAndSeek extends JavaPlugin {
    private GameManager gameManager;
    private LocationManager locationManager;
    private ConfigManager configManager;
    private AdminMenu adminMenu;
    
    @Override
    public void onEnable() {
        // Salvar configurações padrão
        saveDefaultConfig();
        saveResource("messages.yml", false);
        
        // Inicializar gerenciadores
        this.configManager = new ConfigManager(this);
        this.locationManager = new LocationManager(this);
        this.gameManager = new GameManager(this);
        
        this.adminMenu = new AdminMenu(this);
        
        // Registrar comandos
        getCommand("hideandseek").setExecutor(new HideAndSeekCommand(this));
        
        // Registrar eventos
        Bukkit.getPluginManager().registerEvents(new GameListener(this), this);
        Bukkit.getPluginManager().registerEvents(new MenuListener(this), this);
        
        getLogger().info("HideAndSeek foi ativado com sucesso!");
    }
    
    @Override
    public void onDisable() {
        if (gameManager != null && gameManager.isGameRunning()) {
            gameManager.endGame(true);
        }
        getLogger().info("HideAndSeek foi desativado!");
    }
    
    public GameManager getGameManager() {
        return gameManager;
    }
    
    public LocationManager getLocationManager() {
        return locationManager;
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public AdminMenu getAdminMenu() {
        return adminMenu;
    }
} 