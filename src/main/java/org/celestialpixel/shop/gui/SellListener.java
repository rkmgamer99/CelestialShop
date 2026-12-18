package org.celestialpixel.shop.gui;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.celestialpixel.shop.CelestialShop;

public class SellListener implements Listener {

    private final CelestialShop plugin;

    public SellListener(CelestialShop plugin) {
        this.plugin = plugin;
    }

    private boolean isSellMenu(String rawTitle) {
        return ChatColor.stripColor(rawTitle).trim().equalsIgnoreCase(SellGUI.TITLE_TEXT);
    }

    @EventHandler
    public void onSellClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        if (!isSellMenu(e.getView().getTitle())) return;

        Inventory top = e.getView().getTopInventory();
        int rawSlot = e.getRawSlot();

        // Player ki apni inventory mein click -> allow (item utha/shift-click kar sake)
        if (rawSlot >= top.getSize()) {
            return;
        }

        // Bottom control row (slots 36 to 44) -> cancel so buttons stay locked
        int buttonStartSlot = top.getSize() - 9;
        if (rawSlot >= buttonStartSlot) {
            e.setCancelled(true);

            // Sell Button (Slot 40)
            if (rawSlot == 40) {
                double totalEarned = 0.0;
                int soldCount = 0;

                for (int i = 0; i < buttonStartSlot; i++) {
                    ItemStack item = top.getItem(i);
                    if (item == null || item.getType() == Material.AIR) continue;

                    double unitSellPrice = plugin.getSellPrice(item.getType());
                    if (unitSellPrice > 0) {
                        totalEarned += unitSellPrice * item.getAmount();
                        soldCount += item.getAmount();
                        top.setItem(i, null);
                    } else {
                        returnItem(player, item);
                        top.setItem(i, null);
                    }
                }

                if (totalEarned > 0) {
                    plugin.getEconomy().depositPlayer(player, totalEarned);
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1.2f);
                    player.sendMessage(ChatColor.GREEN + "Sold " + soldCount + " items for $" + String.format("%.2f", totalEarned) + "!");
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                    player.sendMessage(ChatColor.RED + "No sellable items placed!");
                }
            } else if (rawSlot == 44) {
                player.closeInventory();
            }
        }
        // Slots 0-35: Cancel NAHI kiya hai, taaki player aasani se item rakh aur nikal sake!
    }

    @EventHandler
    public void onSellDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        if (!isSellMenu(e.getView().getTitle())) return;

        int buttonStartSlot = e.getView().getTopInventory().getSize() - 9;
        for (int slot : e.getRawSlots()) {
            if (slot >= buttonStartSlot && slot < e.getView().getTopInventory().getSize()) {
                e.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onSellClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player player)) return;
        if (!isSellMenu(e.getView().getTitle())) return;

        Inventory top = e.getView().getTopInventory();
        int buttonStartSlot = top.getSize() - 9;

        for (int i = 0; i < buttonStartSlot; i++) {
            ItemStack item = top.getItem(i);
            if (item != null && item.getType() != Material.AIR) {
                returnItem(player, item);
                top.setItem(i, null);
            }
        }
    }

    private void returnItem(Player player, ItemStack item) {
        player.getInventory().addItem(item).values()
                .forEach(left -> player.getWorld().dropItem(player.getLocation(), left));
    }
}
