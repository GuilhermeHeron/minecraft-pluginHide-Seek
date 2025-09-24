package com.seu.plugin.listeners;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import com.seu.plugin.HideAndSeek;

public class MenuListener implements Listener {
    private final HideAndSeek plugin;

    public MenuListener(HideAndSeek plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item != null && item.getType() == Material.NAME_TAG && 
            item.hasItemMeta() && item.getItemMeta().hasDisplayName() &&
            item.getItemMeta().getDisplayName().equals("§6Gerenciador do Hide and Seek")) {
            
            event.setCancelled(true);
            if (player.hasPermission("hideandseek.admin")) {
                plugin.getAdminMenu().openMainMenu(player);
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        String title = event.getView().getTitle();
        if (title.equals("§8Gerenciar Hide and Seek")) {
            event.setCancelled(true);
            handleMainMenuClick(player, clickedItem);
        }
        else if (title.equals("§8Jogadores Participantes")) {
            event.setCancelled(true);
            handlePlayersMenuClick(player, clickedItem);
        }
    }

    private void handleMainMenuClick(Player player, ItemStack clickedItem) {
        if (!clickedItem.hasItemMeta()) return;
        String itemName = clickedItem.getItemMeta().getDisplayName();

        switch (itemName) {
            case "§aAbrir Evento":
                player.performCommand("hs open");
                player.closeInventory();
                break;
            case "§cFechar Evento (Aleatório)":
                player.performCommand("hs close random");
                player.closeInventory();
                break;
            case "§bIniciar Evento":
                player.performCommand("hs start");
                player.closeInventory();
                break;
            case "§4Encerrar Evento":
                player.performCommand("hs end");
                player.closeInventory();
                break;
            case "§eVer Jogadores":
                plugin.getAdminMenu().openPlayersMenu(player);
                break;
        }
    }

    private void handlePlayersMenuClick(Player player, ItemStack clickedItem) {
        if (!clickedItem.hasItemMeta()) return;
        String itemName = clickedItem.getItemMeta().getDisplayName();

        if (itemName.equals("§cVoltar")) {
            plugin.getAdminMenu().openMainMenu(player);
            return;
        }

        if (clickedItem.getType() == Material.SKULL_ITEM) {
            String playerName = itemName.substring(2); // Remove o §e do início
            player.performCommand("hs close " + playerName);
            player.closeInventory();
        }
    }
} 