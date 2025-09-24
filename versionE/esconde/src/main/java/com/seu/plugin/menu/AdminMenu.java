package com.seu.plugin.menu;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import com.seu.plugin.HideAndSeek;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AdminMenu {
    private final HideAndSeek plugin;

    public AdminMenu(HideAndSeek plugin) {
        this.plugin = plugin;
    }

    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8Gerenciar Hide and Seek");

        // Item para abrir o evento
        ItemStack openItem = createItem(Material.EMERALD, "§aAbrir Evento", 
            "§7Clique para abrir o evento", "§7para novos jogadores");

        // Item para fechar o evento com pegador aleatório
        ItemStack closeRandomItem = createItem(Material.REDSTONE, "§cFechar Evento (Aleatório)", 
            "§7Clique para fechar o evento", "§7e escolher um pegador aleatório");

        // Item para iniciar o evento
        ItemStack startItem = createItem(Material.DIAMOND, "§bIniciar Evento", 
            "§7Clique para iniciar o evento");

        // Item para encerrar o evento
        ItemStack endItem = createItem(Material.BARRIER, "§4Encerrar Evento", 
            "§7Clique para encerrar o evento");

        // Item para ver lista de jogadores
        ItemStack playersItem = createItem(Material.SKULL_ITEM, (byte)3, "§eVer Jogadores", 
            "§7Clique para ver a lista", "§7de jogadores participantes");

        // Posicionar itens
        inv.setItem(10, openItem);
        inv.setItem(12, closeRandomItem);
        inv.setItem(14, startItem);
        inv.setItem(16, endItem);
        inv.setItem(22, playersItem);

        player.openInventory(inv);
    }

    public void openPlayersMenu(Player player) {
        Set<Player> participants = plugin.getGameManager().getHiders();
        int size = ((participants.size() + 8) / 9) * 9; // Arredondar para múltiplo de 9
        size = Math.min(54, Math.max(27, size)); // Mínimo 27, máximo 54

        Inventory inv = Bukkit.createInventory(null, size, "§8Jogadores Participantes");

        // Item para voltar ao menu principal
        ItemStack backItem = createItem(Material.ARROW, "§cVoltar", 
            "§7Clique para voltar ao", "§7menu principal");
        inv.setItem(size - 5, backItem);

        int slot = 0;
        for (Player participant : participants) {
            ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (byte)3);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwner(participant.getName());
            meta.setDisplayName("§e" + participant.getName());
            List<String> lore = new ArrayList<>();
            lore.add("§7Clique para selecionar como");
            lore.add("§7pegador e fechar o evento");
            meta.setLore(lore);
            head.setItemMeta(meta);
            
            inv.setItem(slot++, head);
        }

        player.openInventory(inv);
    }

    private ItemStack createItem(Material material, String name, String... lore) {
        return createItem(material, (byte)0, name, lore);
    }

    private ItemStack createItem(Material material, byte data, String name, String... lore) {
        ItemStack item = new ItemStack(material, 1, data);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        
        List<String> loreList = new ArrayList<>();
        for (String line : lore) {
            loreList.add(line);
        }
        meta.setLore(loreList);
        
        item.setItemMeta(meta);
        return item;
    }
} 