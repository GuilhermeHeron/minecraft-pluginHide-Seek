package com.seu.plugin.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import com.seu.plugin.HideAndSeek;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.NameTagVisibility;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.ArrayList;

public class GameManager {
    private final HideAndSeek plugin;
    private boolean isGameRunning;
    private boolean isOpen;  // novo campo para controlar se está aberto para entrar
    private Player seeker;
    private Set<Player> hiders;
    private Set<Player> hunters;
    private int taskId;
    private Set<Player> deadPlayers; // Novo campo para rastrear jogadores que já morreram
    private Team hiddenNameTeam;
    
    public GameManager(HideAndSeek plugin) {
        this.plugin = plugin;
        this.hiders = new HashSet<>();
        this.hunters = new HashSet<>();
        this.deadPlayers = new HashSet<>(); // Inicializa o novo Set
        this.isGameRunning = false;
        this.isOpen = false;
        setupScoreboard();
    }
    
    private void setupScoreboard() {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        Scoreboard scoreboard = manager.getMainScoreboard();
        
        // Remove a team se já existir
        if (scoreboard.getTeam("hideandseek") != null) {
            scoreboard.getTeam("hideandseek").unregister();
        }
        
        // Cria uma nova team
        hiddenNameTeam = scoreboard.registerNewTeam("hideandseek");
        hiddenNameTeam.setNameTagVisibility(NameTagVisibility.NEVER);
    }
    
