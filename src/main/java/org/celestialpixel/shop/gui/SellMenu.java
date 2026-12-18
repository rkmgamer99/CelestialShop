package org.celestialpixel.shop.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.celestialpixel.shop.CelestialShopPlugin;
import org.celestialpixel.shop.data.ShopCatalog;
import org.celestialpixel.shop.data.ShopCatalog.ShopItem;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class SellMenu implements Listener {

    private static final String SELL_TITLE = CelestialShopPlugin.color("            &6&lCelestial Sell");

    private final CelestialShopPlugin plugin;

    public SellMenu(CelestialShopPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, SELL_TITLE);

        ItemStack border = makeItem(Material.BLACK_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 45; i < 54; i++) {
            inv.setItem(i, border);
        }

        inv.setItem(45, makeItem(Material.ARROW, CelestialShopPlugin.color("&eMarketplace"), List.of(CelestialShopPlugin.color("&7Back to &e/shop"))));
        inv.setItem(49, makeItem(Material.EMERALD_BLOCK, CelestialShopPlugin.color("&a&lSELL ALL"), List.of(CelestialShopPlugin.color("&7Click to sell all items above"))));
        inv.setItem(53, makeItem(Material.BARRIER, CelestialShopPlugin.color("&cCancel & Return"), List.of()));

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        if (!e.getView().getTitle().equals(SELL_TITLE)) return;

        Inventory top = e.getView().getTopInventory();
        int rawSlot = e.getRawSlot();

        // 0-44 (sell slots) AUR 54+ (player inventory) -> allow moving items freely!
        if (rawSlot < 45 || rawSlot >= top.getSize()) {
            return;
        }

        // Sirf bottom button row (45-53) ko cancel karein
        e.setCancelled(true);

        if (rawSlot == 45) {
            returnItems(player, top);
            ShopCatalog.playPageTurn(player);
            plugin.getMarketplaceMenu().open(player);
            return;
        }

        if (rawSlot == 53) {
            returnItems(player, top);
            player.closeInventory();
            return;
        }

        if (rawSlot == 49) {
            double totalEarned = 0.0;
            int soldCount = 0;
            boolean hadUnsellable = false;

            for (int i = 0; i < 45; i++) {
                ItemStack stack = top.getItem(i);
                if (stack == null || stack.getType() == Material.AIR) continue;

                Optional<ShopItem> match = plugin.getCatalog().findByMaterial(stack.getType());
                if (match.isEmpty() || match.get().sellPrice() <= 0) {
                    hadUnsellable = true;
                    continue;
                }

                totalEarned += stack.getAmount() * match.get().sellPrice();
                soldCount += stack.getAmount();
                top.setItem(i, null);
            }

            returnItems(player, top);

            if (soldCount > 0) {
                plugin.getEconomy().depositPlayer(player, totalEarned);
                ShopCatalog.playOpenTung(player);
                player.sendMessage(CelestialShopPlugin.color("&aSold &f" + soldCount + " &aitems for &e$" + String.format(Locale.US, "%.2f", totalEarned)));
            }

            if (hadUnsellable) {
                ShopCatalog.playNotSellableUmm(player);
                player.sendMessage(CelestialShopPlugin.color("&cSome items could not be sold and were returned to your inventory."));
            } else if (soldCount == 0) {
                ShopCatalog.playNotSellableUmm(player);
                player.sendMessage(CelestialShopPlugin.color("&cNo sellable items found in the GUI!"));
            }

            player.closeInventory();
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        if (!e.getView().getTitle().equals(SELL_TITLE)) return;

        for (int slot : e.getRawSlots()) {
            if (slot >= 45 && slot < 54) {
                e.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player player)) return;
        if (!e.getView().getTitle().equals(SELL_TITLE)) return;
        returnItems(player, e.getInventory());
    }

    private void returnItems(Player player, Inventory top) {
        for (int i = 0; i < 45; i++) {
            ItemStack stack = top.getItem(i);
            if (stack == null || stack.getType() == Material.AIR) continue;
            var leftovers = player.getInventory().addItem(stack);
            for (ItemStack drop : leftovers.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            top.setItem(i, null);
        }
    }

    private ItemStack makeItem(Material mat, String name, List<String> lore) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (!lore.isEmpty()) meta.setLore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
