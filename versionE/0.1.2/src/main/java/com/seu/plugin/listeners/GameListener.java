package com.seu.plugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import com.seu.plugin.HideAndSeek;
import org.bukkit.event.entity.EntityDamageEvent;

public class GameListener implements Listener {
    private final HideAndSeek plugin;

    public GameListener(HideAndSeek plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (plugin.getGameManager().isParticipating(player)) {
            event.getDrops().clear();
            plugin.getGameManager().markPlayerAsDead(player);
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (plugin.getGameManager().isParticipating(player)) {
            // Define o ponto de respawn para a localização dos hunters
            event.setRespawnLocation(plugin.getLocationManager().getHuntersLocation());
            
            // Agenda a transformação em hunter para o próximo tick
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                plugin.getGameManager().addHunter(player);
            }, 1L);
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        
        if (item != null && item.getType() == Material.NETHER_STAR && 
            item.hasItemMeta() && item.getItemMeta().hasDisplayName() &&
            item.getItemMeta().getDisplayName().equals("§6Teleporte para área dos Caçadores")) {
            
            event.setCancelled(true);
            if (plugin.getGameManager().isParticipating(player)) {
                player.teleport(plugin.getLocationManager().getHuntersLocation());
                player.sendMessage("§aTeleportado para a área dos caçadores!");
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (plugin.getGameManager().isParticipating(player)) {
            if (player.equals(plugin.getGameManager().getSeeker())) {
                // Se o pegador sair, chama o método específico para desconexão do pegador
                plugin.getGameManager().endGameDueToSeekerQuit(player);
            } else {
                // Se for um escondedor, remove do jogo e notifica
                plugin.getGameManager().removePlayer(player, true); // true indica que é uma desconexão
            }
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        // Verifica se a entidade é um jogador
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            
            // Verifica se o jogador está participando do jogo
            if (plugin.getGameManager().isParticipating(player)) {
                // Verifica se o dano é de queda
                if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
                    // Cancela o dano de queda
                    event.setCancelled(true);
                }
            }
        }
    }
} 