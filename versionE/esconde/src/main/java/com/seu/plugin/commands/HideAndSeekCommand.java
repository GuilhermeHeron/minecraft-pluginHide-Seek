package com.seu.plugin.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import com.seu.plugin.HideAndSeek;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;

public class HideAndSeekCommand implements CommandExecutor {
    private final HideAndSeek plugin;

    public HideAndSeekCommand(HideAndSeek plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("commands.player-only"));
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage(plugin.getConfigManager().getMessage("commands.usage"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "open":
                if (!player.hasPermission("hideandseek.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.no-permission"));
                    return true;
                }
                plugin.getGameManager().openGame();
                break;

            case "close":
                if (!player.hasPermission("hideandseek.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.no-permission"));
                    return true;
                }
                plugin.getGameManager().closeGame();
                if (args.length > 1) {
                    if (args[1].equalsIgnoreCase("random")) {
                        plugin.getGameManager().selectRandomSeeker();
                    } else {
                        Player target = Bukkit.getPlayer(args[1]);
                        if (target != null && plugin.getGameManager().getHiders().contains(target)) {
                            plugin.getGameManager().selectSeeker(target);
                        } else {
                            player.sendMessage(plugin.getConfigManager().getMessage("commands.player-not-found"));
                        }
                    }
                }
                break;

            case "start":
                if (!player.hasPermission("hideandseek.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.no-permission"));
                    return true;
                }
                plugin.getGameManager().startGame();
                break;

            case "join":
                if (!plugin.getGameManager().isOpen()) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.event-not-open"));
                    return true;
                }
                if (plugin.getGameManager().isParticipating(player)) {
                    TextComponent message = new TextComponent(plugin.getConfigManager().getMessage("commands.already-joined"));
                    message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hs leave"));
                    message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                        new ComponentBuilder("§eClique para sair do evento!").create()));
                    player.spigot().sendMessage(message);
                    return true;
                }
                plugin.getGameManager().addHider(player);
                
                // Nova mensagem clicável de sucesso
                TextComponent joinMessage = new TextComponent(plugin.getConfigManager().getMessage("commands.joined-success"));
                joinMessage.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hs leave"));
                joinMessage.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                    new ComponentBuilder("§eClique para sair do evento!").create()));
                player.spigot().sendMessage(joinMessage);
                
                Bukkit.broadcastMessage(plugin.getConfigManager().getMessage("game.player-joined", "%player%", player.getName()));
                break;

            case "leave":
                if (!plugin.getGameManager().isParticipating(player)) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.not-participating"));
                    return true;
                }
                if (plugin.getGameManager().isGameRunning()) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.cant-leave-started"));
                    return true;
                }
                plugin.getGameManager().removePlayer(player);
                player.sendMessage(plugin.getConfigManager().getMessage("commands.left-event"));
                break;

            case "setlocation":
                if (!player.hasPermission("hideandseek.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.no-permission"));
                    return true;
                }
                handleSetLocation(player, args);
                break;

            case "end":
                if (!player.hasPermission("hideandseek.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.no-permission"));
                    return true;
                }
                if (!plugin.getGameManager().isGameRunning()) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.game-not-running"));
                    return true;
                }
                plugin.getGameManager().endGame(true);
                Bukkit.broadcastMessage("§c[HideAndSeek] O evento foi encerrado por um administrador!");
                break;

            case "admin":
                if (!player.hasPermission("hideandseek.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("commands.no-permission"));
                    return true;
                }
                ItemStack adminItem = new ItemStack(Material.NAME_TAG);
                ItemMeta meta = adminItem.getItemMeta();
                meta.setDisplayName("§6Gerenciador do Hide and Seek");
                List<String> lore = new ArrayList<>();
                lore.add("§7Clique com o botão direito");
                lore.add("§7para abrir o menu de gerenciamento");
                meta.setLore(lore);
                adminItem.setItemMeta(meta);
                player.getInventory().addItem(adminItem);
                player.sendMessage("§aVocê recebeu o item de gerenciamento do Hide and Seek!");
                break;

            default:
                player.sendMessage(plugin.getConfigManager().getMessage("commands.unknown-command"));
                break;
        }

        return true;
    }

    private void handleSetLocation(Player player, String[] args) {
        if (args.length != 2) {
            player.sendMessage(plugin.getConfigManager().getMessage("commands.location-usage"));
            return;
        }

        Location loc = player.getLocation();
        String type = args[1].toLowerCase();
        boolean validLocation = true;

        switch (type) {
            case "pegador":
                plugin.getLocationManager().setSeekerLocation(loc);
                break;
            case "escondidos":
                plugin.getLocationManager().setHidersLocation(loc);
                break;
            case "caçadores":
                plugin.getLocationManager().setHuntersLocation(loc);
                break;
            case "final":
                plugin.getLocationManager().setFinalLocation(loc);
                break;
            default:
                validLocation = false;
                player.sendMessage(plugin.getConfigManager().getMessage("commands.invalid-location"));
                return;
        }

        if (validLocation) {
            player.sendMessage(plugin.getConfigManager().getMessage("commands.location-set", 
                "%type%", type,
                "%x%", String.format("%.1f", loc.getX()),
                "%y%", String.format("%.1f", loc.getY()),
                "%z%", String.format("%.1f", loc.getZ())
            ));
        }
    }
} 