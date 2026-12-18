package org.celestialpixel.shop.data;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;

public class ShopCatalog {

    public enum Category {
        WHATS_NEW("What's New", Material.NETHER_STAR),
        WOOD("Wood", Material.OAK_LOG),
        FARM_AND_FOOD("Farm & Food", Material.WHEAT),
        MOB_DROPS("Mob Drops", Material.ROTTEN_FLESH),
        DECORATION("Decoration", Material.FLOWER_POT),
        BUILDING_BLOCKS("Building Blocks", Material.BRICKS),
        ORES("Ores", Material.DIAMOND),
        MISCELLANEOUS("Miscellaneous", Material.CHEST),
        SPAWNERS("Spawners", Material.SPAWNER);

        public final String title;
        public final Material icon;

        Category(String title, Material icon) {
            this.title = title;
            this.icon = icon;
        }
    }

    public record ShopItem(Material material, String displayName, double buyPrice, double sellPrice, boolean spawner) {}

    private final Map<Category, List<ShopItem>> items = new EnumMap<>(Category.class);

    public ShopCatalog() {
        for (Category c : Category.values()) {
            items.put(c, new ArrayList<>());
        }
        loadDefaults();
    }

    private void add(Category c, Material mat, double buy, double sell, boolean spawner) {
        String pretty = mat.name().replace('_', ' ').toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder();
        for (String part : pretty.split(" ")) {
            if (!part.isEmpty()) {
                sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)).append(" ");
            }
        }
        items.get(c).add(new ShopItem(mat, sb.toString().trim(), buy, sell, spawner));
    }

    private void loadDefaults() {
        // Wood
        add(Category.WOOD, Material.OAK_LOG, 8, 2, false);
        add(Category.WOOD, Material.SPRUCE_LOG, 8, 2, false);
        add(Category.WOOD, Material.BIRCH_LOG, 8.63, 2, false);
        add(Category.WOOD, Material.JUNGLE_LOG, 9, 2, false);
        add(Category.WOOD, Material.ACACIA_LOG, 9, 2, false);
        add(Category.WOOD, Material.DARK_OAK_LOG, 10, 2.5, false);
        add(Category.WOOD, Material.MANGROVE_LOG, 12, 3, false);
        add(Category.WOOD, Material.CHERRY_LOG, 12, 3, false);
        add(Category.WOOD, Material.BAMBOO_MOSAIC, 8, 2, false);
        add(Category.WOOD, Material.CRIMSON_STEM, 14, 3, false);
        add(Category.WOOD, Material.WARPED_STEM, 14, 3, false);

        // Farm & Food
        add(Category.FARM_AND_FOOD, Material.WHEAT, 8, 2, false);
        add(Category.FARM_AND_FOOD, Material.CARROT, 8, 2, false);
        add(Category.FARM_AND_FOOD, Material.POTATO, 8, 2, false);
        add(Category.FARM_AND_FOOD, Material.BEETROOT, 8, 2, false);
        add(Category.FARM_AND_FOOD, Material.SUGAR_CANE, 10, 2.5, false);
        add(Category.FARM_AND_FOOD, Material.MELON_SLICE, 6, 1, false);
        add(Category.FARM_AND_FOOD, Material.PUMPKIN, 12, 3, false);
        add(Category.FARM_AND_FOOD, Material.COOKED_BEEF, 16, 4, false);
        add(Category.FARM_AND_FOOD, Material.GOLDEN_CARROT, 45, 10, false);

        // Mob Drops
        add(Category.MOB_DROPS, Material.ROTTEN_FLESH, 6, 1, false);
        add(Category.MOB_DROPS, Material.BONE, 10, 2, false);
        add(Category.MOB_DROPS, Material.STRING, 10, 2, false);
        add(Category.MOB_DROPS, Material.SPIDER_EYE, 12, 2.5, false);
        add(Category.MOB_DROPS, Material.GUNPOWDER, 18, 4, false);
        add(Category.MOB_DROPS, Material.BLAZE_ROD, 40, 8, false);
        add(Category.MOB_DROPS, Material.ENDER_PEARL, 35, 7, false);
        add(Category.MOB_DROPS, Material.GHAST_TEAR, 80, 16, false);
        add(Category.MOB_DROPS, Material.TOTEM_OF_UNDYING, 1500, 300, false);

        // Decoration
        add(Category.DECORATION, Material.LANTERN, 18, 4, false);
        add(Category.DECORATION, Material.SOUL_LANTERN, 22, 5, false);
        add(Category.DECORATION, Material.FLOWER_POT, 14, 3, false);
        add(Category.DECORATION, Material.ITEM_FRAME, 16, 3, false);
        add(Category.DECORATION, Material.CHISELED_BOOKSHELF, 45, 9, false);
        add(Category.DECORATION, Material.BEACON, 5000, 0, false); // Not sellable (triggers error sound)

        // Building Blocks
        add(Category.BUILDING_BLOCKS, Material.STONE, 6, 1, false);
        add(Category.BUILDING_BLOCKS, Material.COBBLESTONE, 4, 0.5, false);
        add(Category.BUILDING_BLOCKS, Material.DEEPSLATE, 8, 2, false);
        add(Category.BUILDING_BLOCKS, Material.TUFF_BRICKS, 10, 2, false);
        add(Category.BUILDING_BLOCKS, Material.BRICKS, 14, 3, false);
        add(Category.BUILDING_BLOCKS, Material.OBSIDIAN, 60, 12, false);
        add(Category.BUILDING_BLOCKS, Material.WHITE_CONCRETE, 12, 2, false);
        add(Category.BUILDING_BLOCKS, Material.GLASS, 8, 1.5, false);
        add(Category.BUILDING_BLOCKS, Material.BLUE_ICE, 60, 12, false);

        // Ores
        add(Category.ORES, Material.COAL, 10, 2, false);
        add(Category.ORES, Material.COPPER_INGOT, 15, 3, false);
        add(Category.ORES, Material.IRON_INGOT, 25, 5, false);
        add(Category.ORES, Material.GOLD_INGOT, 35, 7, false);
        add(Category.ORES, Material.REDSTONE, 12, 2.5, false);
        add(Category.ORES, Material.LAPIS_LAZULI, 14, 3, false);
        add(Category.ORES, Material.DIAMOND, 120, 25, false);
        add(Category.ORES, Material.EMERALD, 100, 20, false);
        add(Category.ORES, Material.NETHERITE_INGOT, 2200, 450, false);

        // Miscellaneous
        add(Category.MISCELLANEOUS, Material.CRAFTING_TABLE, 12, 2, false);
        add(Category.MISCELLANEOUS, Material.CHEST, 16, 3, false);
        add(Category.MISCELLANEOUS, Material.ENDER_CHEST, 250, 50, false);
        add(Category.MISCELLANEOUS, Material.HOPPER, 45, 9, false);
        add(Category.MISCELLANEOUS, Material.SHULKER_BOX, 400, 80, false);
        add(Category.MISCELLANEOUS, Material.EXPERIENCE_BOTTLE, 40, 8, false);

        // Spawners
        add(Category.SPAWNERS, Material.PIG_SPAWN_EGG, 15000, 0, true);
        add(Category.SPAWNERS, Material.COW_SPAWN_EGG, 20000, 0, true);
        add(Category.SPAWNERS, Material.ZOMBIE_SPAWN_EGG, 35000, 0, true);
        add(Category.SPAWNERS, Material.SKELETON_SPAWN_EGG, 45000, 0, true);
        add(Category.SPAWNERS, Material.CREEPER_SPAWN_EGG, 65000, 0, true);
        add(Category.SPAWNERS, Material.BLAZE_SPAWN_EGG, 120000, 0, true);
        add(Category.SPAWNERS, Material.IRON_GOLEM_SPAWN_EGG, 250000, 0, true);

        // What's New
        items.get(Category.WHATS_NEW).addAll(items.get(Category.BUILDING_BLOCKS));
        items.get(Category.WHATS_NEW).addAll(items.get(Category.WOOD));
    }

    public List<ShopItem> getItems(Category category) {
        return items.getOrDefault(category, List.of());
    }

    public Optional<ShopItem> findByMaterial(Material mat) {
        for (List<ShopItem> list : items.values()) {
            for (ShopItem item : list) {
                if (item.material() == mat && !item.spawner()) {
                    return Optional.of(item);
                }
            }
        }
        return Optional.empty();
    }

    public static void playOpenTung(Player player) {
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.4f);
    }

    public static void playPageTurn(Player player) {
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.0f);
    }

    public static void playNotSellableUmm(Player player) {
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 0.9f);
    }
}
