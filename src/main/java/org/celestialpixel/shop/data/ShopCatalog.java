package org.celestialpixel.shop.data;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;

public class ShopCatalog {

    public enum Category {
        WHATS_NEW("What's New", Material.NETHER_STAR, 331, 0, 0),
        WOOD("Wood", Material.OAK_LOG, 186, 8, 1),
        FARM_AND_FOOD("Farm & Food", Material.WHEAT, 142, 6, 9),
        MOB_DROPS("Mob Drops", Material.ROTTEN_FLESH, 31, 8, 4),
        DECORATION("Decoration", Material.FLOWER_POT, 248, 1, 0),
        BUILDING_BLOCKS("Building Blocks", Material.BRICKS, 352, 13, 5),
        ORES("Ores", Material.DIAMOND, 30, 1, 5),
        MISCELLANEOUS("Miscellaneous", Material.CHEST, 72, 6, 0),
        SPAWNERS("Spawners", Material.SPAWNER, 28, 0, 0);

        public final String title;
        public final Material icon;
        public final int targetCount;
        public final int inDemand;
        public final int onSale;

        Category(String title, Material icon, int targetCount, int inDemand, int onSale) {
            this.title = title;
            this.icon = icon;
            this.targetCount = targetCount;
            this.inDemand = inDemand;
            this.onSale = onSale;
        }
    }

    public record ShopItem(Material material, String displayName, double buyPrice, double sellPrice, boolean spawner, int maxStock) {}

    private final Map<Category, List<ShopItem>> items = new EnumMap<>(Category.class);
    private final Map<Material, ShopItem> lookup = new EnumMap<>(Material.class);
    private final Map<Material, Integer> spawnerStock = new EnumMap<>(Material.class);

    public ShopCatalog() {
        for (Category c : Category.values()) {
            items.put(c, new ArrayList<>());
        }
        loadSpawners();
        loadCuratedOverrides();
        autoPopulateAllMaterials();
        trimAndBalanceCategories();
        populateWhatsNew();
    }

    private void add(Category c, Material mat, double buy, double sell, boolean spawner, int stock) {
        if (mat == null || !mat.isItem() || mat == Material.AIR) return;
        ShopItem item = new ShopItem(mat, prettyName(mat), buy, sell, spawner, stock);
        items.get(c).add(item);
        if (spawner) {
            spawnerStock.put(mat, stock);
        } else {
            lookup.putIfAbsent(mat, item);
        }
    }

    private String prettyName(Material mat) {
        String[] parts = mat.name().toLowerCase(Locale.ROOT).split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
    }

