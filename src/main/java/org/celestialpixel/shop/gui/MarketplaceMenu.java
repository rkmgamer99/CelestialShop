package org.celestialpixel.shop.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.celestialpixel.shop.CelestialShopPlugin;
import org.celestialpixel.shop.data.ShopCatalog;
import org.celestialpixel.shop.data.ShopCatalog.Category;
import org.celestialpixel.shop.data.ShopCatalog.ShopItem;

import java.util.*;

public class MarketplaceMenu implements Listener {

    private static final String MAIN_TITLE = CelestialShopPlugin.color("&8CELESTIAL &7| &6Marketplace");
    private static final String CAT_PREFIX = CelestialShopPlugin.color("&8Marketplace &7» &e");
    private static final String TRADE_PREFIX = CelestialShopPlugin.color("&8Trade &7» &6");

    private static final int PAGE_SIZE = 45; // 6x9 chest: top 45 slots items, bottom row controls

    private final CelestialShopPlugin plugin;
    private final Map<UUID, Category> openCategory = new HashMap<>();
    private final Map<UUID, Integer> openPage = new HashMap<>();
    private final Map<UUID, Boolean> sortByPrice = new HashMap<>();
    private final Map<UUID, ShopItem> selectedItem = new HashMap<>();

    public MarketplaceMenu(CelestialShopPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        openCategory.remove(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(null, 45, MAIN_TITLE);

        ItemStack pane = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, pane);
        }

        inv.setItem(10, catIcon(Category.WHATS_NEW));
        inv.setItem(11, catIcon(Category.WOOD));
        inv.setItem(12, catIcon(Category.FARM_AND_FOOD));
        inv.setItem(13, catIcon(Category.MOB_DROPS));
        inv.setItem(14, catIcon(Category.DECORATION));
        inv.setItem(16, catIcon(Category.BUILDING_BLOCKS));
        inv.setItem(28, catIcon(Category.ORES));
        inv.setItem(29, catIcon(Category.MISCELLANEOUS));
        inv.setItem(30, catIcon(Category.SPAWNERS));

        inv.setItem(34, makeItem(
                Material.HOPPER,
                CelestialShopPlugin.color("&aQuick Sell GUI"),
                List.of(CelestialShopPlugin.color("&7Click to open &e/sell"))
        ));
        inv.setItem(40, makeItem(Material.BARRIER, CelestialShopPlugin.color("&cClose"), List.of()));

