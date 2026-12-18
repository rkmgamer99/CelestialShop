package org.celestialpixel.shop.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.celestialpixel.shop.CelestialShopPlugin;
import org.celestialpixel.shop.data.ShopCatalog;
import org.celestialpixel.shop.data.ShopCatalog.Category;
import org.celestialpixel.shop.data.ShopCatalog.ShopItem;

import java.util.*;

public class MarketplaceMenu implements Listener {

    private static final String MAIN_TITLE = CelestialShopPlugin.color("&8Marketplace");
    private static final String CAT_PREFIX = CelestialShopPlugin.color("&8");
    private static final String SPAWNER_CONFIRM_TITLE = CelestialShopPlugin.color("&8Spawner Purchase");

    private static final int PAGE_SIZE = 45;

    private final CelestialShopPlugin plugin;
    private final Map<UUID, Category> openCategory = new HashMap<>();
    private final Map<UUID, Integer> openPage = new HashMap<>();
    private final Map<UUID, Integer> sortMode = new HashMap<>();
    private final Map<UUID, ShopItem> selectedItem = new HashMap<>();

    public MarketplaceMenu(CelestialShopPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        openCategory.remove(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(null, 36, MAIN_TITLE);

        ItemStack pane = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, pane);

        inv.setItem(4, makeItem(
                Material.NETHER_STAR,
                CelestialShopPlugin.color("&e&lWHAT'S NEW"),
                List.of(
                        CelestialShopPlugin.color("&8CELESTIAL"),
                        "",
                        CelestialShopPlugin.color("&f331 items &7were added to the shop."),
                        CelestialShopPlugin.color("&7Every new item in one list."),
                        "",
                        CelestialShopPlugin.color("&8■ &fWood: &e48"),
                        CelestialShopPlugin.color("&8■ &fFarm & Food: &e12"),
                        CelestialShopPlugin.color("&8■ &fDecoration: &e44"),
                        CelestialShopPlugin.color("&8■ &fBuilding Blocks: &e196"),
                        CelestialShopPlugin.color("&8■ &fOres: &e3"),
                        CelestialShopPlugin.color("&8■ &fMiscellaneous: &e28"),
                        "",
                        CelestialShopPlugin.color("&e→ Click to Browse")
                )
        ));

        inv.setItem(10, catIcon(Category.WOOD));
        inv.setItem(11, catIcon(Category.FARM_AND_FOOD));
        inv.setItem(12, catIcon(Category.MOB_DROPS));
        inv.setItem(13, catIcon(Category.DECORATION));
        inv.setItem(14, catIcon(Category.BUILDING_BLOCKS));
        inv.setItem(15, catIcon(Category.ORES));
        inv.setItem(16, catIcon(Category.MISCELLANEOUS));

        inv.setItem(22, makeItem(
                Material.SPAWNER,
                CelestialShopPlugin.color("&d&lSPAWNERS"),
                List.of(
                        CelestialShopPlugin.color("&7Real SmartSpawners for your farms."),
                        CelestialShopPlugin.color("&aUnlimited Stock &7— buy anytime!"),
                        "",
                        CelestialShopPlugin.color("&e→ Click to Browse Spawners")
                )
        ));

        inv.setItem(31, makeItem(Material.BARRIER, CelestialShopPlugin.color("&cClose"), List.of()));
        player.openInventory(inv);
    }

    private ItemStack catIcon(Category cat) {
        int actualCount = plugin.getCatalog().getItems(cat).size();
        return makeItem(
                cat.icon,
                CelestialShopPlugin.color("&e&l" + cat.title.toUpperCase(Locale.ROOT)),
                List.of(
                        CelestialShopPlugin.color("&8CELESTIAL"),
                        "",
                        CelestialShopPlugin.color("&7| Browse the " + cat.title.toLowerCase(Locale.ROOT) + " market."),
                        "",
                        CelestialShopPlugin.color("&6Stats"),
                        CelestialShopPlugin.color("&8■ &fItems: &e" + actualCount),
                        CelestialShopPlugin.color("&8■ &fIn demand: &a▲ " + cat.inDemand + " &8· &fOn sale: &c▼ " + cat.onSale),
                        "",
                        CelestialShopPlugin.color("&e→ Click to Browse")
                )
        );
    }