    private void loadSpawners() {
        // Exact Global Stock 6/6 style from screenshots
        add(Category.SPAWNERS, Material.SKELETON_SPAWN_EGG, 2750000, 0, true, 6);
        add(Category.SPAWNERS, Material.ZOMBIE_SPAWN_EGG, 1500000, 0, true, 6);
        add(Category.SPAWNERS, Material.CREEPER_SPAWN_EGG, 3200000, 0, true, 6);
        add(Category.SPAWNERS, Material.SPIDER_SPAWN_EGG, 1250000, 0, true, 6);
        add(Category.SPAWNERS, Material.CAVE_SPIDER_SPAWN_EGG, 1400000, 0, true, 6);
        add(Category.SPAWNERS, Material.ENDERMAN_SPAWN_EGG, 4000000, 0, true, 6);
        add(Category.SPAWNERS, Material.BLAZE_SPAWN_EGG, 5500000, 0, true, 6);
        add(Category.SPAWNERS, Material.MAGMA_CUBE_SPAWN_EGG, 3000000, 0, true, 6);
        add(Category.SPAWNERS, Material.SLIME_SPAWN_EGG, 2500000, 0, true, 6);
        add(Category.SPAWNERS, Material.WITCH_SPAWN_EGG, 4200000, 0, true, 6);
        add(Category.SPAWNERS, Material.GUARDIAN_SPAWN_EGG, 4800000, 0, true, 6);
        add(Category.SPAWNERS, Material.DROWNED_SPAWN_EGG, 1900000, 0, true, 6);
        add(Category.SPAWNERS, Material.HUSK_SPAWN_EGG, 1600000, 0, true, 6);
        add(Category.SPAWNERS, Material.STRAY_SPAWN_EGG, 2800000, 0, true, 6);
        add(Category.SPAWNERS, Material.PIG_SPAWN_EGG, 850000, 0, true, 6);
        add(Category.SPAWNERS, Material.COW_SPAWN_EGG, 950000, 0, true, 6);
        add(Category.SPAWNERS, Material.SHEEP_SPAWN_EGG, 900000, 0, true, 6);
        add(Category.SPAWNERS, Material.CHICKEN_SPAWN_EGG, 750000, 0, true, 6);
        add(Category.SPAWNERS, Material.VILLAGER_SPAWN_EGG, 6000000, 0, true, 6);
        add(Category.SPAWNERS, Material.IRON_GOLEM_SPAWN_EGG, 8500000, 0, true, 6);
        add(Category.SPAWNERS, Material.PIGLIN_SPAWN_EGG, 2600000, 0, true, 6);
        add(Category.SPAWNERS, Material.HOGLIN_SPAWN_EGG, 2900000, 0, true, 6);
        add(Category.SPAWNERS, Material.GHAST_SPAWN_EGG, 7000000, 0, true, 6);
        add(Category.SPAWNERS, Material.SHULKER_SPAWN_EGG, 9000000, 0, true, 6);
        add(Category.SPAWNERS, Material.WOLF_SPAWN_EGG, 1100000, 0, true, 6);
        add(Category.SPAWNERS, Material.FOX_SPAWN_EGG, 1200000, 0, true, 6);
        add(Category.SPAWNERS, Material.AXOLOTL_SPAWN_EGG, 1800000, 0, true, 6);
        add(Category.SPAWNERS, Material.BEE_SPAWN_EGG, 1300000, 0, true, 6);
    }

    private void loadCuratedOverrides() {
        // Exact Birch Log price seen in screenshots: $8.63
        add(Category.WOOD, Material.BIRCH_LOG, 8.63, 2.15, false, 0);

        // Ores exact core set (30 items)
        add(Category.ORES, Material.COAL, 10, 2.5, false, 0);
        add(Category.ORES, Material.COAL_BLOCK, 90, 22.5, false, 0);
        add(Category.ORES, Material.CHARCOAL, 8, 2, false, 0);
        add(Category.ORES, Material.COPPER_INGOT, 15, 3.75, false, 0);
        add(Category.ORES, Material.RAW_COPPER, 12, 3, false, 0);
        add(Category.ORES, Material.IRON_INGOT, 25, 6.25, false, 0);
        add(Category.ORES, Material.IRON_BLOCK, 225, 56.25, false, 0);
        add(Category.ORES, Material.RAW_IRON, 20, 5, false, 0);
        add(Category.ORES, Material.GOLD_INGOT, 35, 8.75, false, 0);
        add(Category.ORES, Material.GOLD_BLOCK, 315, 78.75, false, 0);
        add(Category.ORES, Material.RAW_GOLD, 28, 7, false, 0);
        add(Category.ORES, Material.RAW_GOLD_BLOCK, 252, 63, false, 0);
        add(Category.ORES, Material.REDSTONE, 12, 3, false, 0);
        add(Category.ORES, Material.REDSTONE_BLOCK, 108, 27, false, 0);
        add(Category.ORES, Material.LAPIS_LAZULI, 14, 3.5, false, 0);
        add(Category.ORES, Material.LAPIS_BLOCK, 126, 31.5, false, 0);
        add(Category.ORES, Material.DIAMOND, 120, 30, false, 0);
        add(Category.ORES, Material.DIAMOND_BLOCK, 1080, 270, false, 0);
        add(Category.ORES, Material.EMERALD, 100, 25, false, 0);
        add(Category.ORES, Material.EMERALD_BLOCK, 900, 225, false, 0);
        add(Category.ORES, Material.NETHERITE_SCRAP, 550, 137.5, false, 0);
        add(Category.ORES, Material.NETHERITE_INGOT, 2200, 550, false, 0);
        add(Category.ORES, Material.NETHERITE_BLOCK, 19800, 4950, false, 0);
        add(Category.ORES, Material.AMETHYST_SHARD, 18, 4.5, false, 0);
        add(Category.ORES, Material.AMETHYST_BLOCK, 72, 18, false, 0);
        add(Category.ORES, Material.QUARTZ, 16, 4, false, 0);
        add(Category.ORES, Material.ANCIENT_DEBRIS, 500, 125, false, 0);
        add(Category.ORES, Material.FLINT, 8, 2, false, 0);
        add(Category.ORES, Material.GLOWSTONE_DUST, 14, 3.5, false, 0);
        add(Category.ORES, Material.IRON_NUGGET, 3, 0.75, false, 0);

        // Unsellable showcase items (triggers ENTITY_VILLAGER_NO "Umm" sound)
        add(Category.DECORATION, Material.BEACON, 5000, 0, false, 0);
        add(Category.MISCELLANEOUS, Material.ELYTRA, 15000, 0, false, 0);
    }