    public void openGame() {
        if (isGameRunning) {
            return;
        }
        isOpen = true;
        
        // Criar componente de texto clicável
        TextComponent message = new TextComponent(plugin.getConfigManager().getMessage("game.opened"));
        message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hs join"));
        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
            new ComponentBuilder("§eClique para participar!").create()));
        
        // Enviar para todos os jogadores
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.spigot().sendMessage(message);
        }
    }
    
    public void closeGame() {
        if (isOpen && !isGameRunning) {
            isOpen = false;
            Bukkit.broadcastMessage("§e[HideAndSeek] O evento foi fechado! Não é mais possível entrar!");
        }
    }
    
    public void selectSeeker(Player player) {
        if (!isGameRunning && !isOpen) {
            hiders.remove(player);
            this.seeker = player;
            Bukkit.broadcastMessage("§e[HideAndSeek] " + player.getName() + " foi escolhido como pegador!");
        }
    }
    
    public void selectRandomSeeker() {
        if (!isGameRunning && !isOpen && !hiders.isEmpty()) {
            List<Player> players = new ArrayList<>(hiders);
            List<Player> nonAdminPlayers = new ArrayList<>();
            List<Player> adminPlayers = new ArrayList<>();

            // Separa jogadores em admins e não admins
            for (Player player : players) {
                if (player.hasPermission("hideandseek.admin")) {
                    adminPlayers.add(player);
                } else {
                    nonAdminPlayers.add(player);
                }
            }

            Random random = new Random();
            Player randomSeeker;

            // 90% de chance de selecionar um não-admin se houver algum
            if (!nonAdminPlayers.isEmpty() && (adminPlayers.isEmpty() || random.nextDouble() < 0.9)) {
                randomSeeker = nonAdminPlayers.get(random.nextInt(nonAdminPlayers.size()));
            } else {
                // Seleciona um admin apenas se não houver não-admins ou nos 10% restantes
                randomSeeker = adminPlayers.get(random.nextInt(adminPlayers.size()));
            }

            selectSeeker(randomSeeker);
        }
    }
    
    public void startGame() {
        if (isGameRunning || isOpen || seeker == null) return;
        
        isGameRunning = true;
        
        // Equipar o seeker
        equipSeeker(seeker);
        
        // Limpar inventário de todos os hiders
        for (Player hider : hiders) {
            hider.getInventory().clear();
            hider.getInventory().setArmorContents(null);
            hider.updateInventory();
        }
        
        // Ocultar nicks
        hidePlayerNames();
        
        // Teleportar jogadores
        teleportPlayers();
        
        // Iniciar countdown
        startCountdown();
        
        Bukkit.broadcastMessage("§a[HideAndSeek] O jogo começou! Boa sorte a todos!");
    }
    
    private void teleportPlayers() {
        Location seekerLoc = plugin.getLocationManager().getSeekerLocation();
        Location hidersLoc = plugin.getLocationManager().getHidersLocation();
        
        seeker.teleport(seekerLoc);
        for (Player hider : hiders) {
            hider.teleport(hidersLoc);
        }
    }
    
    private void equipSeeker(Player player) {
        PlayerInventory inv = player.getInventory();
        inv.clear();
        
        // Criar armadura inquebrável
        ItemStack helmet = new ItemStack(Material.DIAMOND_HELMET);
        ItemStack chestplate = new ItemStack(Material.DIAMOND_CHESTPLATE);
        ItemStack leggings = new ItemStack(Material.DIAMOND_LEGGINGS);
        ItemStack boots = new ItemStack(Material.DIAMOND_BOOTS);
        
        // Adicionar Unbreaking III em toda a armadura
        helmet.addEnchantment(Enchantment.DURABILITY, 3);
        chestplate.addEnchantment(Enchantment.DURABILITY, 3);
        leggings.addEnchantment(Enchantment.DURABILITY, 3);
        boots.addEnchantment(Enchantment.DURABILITY, 3);
        
        inv.setHelmet(helmet);
        inv.setChestplate(chestplate);
        inv.setLeggings(leggings);
        inv.setBoots(boots);
        
        // Criar espada inquebrável
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        sword.addEnchantment(Enchantment.DURABILITY, 3);
        
        // Criar arco inquebrável
        ItemStack bow = new ItemStack(Material.BOW);
        bow.addEnchantment(Enchantment.ARROW_INFINITE, 1);
        bow.addEnchantment(Enchantment.DURABILITY, 3);
        
        ItemStack arrow = new ItemStack(Material.ARROW);
        
        inv.addItem(sword);
        inv.addItem(bow);
        inv.setItem(27, arrow);
        
        player.updateInventory();
    }
    
    private void startCountdown() {
        int gameTime = plugin.getConfig().getInt("game-time", 600); // 10 minutos padrão
        
        taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {
            int timeLeft = gameTime;
            
            @Override
            public void run() {
                if (timeLeft <= 0) {
                    endGame(false); // Hiders vencem
                    return;
                }
                
                // Envia mensagem a cada 30 segundos
                if (timeLeft % 30 == 0) {
                    int minutes = timeLeft / 60;
                    int seconds = timeLeft % 60;
                    String timeMsg = String.format("§e[HideAndSeek] Tempo restante: %d:%02d", minutes, seconds);
                    
                    // Envia mensagem apenas para os participantes
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (isParticipating(p)) {
                            p.sendMessage(timeMsg);
                        }
                    }
                }
                
                timeLeft--;
            }
        }, 0L, 20L); // Executa a cada segundo
    }
    
    public void endGame(boolean seekerWin) {
        if (!isGameRunning) return;
        
        // Cancela o timer
        if (taskId != 0) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = 0;
        }
        
        // Mostrar nicks novamente
        showPlayerNames();
        
        // Limpar inventário e teleportar todos os participantes
        Location finalLoc = plugin.getLocationManager().getFinalLocation();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (isParticipating(p)) {
                p.getInventory().clear();
                p.getInventory().setHelmet(null);
                p.getInventory().setChestplate(null);
                p.getInventory().setLeggings(null);
                p.getInventory().setBoots(null);
                p.updateInventory();
                p.teleport(finalLoc);
            }
        }
        
        String winMessage;
        if (seekerWin) {
            winMessage = plugin.getConfigManager().getMessage("game.seeker-wins");
        } else {
            winMessage = plugin.getConfigManager().getMessage("game.hiders-win");
        }
        Bukkit.broadcastMessage(winMessage);
        
        reset();
    }
    
    public void endGameDueToSeekerQuit(Player seeker) {
        if (!isGameRunning) return;

        // Cancela o timer
        if (taskId != 0) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = 0;
        }

        // Mostrar nicks novamente
        showPlayerNames();

        // Limpar inventário e teleportar todos os participantes
        Location finalLoc = plugin.getLocationManager().getFinalLocation();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (isParticipating(p)) {
                p.getInventory().clear();
                p.getInventory().setHelmet(null);
                p.getInventory().setChestplate(null);
                p.getInventory().setLeggings(null);
                p.getInventory().setBoots(null);
                p.updateInventory();
                p.teleport(finalLoc);
            }
        }

        Bukkit.broadcastMessage("§e[HideAndSeek] O pegador " + seeker.getName() + " caiu do evento, por isso os escondedores ganharam!");

        reset();
    }
    
    private void reset() {
        isGameRunning = false;
        isOpen = false;
        seeker = null;
        hiders.clear();
        hunters.clear();
        deadPlayers.clear();
        
        // Garante que o timer está cancelado
        if (taskId != 0) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = 0;
        }
    }
    
    public boolean isParticipating(Player player) {
        return (seeker != null && seeker.equals(player)) || hiders.contains(player) || hunters.contains(player);
    }
    
    public void addHider(Player player) {
        // Verifica se o jogador tem permissão para ignorar a verificação do inventário
        if (!player.hasPermission("hideandseek.admin") && !player.isOp()) {
            // Verifica se o inventário está vazio
            if (!isInventoryEmpty(player)) {
                // Envia título na tela
                player.sendTitle(
                    "§c§lATENÇÃO!",
                    "§fEsvazie seu inventário para participar"
                );
                
                // Envia mensagem no chat
                player.sendMessage(plugin.getConfigManager().getMessage("commands.inventory-not-empty"));
                return;
            }
        }
        
        hiders.add(player);
        player.getInventory().clear(); // Garante que o inventário está vazio
    }
    
    private boolean isInventoryEmpty(Player player) {
        PlayerInventory inv = player.getInventory();
        
        // Verifica armadura
        if (inv.getHelmet() != null) return false;
        if (inv.getChestplate() != null) return false;
        if (inv.getLeggings() != null) return false;
        if (inv.getBoots() != null) return false;
        
        // Verifica itens no inventário
        for (ItemStack item : inv.getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                return false;
            }
        }
        
        return true;
    }
    
    public void addHunter(Player player) {
        if (hiders.contains(player)) {
            hiders.remove(player);
        }
        hunters.add(player);
        
        // Adiciona o caçador à team para esconder o nick
        if (isGameRunning && hiddenNameTeam != null) {
            hiddenNameTeam.addEntry(player.getName());
        }
        
        equipHunter(player);
        
        Bukkit.broadcastMessage("§e[HideAndSeek] " + player.getName() + " agora é um caçador!");
    }
    
    private void equipHunter(Player player) {
        PlayerInventory inv = player.getInventory();
        inv.clear();
        
        // Criar armadura inquebrável
        ItemStack helmet = new ItemStack(Material.GOLD_HELMET);
        ItemStack chestplate = new ItemStack(Material.GOLD_CHESTPLATE);
        ItemStack leggings = new ItemStack(Material.GOLD_LEGGINGS);
        ItemStack boots = new ItemStack(Material.GOLD_BOOTS);
        
        // Adicionar Unbreaking III em toda a armadura
        helmet.addEnchantment(Enchantment.DURABILITY, 3);
        chestplate.addEnchantment(Enchantment.DURABILITY, 3);
        leggings.addEnchantment(Enchantment.DURABILITY, 3);
        boots.addEnchantment(Enchantment.DURABILITY, 3);
        
        inv.setHelmet(helmet);
        inv.setChestplate(chestplate);
        inv.setLeggings(leggings);
        inv.setBoots(boots);
        
        // Criar espada inquebrável
        ItemStack sword = new ItemStack(Material.GOLD_SWORD);
        sword.addEnchantment(Enchantment.DURABILITY, 3);
        
        // Criar arco inquebrável
        ItemStack bow = new ItemStack(Material.BOW);
        bow.addEnchantment(Enchantment.ARROW_INFINITE, 1);
        bow.addEnchantment(Enchantment.DURABILITY, 3);
        
        // Criar item de teleporte (Estrela do Nether)
        ItemStack teleportItem = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = teleportItem.getItemMeta();
        meta.setDisplayName("§6Teleporte para área dos Caçadores");
        List<String> lore = new ArrayList<>();
        lore.add("§7Clique com o botão direito para se teleportar");
        meta.setLore(lore);
        teleportItem.setItemMeta(meta);
        
        ItemStack arrow = new ItemStack(Material.ARROW);
        
        inv.addItem(sword);
        inv.addItem(bow);
        inv.addItem(teleportItem); // Adiciona o item de teleporte
        inv.setItem(27, arrow);
        
        player.updateInventory();
    }
    
    public boolean isGameRunning() {
        return isGameRunning;
    }
    
    public Player getSeeker() {
        return seeker;
    }
    
    public Set<Player> getHiders() {
        return new HashSet<>(hiders);
    }
    
    public Set<Player> getHunters() {
        return new HashSet<>(hunters);
    }
    
    public boolean isOpen() {
        return isOpen;
    }

    public void markPlayerAsDead(Player player) {
        deadPlayers.add(player);
        
        // Verifica se todos os hiders já morreram pelo menos uma vez
        boolean allHidersDied = true;
        for (Player hider : hiders) {
            if (!deadPlayers.contains(hider)) {
                allHidersDied = false;
                break;
            }
        }
        
        if (allHidersDied) {
            // Agenda o fim do jogo para o próximo tick
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                endGame(true); // Seeker vence
            }, 1L);
        }
    }

    public void removePlayer(Player player) {
        removePlayer(player, false);
    }

    public void removePlayer(Player player, boolean disconnected) {
        if (isGameRunning) {
            hiders.remove(player);
            hunters.remove(player);
            deadPlayers.remove(player);
            
            // Remove o jogador da team que oculta nicks
            if (hiddenNameTeam != null) {
                hiddenNameTeam.removeEntry(player.getName());
            }
            
            // Limpa o inventário do jogador
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.updateInventory();
            
            // Mensagem específica para desconexão
            if (disconnected) {
                Bukkit.broadcastMessage("§e[HideAndSeek] " + player.getName() + " caiu e foi removido do evento!");
            }
            
            // Verifica se ainda há escondedores
            if (hiders.isEmpty()) {
                // Se não houver mais escondedores, o pegador vence
                endGame(true);
            }
        } else {
            // Se o jogo não estiver rodando, apenas remove normalmente
            hiders.remove(player);
            hunters.remove(player);
            deadPlayers.remove(player);
            
            // Limpa o inventário do jogador
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.updateInventory();
            
            // Notifica outros jogadores
            if (!disconnected) {
                Bukkit.broadcastMessage(plugin.getConfigManager().getMessage("game.player-left", "%player%", player.getName()));
            }
        }
    }

    private void hidePlayerNames() {
        // Adiciona o pegador à team
        if (seeker != null) {
            hiddenNameTeam.addEntry(seeker.getName());
        }
        
        // Adiciona os escondidos à team
        for (Player hider : hiders) {
            hiddenNameTeam.addEntry(hider.getName());
        }
        
        // Adiciona os caçadores à team
        for (Player hunter : hunters) {
            hiddenNameTeam.addEntry(hunter.getName());
        }
    }

    private void showPlayerNames() {
        // Remove todos os jogadores da team
        if (hiddenNameTeam != null) {
            for (String entry : hiddenNameTeam.getEntries()) {
                hiddenNameTeam.removeEntry(entry);
            }
        }
    }
} 