    public void openCategory(Player player, Category category, int page) {
        if (category == Category.SPAWNERS) {
            openSpawners(player, page);
            return;
        }

        List<ShopItem> list = getSortedItems(player, category);
        int maxPage = Math.max(0, (list.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));

        openCategory.put(player.getUniqueId(), category);
        openPage.put(player.getUniqueId(), safePage);

        Inventory inv = Bukkit.createInventory(null, 54, CAT_PREFIX + category.title);

        int start = safePage * PAGE_SIZE;
        int end = Math.min(list.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            ShopItem item = list.get(i);
            List<String> lore = new ArrayList<>();
            lore.add(CelestialShopPlugin.color("&8CELESTIAL"));
            lore.add("");
            lore.add(CelestialShopPlugin.color("&7Buy: &a$" + formatMoney(item.buyPrice())));
            if (item.sellPrice() <= 0) {
                lore.add(CelestialShopPlugin.color("&7Sell: &cNot Sellable"));
            } else {
                lore.add(CelestialShopPlugin.color("&7Sell: &e$" + formatMoney(item.sellPrice())));
            }
            lore.add("");
            lore.add(CelestialShopPlugin.color("&e→ Click to Trade"));
            inv.setItem(i - start, makeItem(item.material(), CelestialShopPlugin.color("&f" + item.displayName()), lore));
        }

        ItemStack border = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 45; i < 54; i++) inv.setItem(i, border);

        inv.setItem(45, makeItem(Material.ARROW, CelestialShopPlugin.color("&eBack"), List.of(CelestialShopPlugin.color("&7Back to Marketplace"))));

        if (safePage > 0) {
            inv.setItem(48, makeItem(Material.ARROW, CelestialShopPlugin.color("&ePrevious Page"), List.of(CelestialShopPlugin.color("&7Page " + safePage + "/" + (maxPage + 1)))));
        }

        inv.setItem(49, makeItem(Material.BARRIER, CelestialShopPlugin.color("&cClose"), List.of()));

        if (safePage < maxPage) {
            inv.setItem(50, makeItem(Material.ARROW, CelestialShopPlugin.color("&eNext Page"), List.of(CelestialShopPlugin.color("&7Page " + (safePage + 2) + "/" + (maxPage + 1)))));
        }

        int mode = sortMode.getOrDefault(player.getUniqueId(), 0);
        String modeName = mode == 0 ? "Featured" : (mode == 1 ? "Name (A→Z)" : "Price (Low→High)");
        String nextMode = mode == 0 ? "Name (A→Z)" : (mode == 1 ? "Price (Low→High)" : "Featured");
        inv.setItem(53, makeItem(
                Material.HOPPER,
                CelestialShopPlugin.color("&d&lSORT & FILTER"),
                List.of(
                        CelestialShopPlugin.color("&8CELESTIAL"),
                        "",
                        CelestialShopPlugin.color("&8■ &7Showing: &f" + modeName),
                        CelestialShopPlugin.color("&8■ &7Items: &f" + list.size()),
                        "",
                        CelestialShopPlugin.color("&e→ Click for " + nextMode)
                )
        ));