    private void autoPopulateAllMaterials() {
        for (Material mat : Material.values()) {
            if (!mat.isItem() || mat == Material.AIR) continue;
            if (lookup.containsKey(mat)) continue;

            String n = mat.name();
            if (n.contains("COMMAND_BLOCK") || n.contains("STRUCTURE_") || n.equals("JIGSAW")
                    || n.equals("LIGHT") || n.equals("DEBUG_STICK") || n.equals("KNOWLEDGE_BOOK")
                    || n.equals("BARRIER") || n.equals("BEDROCK") || n.equals("SPAWNER")
                    || n.equals("TRIAL_SPAWNER") || n.equals("VAULT") || n.endsWith("_SPAWN_EGG")
                    || n.contains("PLAYER_HEAD") || n.contains("FROGSPAWN") || n.contains("PETRIFIED_")
                    || n.startsWith("INFESTED_") || n.equals("BUDDING_AMETHYST")
                    || n.equals("REINFORCED_DEEPSLATE") || n.equals("END_PORTAL_FRAME")) {
                continue;
            }

            if (isWood(n)) {
                double p = priceForWood(n);
                add(Category.WOOD, mat, p, sellFor(p), false, 0);
            } else if (isFarmOrFood(mat, n)) {
                double p = mat.isEdible() ? 12 : 8;
                add(Category.FARM_AND_FOOD, mat, p, sellFor(p), false, 0);
            } else if (isMobDrop(n)) {
                double p = priceForMobDrop(n);
                add(Category.MOB_DROPS, mat, p, sellFor(p), false, 0);
            } else if (isDecoration(n)) {
                double p = priceForDecoration(n);
                add(Category.DECORATION, mat, p, sellFor(p), false, 0);
            } else if (mat.isBlock() && isBuildingBlock(n)) {
                double p = priceForBuilding(n);
                add(Category.BUILDING_BLOCKS, mat, p, sellFor(p), false, 0);
            } else {
                add(Category.MISCELLANEOUS, mat, 20, 5, false, 0);
            }
        }
    }

    private void trimAndBalanceCategories() {
        for (Category c : new Category[]{Category.WOOD, Category.FARM_AND_FOOD, Category.MOB_DROPS,
                Category.DECORATION, Category.BUILDING_BLOCKS, Category.ORES, Category.MISCELLANEOUS}) {
            List<ShopItem> list = items.get(c);
            if (list.size() > c.targetCount) {
                list.subList(c.targetCount, list.size()).clear();
            }
        }
    }