        player.openInventory(inv);
    }

    private ItemStack catIcon(Category cat) {
        return makeItem(
                cat.icon,
                CelestialShopPlugin.color("&e&l" + cat.title.toUpperCase(Locale.ROOT)),
                List.of(
                        CelestialShopPlugin.color("&7Click to browse &f" + cat.title),
                        CelestialShopPlugin.color("&8CELESTIALPIXEL.ORG")
                )
        );
    }

    public void openCategory(Player player, Category category, int page) {
        List<ShopItem> list = new ArrayList<>(plugin.getCatalog().getItems(category));
        if (sortByPrice.getOrDefault(player.getUniqueId(), false)) {
            list.sort(Comparator.comparingDouble(ShopItem::buyPrice));
        }

        int maxPage = Math.max(0, (list.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));

        openCategory.put(player.getUniqueId(), category);
        openPage.put(player.getUniqueId(), safePage);

        Inventory inv = Bukkit.createInventory(null, 54, CAT_PREFIX + category.title + " (" + (safePage + 1) + "/" + (maxPage + 1) + ")");

        int start = safePage * PAGE_SIZE;
        int end = Math.min(list.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            ShopItem item = list.get(i);
            List<String> lore = new ArrayList<>();
            lore.add(CelestialShopPlugin.color("&7Buy: &a$" + formatMoney(item.buyPrice())));
            if (item.spawner() || item.sellPrice() <= 0) {
                lore.add(CelestialShopPlugin.color("&7Sell: &cNot Sellable"));
            } else {
                lore.add(CelestialShopPlugin.color("&7Sell: &e$" + formatMoney(item.sellPrice())));
            }
            lore.add(CelestialShopPlugin.color("&8Click to trade"));
            inv.setItem(i - start, makeItem(item.material(), CelestialShopPlugin.color("&f" + item.displayName()), lore));
        }

        ItemStack border = makeItem(Material.BLACK_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 45; i < 54; i++) {
            inv.setItem(i, border);
        }

        inv.setItem(45, makeItem(Material.ARROW, CelestialShopPlugin.color("&eBack"), List.of()));
        if (safePage > 0) {
            inv.setItem(48, makeItem(Material.ARROW, CelestialShopPlugin.color("&aPrevious Page"), List.of()));
        }
        inv.setItem(49, makeItem(
                Material.HOPPER,
                CelestialShopPlugin.color("&6Sort & Filter"),
                List.of(CelestialShopPlugin.color("&7Mode: &f" + (sortByPrice.getOrDefault(player.getUniqueId(), false) ? "Price (Low->High)" : "Default")))
        ));
        if (safePage < maxPage) {
            inv.setItem(50, makeItem(Material.ARROW, CelestialShopPlugin.color("&aNext Page"), List.of()));
        }
        inv.setItem(53, makeItem(Material.BARRIER, CelestialShopPlugin.color("&cClose"), List.of()));

        player.openInventory(inv);
    }

    public void openTrade(Player player, ShopItem item) {
        selectedItem.put(player.getUniqueId(), item);
        Inventory inv = Bukkit.createInventory(null, 27, TRADE_PREFIX + item.displayName());

        ItemStack pane = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, pane);
        }

        inv.setItem(4, makeItem(
                item.material(),
                CelestialShopPlugin.color("&e&l" + item.displayName()),
                List.of(
                        CelestialShopPlugin.color("&7Buy Price: &a$" + formatMoney(item.buyPrice())),
                        CelestialShopPlugin.color("&7Sell Price: " + (item.sellPrice() > 0 ? "&e$" + formatMoney(item.sellPrice()) : "&cNot Sellable"))
                )
        ));

        inv.setItem(10, buyBtn(1, item.buyPrice()));
        inv.setItem(11, buyBtn(16, item.buyPrice()));
        inv.setItem(12, buyBtn(64, item.buyPrice()));
        inv.setItem(13, makeItem(Material.CHEST, CelestialShopPlugin.color("&aBuy 5 Stacks (320)"), List.of(CelestialShopPlugin.color("&7Total: &a$" + formatMoney(item.buyPrice() * 320)))));
        inv.setItem(14, makeItem(Material.ENDER_CHEST, CelestialShopPlugin.color("&2Fill Inventory"), List.of(CelestialShopPlugin.color("&7Buy max stacks to fill space"))));

        if (!item.spawner() && item.sellPrice() > 0) {
            inv.setItem(16, makeItem(Material.GOLD_INGOT, CelestialShopPlugin.color("&6Sell All"), List.of(CelestialShopPlugin.color("&7Rate: &e$" + formatMoney(item.sellPrice()) + " &7each"))));
        } else {
            inv.setItem(16, makeItem(Material.REDSTONE_BLOCK, CelestialShopPlugin.color("&cNot Sellable"), List.of(CelestialShopPlugin.color("&7This item cannot be sold"))));
        }

        inv.setItem(22, makeItem(Material.ARROW, CelestialShopPlugin.color("&eBack"), List.of()));
        player.openInventory(inv);
    }

    private ItemStack buyBtn(int qty, double unitPrice) {
        return makeItem(
                Material.LIME_CONCRETE,
                CelestialShopPlugin.color("&aBuy " + qty),
                List.of(CelestialShopPlugin.color("&7Total: &a$" + formatMoney(unitPrice * qty)))
        );
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        String title = e.getView().getTitle();
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (title.equals(MAIN_TITLE)) {
            e.setCancelled(true);
            int slot = e.getRawSlot();
            Category cat = switch (slot) {
                case 10 -> Category.WHATS_NEW;
                case 11 -> Category.WOOD;
                case 12 -> Category.FARM_AND_FOOD;
                case 13 -> Category.MOB_DROPS;
                case 14 -> Category.DECORATION;
                case 16 -> Category.BUILDING_BLOCKS;
                case 28 -> Category.ORES;
                case 29 -> Category.MISCELLANEOUS;
                case 30 -> Category.SPAWNERS;
                default -> null;
            };
            if (cat != null) {
                ShopCatalog.playOpenTung(player);
                openCategory(player, cat, 0);
            } else if (slot == 34) {
                ShopCatalog.playOpenTung(player);
                plugin.getSellMenu().open(player);
            } else if (slot == 40) {
                player.closeInventory();
            }
            return;
        }

        if (title.startsWith(CAT_PREFIX)) {
            e.setCancelled(true);
            int slot = e.getRawSlot();
            Category cat = openCategory.get(player.getUniqueId());
            int page = openPage.getOrDefault(player.getUniqueId(), 0);
            if (cat == null) return;

            if (slot == 45) {
                ShopCatalog.playPageTurn(player);
                open(player);
            } else if (slot == 48) {
                ShopCatalog.playPageTurn(player);
                openCategory(player, cat, page - 1);
            } else if (slot == 49) {
                boolean nextSort = !sortByPrice.getOrDefault(player.getUniqueId(), false);
                sortByPrice.put(player.getUniqueId(), nextSort);
                ShopCatalog.playOpenTung(player);
                openCategory(player, cat, 0);
            } else if (slot == 50) {
                ShopCatalog.playPageTurn(player);
                openCategory(player, cat, page + 1);
            } else if (slot == 53) {
                player.closeInventory();
            } else if (slot < 45) {
                List<ShopItem> list = new ArrayList<>(plugin.getCatalog().getItems(cat));
                if (sortByPrice.getOrDefault(player.getUniqueId(), false)) {
                    list.sort(Comparator.comparingDouble(ShopItem::buyPrice));
                }
                int idx = page * PAGE_SIZE + slot;
                if (idx < list.size()) {
                    ShopCatalog.playOpenTung(player);
                    openTrade(player, list.get(idx));
                }
            }
            return;
        }

        if (title.startsWith(TRADE_PREFIX)) {
            e.setCancelled(true);
            ShopItem item = selectedItem.get(player.getUniqueId());
            if (item == null) return;

            int slot = e.getRawSlot();
            if (slot == 22) {
                ShopCatalog.playPageTurn(player);
                Category cat = openCategory.getOrDefault(player.getUniqueId(), Category.WHATS_NEW);
                int page = openPage.getOrDefault(player.getUniqueId(), 0);
                openCategory(player, cat, page);
                return;
            }

            if (slot == 10 || slot == 11 || slot == 12 || slot == 13 || slot == 14) {
                int qty = switch (slot) {
                    case 10 -> 1;
                    case 11 -> 16;
                    case 12 -> 64;
                    case 13 -> 320;
                    case 14 -> countFreeSlots(player) * item.material().getMaxStackSize();
                    default -> 0;
                };
                if (qty <= 0) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cNo free inventory space!"));
                    return;
                }
                double total = item.buyPrice() * qty;
                if (!plugin.getEconomy().has(player, total)) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cNot enough balance! Need &e$" + formatMoney(total)));
                    return;
                }
                plugin.getEconomy().withdrawPlayer(player, total);
                giveItems(player, item.material(), qty);
                ShopCatalog.playOpenTung(player);
                player.sendMessage(CelestialShopPlugin.color("&aBought &f" + qty + "x " + item.displayName() + " &afor &e$" + formatMoney(total)));
            } else if (slot == 16) {
                if (item.spawner() || item.sellPrice() <= 0) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cThis item cannot be sold!"));
                    return;
                }
                int count = countMaterial(player, item.material());
                if (count <= 0) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cYou have no &f" + item.displayName() + " &cto sell!"));
                    return;
                }
                removeMaterial(player, item.material(), count);
                double earned = count * item.sellPrice();
                plugin.getEconomy().depositPlayer(player, earned);
                ShopCatalog.playOpenTung(player);
                player.sendMessage(CelestialShopPlugin.color("&aSold &f" + count + "x " + item.displayName() + " &afor &e$" + formatMoney(earned)));
            }
        }
    }

    private int countFreeSlots(Player player) {
        int free = 0;
        ItemStack[] storage = player.getInventory().getStorageContents();
        for (ItemStack stack : storage) {
            if (stack == null || stack.getType() == Material.AIR) free++;
        }
        return free;
    }

    private void giveItems(Player player, Material mat, int amount) {
        int maxStack = mat.getMaxStackSize();
        int remaining = amount;
        while (remaining > 0) {
            int give = Math.min(remaining, maxStack);
            Map<Integer, ItemStack> left = player.getInventory().addItem(new ItemStack(mat, give));
            for (ItemStack drop : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            remaining -= give;
        }
    }

    private int countMaterial(Player player, Material mat) {
        int total = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack != null && stack.getType() == mat) total += stack.getAmount();
        }
        return total;
    }

    private void removeMaterial(Player player, Material mat, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack stack = contents[i];
            if (stack != null && stack.getType() == mat) {
                int take = Math.min(remaining, stack.getAmount());
                stack.setAmount(stack.getAmount() - take);
                if (stack.getAmount() <= 0) contents[i] = null;
                remaining -= take;
            }
        }
        player.getInventory().setStorageContents(contents);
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

    private String formatMoney(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}