        player.openInventory(inv);
    }

    private void openSpawners(Player player, int page) {
        List<ShopItem> spawners = plugin.getCatalog().getItems(Category.SPAWNERS);
        int maxPage = Math.max(0, (spawners.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));

        openCategory.put(player.getUniqueId(), Category.SPAWNERS);
        openPage.put(player.getUniqueId(), safePage);

        Inventory inv = Bukkit.createInventory(null, 54, CAT_PREFIX + "Spawners");

        int start = safePage * PAGE_SIZE;
        int end = Math.min(spawners.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            ShopItem item = spawners.get(i);
            List<String> lore = List.of(
                    CelestialShopPlugin.color("&8CELESTIAL • SMARTSPAWNER"),
                    "",
                    CelestialShopPlugin.color("&8| &fPrice: &a$ " + formatMoney(item.buyPrice())),
                    CelestialShopPlugin.color("&8| &fStock: &aUnlimited"),
                    "",
                    CelestialShopPlugin.color("&dLeft-click to buy this spawner.")
            );
            inv.setItem(i - start, makeSpawnerItem(item.entityType(), CelestialShopPlugin.color("&f&l" + item.displayName().toUpperCase(Locale.ROOT)), lore, 1));
        }

        ItemStack border = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 45; i < 54; i++) inv.setItem(i, border);

        inv.setItem(45, makeItem(Material.ARROW, CelestialShopPlugin.color("&eBack"), List.of(CelestialShopPlugin.color("&7Back to Marketplace"))));
        if (safePage > 0) {
            inv.setItem(48, makeItem(Material.ARROW, CelestialShopPlugin.color("&ePrevious Page"), List.of(CelestialShopPlugin.color("&7Page " + safePage + "/" + (maxPage + 1)))));
        }
        inv.setItem(49, makeItem(Material.BARRIER, CelestialShopPlugin.color("&cClose"), List.of()));
        if (safePage < maxPage) {
            inv.setItem(50, makeItem(Material.ARROW, CelestialShopPlugin.color("&eNext Page"), List.of(CelestialShopPlugin.color("&7Page " + (safePage + 2) + "/" + (maxPage + 1)))));
        }

        player.openInventory(inv);
    }

    private void openSpawnerConfirm(Player player, ShopItem item) {
        selectedItem.put(player.getUniqueId(), item);
        Inventory inv = Bukkit.createInventory(null, 45, SPAWNER_CONFIRM_TITLE);

        ItemStack pane = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 45; i++) inv.setItem(i, pane);

        inv.setItem(13, makeSpawnerItem(
                item.entityType(),
                CelestialShopPlugin.color("&f&l" + item.displayName().toUpperCase(Locale.ROOT)),
                List.of(
                        CelestialShopPlugin.color("&8| &fPrice: &a$ " + formatMoney(item.buyPrice())),
                        CelestialShopPlugin.color("&8| &fStock: &aUnlimited")
                ),
                1
        ));

        inv.setItem(22, makeItem(
                Material.LIME_DYE,
                CelestialShopPlugin.color("&a&lCONFIRM PURCHASE"),
                List.of(
                        CelestialShopPlugin.color("&7Total: &a$ " + formatMoney(item.buyPrice())),
                        "",
                        CelestialShopPlugin.color("&e→ Click to Buy")
                )
        ));

        inv.setItem(36, makeItem(Material.ARROW, CelestialShopPlugin.color("&eBack"), List.of()));
        inv.setItem(40, makeItem(Material.BARRIER, CelestialShopPlugin.color("&cClose"), List.of()));
        player.openInventory(inv);
    }

    public void openTrade(Player player, ShopItem item) {
        selectedItem.put(player.getUniqueId(), item);
        Inventory inv = Bukkit.createInventory(null, 45, CAT_PREFIX + item.displayName());

        ItemStack pane = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 45; i++) inv.setItem(i, pane);

        inv.setItem(4, makeItem(
                item.material(),
                CelestialShopPlugin.color("&f" + item.displayName()),
                List.of(
                        CelestialShopPlugin.color("&8CELESTIAL"),
                        "",
                        CelestialShopPlugin.color("&7Buy: &a$" + formatMoney(item.buyPrice())),
                        CelestialShopPlugin.color("&7Sell: " + (item.sellPrice() > 0 ? "&e$" + formatMoney(item.sellPrice()) : "&cNot Sellable"))
                )
        ));

        inv.setItem(19, dyeBuyBtn("BUY 1", 1, item.buyPrice()));
        inv.setItem(20, dyeBuyBtn("BUY 16", 16, item.buyPrice()));
        inv.setItem(21, dyeBuyBtn("BUY 64", 64, item.buyPrice()));
        inv.setItem(28, dyeBuyBtn("BUY 5 STACKS", 320, item.buyPrice()));

        int room = countFreeSlots(player) * item.material().getMaxStackSize();
        inv.setItem(29, makeItem(
                Material.LIME_DYE,
                CelestialShopPlugin.color("&a&lFILL INVENTORY"),
                List.of(
                        CelestialShopPlugin.color("&8CELESTIAL"),
                        "",
                        CelestialShopPlugin.color("&7| Buy as many as fit in your inventory."),
                        "",
                        CelestialShopPlugin.color("&8■ &fRoom For: &e" + room),
                        CelestialShopPlugin.color("&8■ &fYou'd Get: &e" + room),
                        CelestialShopPlugin.color("&8■ &fTotal: &a$ " + formatMoney(room * item.buyPrice())),
                        "",
                        CelestialShopPlugin.color("&e→ Click to Fill")
                )
        ));

        int held = countMaterial(player, item.material());
        if (item.sellPrice() > 0) {
            inv.setItem(23, dyeSellBtn("SELL 1", 1, item.sellPrice()));
            inv.setItem(24, dyeSellBtn("SELL 16", 16, item.sellPrice()));
            inv.setItem(25, dyeSellBtn("SELL 64", 64, item.sellPrice()));
            inv.setItem(32, makeItem(
                    Material.RED_DYE,
                    CelestialShopPlugin.color("&c&lSELL ALL"),
                    List.of(
                            CelestialShopPlugin.color("&8CELESTIAL"),
                            "",
                            CelestialShopPlugin.color("&7| Sell every one you're holding."),
                            "",
                            CelestialShopPlugin.color("&8■ &fYou Have: &e" + held),
                            CelestialShopPlugin.color("&8■ &fTotal: &a$ " + formatMoney(held * item.sellPrice())),
                            "",
                            CelestialShopPlugin.color("&e→ Click to Sell All")
                    )
            ));
        } else {
            inv.setItem(24, makeItem(
                    Material.RED_DYE,
                    CelestialShopPlugin.color("&c&lNOT SELLABLE"),
                    List.of(CelestialShopPlugin.color("&7This item cannot be sold."))
            ));
        }

        inv.setItem(40, makeItem(Material.ARROW, CelestialShopPlugin.color("&eBack"), List.of()));
        player.openInventory(inv);
    }

    private ItemStack dyeBuyBtn(String label, int qty, double unitPrice) {
        return makeItem(
                Material.LIME_DYE,
                CelestialShopPlugin.color("&a&l" + label),
                List.of(
                        CelestialShopPlugin.color("&8CELESTIAL"),
                        "",
                        CelestialShopPlugin.color("&8■ &fAmount: &e" + qty),
                        CelestialShopPlugin.color("&8■ &fTotal: &a$ " + formatMoney(unitPrice * qty)),
                        "",
                        CelestialShopPlugin.color("&e→ Click to Confirm")
                )
        );
    }

    private ItemStack dyeSellBtn(String label, int qty, double unitPrice) {
        return makeItem(
                Material.RED_DYE,
                CelestialShopPlugin.color("&c&l" + label),
                List.of(
                        CelestialShopPlugin.color("&8CELESTIAL"),
                        "",
                        CelestialShopPlugin.color("&8■ &fAmount: &e" + qty),
                        CelestialShopPlugin.color("&8■ &fTotal: &a$ " + formatMoney(unitPrice * qty)),
                        "",
                        CelestialShopPlugin.color("&e→ Click to Confirm")
                )
        );
    }

    private List<ShopItem> getSortedItems(Player player, Category cat) {
        List<ShopItem> list = new ArrayList<>(plugin.getCatalog().getItems(cat));
        int mode = sortMode.getOrDefault(player.getUniqueId(), 0);
        if (mode == 1) {
            list.sort(Comparator.comparing(ShopItem::displayName));
        } else if (mode == 2) {
            list.sort(Comparator.comparingDouble(ShopItem::buyPrice));
        }
        return list;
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
                case 4 -> Category.WHATS_NEW;
                case 10 -> Category.WOOD;
                case 11 -> Category.FARM_AND_FOOD;
                case 12 -> Category.MOB_DROPS;
                case 13 -> Category.DECORATION;
                case 14 -> Category.BUILDING_BLOCKS;
                case 15 -> Category.ORES;
                case 16 -> Category.MISCELLANEOUS;
                case 22 -> Category.SPAWNERS;
                default -> null;
            };
            if (cat != null) {
                ShopCatalog.playPageTurn(player);
                openCategory(player, cat, 0);
            } else if (slot == 31) {
                ShopCatalog.playPageTurn(player);
                player.closeInventory();
            }
            return;
        }

        if (title.equals(SPAWNER_CONFIRM_TITLE)) {
            e.setCancelled(true);
            ShopItem item = selectedItem.get(player.getUniqueId());
            if (item == null) return;
            int slot = e.getRawSlot();
            if (slot == 36) {
                ShopCatalog.playPageTurn(player);
                openSpawners(player, openPage.getOrDefault(player.getUniqueId(), 0));
            } else if (slot == 40) {
                ShopCatalog.playPageTurn(player);
                player.closeInventory();
            } else if (slot == 22) {
                if (!plugin.getEconomy().has(player, item.buyPrice())) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cNot enough balance! Need &e$" + formatMoney(item.buyPrice())));
                    return;
                }
                plugin.getEconomy().withdrawPlayer(player, item.buyPrice());
                giveSpawner(player, item);
                ShopCatalog.playOpenTung(player);
                player.sendMessage(CelestialShopPlugin.color("&aPurchased &f" + item.displayName() + " &afor &e$" + formatMoney(item.buyPrice())));
                openSpawners(player, openPage.getOrDefault(player.getUniqueId(), 0));
            }
            return;
        }

        if (title.equals(CAT_PREFIX + "Spawners")) {
            e.setCancelled(true);
            int slot = e.getRawSlot();
            int page = openPage.getOrDefault(player.getUniqueId(), 0);
            if (slot == 45) {
                ShopCatalog.playPageTurn(player);
                open(player);
            } else if (slot == 48 && clicked.getType() == Material.ARROW && page > 0) {
                ShopCatalog.playPageTurn(player);
                openSpawners(player, page - 1);
            } else if (slot == 49) {
                ShopCatalog.playPageTurn(player);
                player.closeInventory();
            } else if (slot == 50 && clicked.getType() == Material.ARROW) {
                ShopCatalog.playPageTurn(player);
                openSpawners(player, page + 1);
            } else if (slot < 45 && clicked.getType() == Material.SPAWNER) {
                List<ShopItem> spawners = plugin.getCatalog().getItems(Category.SPAWNERS);
                int idx = page * PAGE_SIZE + slot;
                if (idx < spawners.size()) {
                    ShopCatalog.playPageTurn(player);
                    openSpawnerConfirm(player, spawners.get(idx));
                }
            }
            return;
        }

        Category cat = openCategory.get(player.getUniqueId());
        if (cat != null && title.equals(CAT_PREFIX + cat.title)) {
            e.setCancelled(true);
            int slot = e.getRawSlot();
            int page = openPage.getOrDefault(player.getUniqueId(), 0);
            if (slot == 45) {
                ShopCatalog.playPageTurn(player);
                open(player);
            } else if (slot == 48 && clicked.getType() == Material.ARROW && page > 0) {
                ShopCatalog.playPageTurn(player);
                openCategory(player, cat, page - 1);
            } else if (slot == 49) {
                ShopCatalog.playPageTurn(player);
                player.closeInventory();
            } else if (slot == 50 && clicked.getType() == Material.ARROW) {
                ShopCatalog.playPageTurn(player);
                openCategory(player, cat, page + 1);
            } else if (slot == 53) {
                int next = (sortMode.getOrDefault(player.getUniqueId(), 0) + 1) % 3;
                sortMode.put(player.getUniqueId(), next);
                ShopCatalog.playPageTurn(player);
                openCategory(player, cat, 0);
            } else if (slot < 45) {
                List<ShopItem> list = getSortedItems(player, cat);
                int idx = page * PAGE_SIZE + slot;
                if (idx < list.size()) {
                    ShopCatalog.playPageTurn(player);
                    openTrade(player, list.get(idx));
                }
            }
            return;
        }

        ShopItem sel = selectedItem.get(player.getUniqueId());
        if (sel != null && title.equals(CAT_PREFIX + sel.displayName())) {
            e.setCancelled(true);
            int slot = e.getRawSlot();
            if (slot == 40) {
                ShopCatalog.playPageTurn(player);
                openCategory(player, openCategory.getOrDefault(player.getUniqueId(), Category.WOOD), openPage.getOrDefault(player.getUniqueId(), 0));
                return;
            }

            if (slot == 19 || slot == 20 || slot == 21 || slot == 28 || slot == 29) {
                int qty = switch (slot) {
                    case 19 -> 1;
                    case 20 -> 16;
                    case 21 -> 64;
                    case 28 -> 320;
                    case 29 -> countFreeSlots(player) * sel.material().getMaxStackSize();
                    default -> 0;
                };
                if (qty <= 0) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cNo free inventory space!"));
                    return;
                }
                double total = sel.buyPrice() * qty;
                if (!plugin.getEconomy().has(player, total)) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cNot enough balance! Need &e$" + formatMoney(total)));
                    return;
                }
                plugin.getEconomy().withdrawPlayer(player, total);
                giveItems(player, sel.material(), qty);
                ShopCatalog.playOpenTung(player);
                player.sendMessage(CelestialShopPlugin.color("&aBought &f" + qty + "x " + sel.displayName() + " &afor &e$" + formatMoney(total)));
                openTrade(player, sel);
                return;
            }

            if (slot == 23 || slot == 24 || slot == 25 || slot == 32) {
                if (sel.sellPrice() <= 0) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cThis item cannot be sold!"));
                    return;
                }
                int held = countMaterial(player, sel.material());
                int want = switch (slot) {
                    case 23 -> 1;
                    case 24 -> 16;
                    case 25 -> 64;
                    case 32 -> held;
                    default -> 0;
                };
                if (held <= 0 || held < want) {
                    ShopCatalog.playNotSellableUmm(player);
                    player.sendMessage(CelestialShopPlugin.color("&cYou don't have enough &f" + sel.displayName() + " &cto sell!"));
                    return;
                }
                removeMaterial(player, sel.material(), want);
                double earned = want * sel.sellPrice();
                plugin.getEconomy().depositPlayer(player, earned);
                ShopCatalog.playOpenTung(player);
                player.sendMessage(CelestialShopPlugin.color("&aSold &f" + want + "x " + sel.displayName() + " &afor &e$" + formatMoney(earned)));
                openTrade(player, sel);
            }
        }
    }

    private ItemStack makeSpawnerItem(EntityType type, String name, List<String> lore, int amount) {
        ItemStack stack = new ItemStack(Material.SPAWNER, amount);
        ItemMeta meta = stack.getItemMeta();
        if (meta instanceof BlockStateMeta bsm && type != null) {
            if (bsm.getBlockState() instanceof CreatureSpawner cs) {
                cs.setSpawnedType(type);
                bsm.setBlockState(cs);
            }
            bsm.setDisplayName(name);
            if (!lore.isEmpty()) bsm.setLore(lore);
            stack.setItemMeta(bsm);
        } else if (meta != null) {
            meta.setDisplayName(name);
            if (!lore.isEmpty()) meta.setLore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private void giveSpawner(Player player, ShopItem item) {
        ItemStack spawner = makeSpawnerItem(
                item.entityType(),
                CelestialShopPlugin.color("&f&l" + item.displayName()),
                List.of(CelestialShopPlugin.color("&7Type: &e" + item.entityType().name())),
                1
        );
        Map<Integer, ItemStack> left = player.getInventory().addItem(spawner);
        for (ItemStack drop : left.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
    }

    private int countFreeSlots(Player player) {
        int free = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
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
        return String.format(Locale.US, "%,.2f", amount);
    }
}