    private void populateWhatsNew() {
        List<ShopItem> wn = items.get(Category.WHATS_NEW);
        addSubset(wn, Category.WOOD, 48);
        addSubset(wn, Category.FARM_AND_FOOD, 12);
        addSubset(wn, Category.DECORATION, 44);
        addSubset(wn, Category.BUILDING_BLOCKS, 196);
        addSubset(wn, Category.ORES, 3);
        addSubset(wn, Category.MISCELLANEOUS, 28);
    }

    private void addSubset(List<ShopItem> target, Category source, int limit) {
        List<ShopItem> src = items.get(source);
        int count = Math.min(limit, src.size());
        for (int i = 0; i < count; i++) {
            target.add(src.get(i));
        }
    }

    public int getStock(Material mat) {
        return spawnerStock.getOrDefault(mat, 0);
    }

    public boolean consumeStock(Material mat) {
        int current = spawnerStock.getOrDefault(mat, 0);
        if (current <= 0) return false;
        spawnerStock.put(mat, current - 1);
        return true;
    }

    public void refreshSpawnerStock() {
        for (ShopItem item : items.get(Category.SPAWNERS)) {
            spawnerStock.put(item.material(), item.maxStock());
        }
    }

    private boolean isWood(String n) {
        return n.contains("OAK_") || n.contains("SPRUCE_") || n.contains("BIRCH_")
                || n.contains("JUNGLE_") || n.contains("ACACIA_") || n.contains("MANGROVE_")
                || n.contains("CHERRY_") || n.contains("BAMBOO") || n.contains("CRIMSON_")
                || n.contains("WARPED_") || n.contains("PALE_OAK") || n.endsWith("_LOG")
                || n.endsWith("_WOOD") || n.endsWith("_STEM") || n.endsWith("_HYPHAE")
                || n.endsWith("_PLANKS") || n.endsWith("_SAPLING") || n.endsWith("_SHELF");
    }

    private boolean isFarmOrFood(Material mat, String n) {
        return mat.isEdible() || n.endsWith("_SEEDS") || n.equals("WHEAT") || n.equals("SUGAR_CANE")
                || n.equals("CACTUS") || n.equals("PUMPKIN") || n.equals("MELON") || n.equals("HAY_BLOCK")
                || n.equals("HONEYCOMB") || n.equals("EGG") || n.equals("COCOA_BEANS")
                || n.equals("NETHER_WART") || n.equals("KELP") || n.equals("BONE_MEAL")
                || n.contains("MOSS") || n.contains("LEAF_LITTER") || n.contains("DRY_GRASS");
    }

    private boolean isMobDrop(String n) {
        return n.equals("ROTTEN_FLESH") || n.equals("BONE") || n.equals("STRING") || n.equals("SPIDER_EYE")
                || n.equals("FERMENTED_SPIDER_EYE") || n.equals("GUNPOWDER") || n.equals("BLAZE_ROD")
                || n.equals("BLAZE_POWDER") || n.equals("ENDER_PEARL") || n.equals("ENDER_EYE")
                || n.equals("GHAST_TEAR") || n.equals("SLIME_BALL") || n.equals("MAGMA_CREAM")
                || n.equals("LEATHER") || n.equals("FEATHER") || n.equals("RABBIT_HIDE")
                || n.equals("RABBIT_FOOT") || n.equals("PRISMARINE_SHARD") || n.equals("PRISMARINE_CRYSTALS")
                || n.equals("PHANTOM_MEMBRANE") || n.equals("SHULKER_SHELL") || n.equals("INK_SAC")
                || n.equals("GLOW_INK_SAC") || n.equals("BREEZE_ROD") || n.equals("NETHER_STAR")
                || n.equals("TOTEM_OF_UNDYING") || n.equals("ARROW") || n.equals("NAUTILUS_SHELL")
                || n.equals("ARMADILLO_SCUTE") || n.equals("TURTLE_SCUTE") || n.equals("WIND_CHARGE");
    }

