package org.celestialpixel.shop.gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.celestialpixel.shop.CelestialShop;

import java.util.Arrays;

public class SellGUI {

    public static final String TITLE_TEXT = "Celestial Sell";
    public static final String CENTERED_TITLE = ChatColor.DARK_GRAY + "            " + ChatColor.GOLD + ChatColor.BOLD + TITLE_TEXT;

    private final CelestialShop plugin;

    public SellGUI(CelestialShop plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        // 4 rows (0-35) items rakhne ke liye + 1 bottom row (36-44) buttons ke liye
        Inventory inv = Bukkit.createInventory(null, 45, CENTERED_TITLE);

        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 36; i < 45; i++) {
            inv.setItem(i, glass);
        }

        // Center Sell Confirm Button (Slot 40)
        ItemStack sellBtn = createItem(
                Material.LIME_DYE,
                ChatColor.GREEN + "" + ChatColor.BOLD + "Sell All Items",
                ChatColor.GRAY + "Upar items rakhkar yahan click karo.",
                ChatColor.YELLOW + "Exact sell rate par paise milenge!"
        );
        inv.setItem(40, sellBtn);

        // Close / Cancel Button (Slot 44)
        ItemStack closeBtn = createItem(
                Material.RED_DYE,
                ChatColor.RED + "" + ChatColor.BOLD + "Close",
                ChatColor.GRAY + "Leftover items wapas mil jayenge."
        );
        inv.setItem(44, closeBtn);

        player.openInventory(inv);
    }

    private ItemStack createItem(Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) meta.setLore(Arrays.asList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }
}