    private boolean isDecoration(String n) {
        return n.contains("LANTERN") || n.contains("CANDLE") || n.contains("FLOWER") || n.contains("POT")
                || n.contains("CARPET") || n.contains("BANNER") || n.contains("PAINTING")
                || n.contains("ITEM_FRAME") || n.contains("ARMOR_STAND") || n.contains("BOOKSHELF")
                || n.contains("LEAVES") || n.contains("TULIP") || n.contains("ORCHID")
                || n.contains("DAISY") || n.contains("FERN") || n.contains("CORAL")
                || n.contains("GLOWSTONE") || n.contains("TORCH") || n.contains("BELL")
                || n.contains("VINE") || n.contains("BED") || n.contains("HEAD") || n.contains("SKULL")
                || n.contains("CAMPFIRE");
    }

    private boolean isBuildingBlock(String n) {
        return n.contains("STONE") || n.contains("BRICK") || n.contains("CONCRETE") || n.contains("TERRACOTTA")
                || n.contains("GLASS") || n.contains("WOOL") || n.contains("SAND") || n.contains("DIRT")
                || n.contains("GRASS") || n.contains("DEEPSLATE") || n.contains("TUFF") || n.contains("BASALT")
                || n.contains("BLACKSTONE") || n.contains("OBSIDIAN") || n.contains("ICE") || n.contains("SNOW")
                || n.contains("PRISMARINE") || n.contains("QUARTZ") || n.contains("PURPUR")
                || n.contains("NETHERRACK") || n.contains("GRAVEL") || n.contains("CLAY")
                || n.contains("MUD") || n.contains("COPPER") || n.contains("ANDESITE")
                || n.contains("DIORITE") || n.contains("GRANITE") || n.contains("CALCITE")
                || n.contains("DRIPSTONE") || n.contains("AMETHYST") || n.contains("SLAB")
                || n.contains("STAIRS") || n.contains("WALL") || n.contains("RESIN");
    }

    private double priceForWood(String n) {
        if (n.endsWith("_LOG") || n.endsWith("_STEM")) return 8.0;
        if (n.endsWith("_PLANKS")) return 3.0;
        if (n.endsWith("_DOOR") || n.endsWith("_TRAPDOOR") || n.endsWith("_BOAT")) return 10.0;
        if (n.endsWith("_SLAB")) return 2.0;
        return 6.0;
    }

    private double priceForMobDrop(String n) {
        if (n.equals("NETHER_STAR")) return 4000;
        if (n.equals("TOTEM_OF_UNDYING")) return 1500;
        if (n.equals("SHULKER_SHELL")) return 250;
        if (n.equals("GHAST_TEAR")) return 80;
        if (n.equals("BLAZE_ROD") || n.equals("BREEZE_ROD")) return 40;
        if (n.equals("ENDER_PEARL")) return 35;
        return 12;
    }

    private double priceForDecoration(String n) {
        if (n.contains("SKULL") || n.contains("HEAD")) return 250;
        if (n.contains("LANTERN") || n.contains("CAMPFIRE")) return 18;
        if (n.contains("BOOKSHELF")) return 35;
        return 10;
    }

    private double priceForBuilding(String n) {
        if (n.contains("OBSIDIAN") || n.contains("BLUE_ICE")) return 60;
        if (n.contains("CONCRETE") || n.contains("TERRACOTTA")) return 12;
        if (n.contains("BRICK") || n.contains("BULB")) return 14;
        return 6;
    }

    private double sellFor(double buy) {
        return Math.max(0.5, Math.round((buy * 0.25) * 100.0) / 100.0);
    }

    public List<ShopItem> getItems(Category category) {
        return items.getOrDefault(category, List.of());
    }

    public Optional<ShopItem> findByMaterial(Material mat) {
        return Optional.ofNullable(lookup.get(mat));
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
