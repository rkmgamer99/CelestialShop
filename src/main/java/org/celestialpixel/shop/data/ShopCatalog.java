package org.celestialpixel.shop.data;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.*;

public class ShopCatalog {

    public enum Category {
        WHATS_NEW("What's New", Material.NETHER_STAR, 400, 0, 0),
        WOOD("Wood", Material.OAK_LOG, 350, 8, 1),
        FARM_AND_FOOD("Farm & Food", Material.WHEAT, 200, 6, 9),
        MOB_DROPS("Mob Drops", Material.ROTTEN_FLESH, 45, 8, 4),
        DECORATION("Decoration", Material.FLOWER_POT, 300, 1, 0),
        BUILDING_BLOCKS("Building Blocks", Material.BRICKS, 450, 13, 5),
        ORES("Ores", Material.DIAMOND, 45, 1, 5),
        MISCELLANEOUS("Miscellaneous", Material.CHEST, 120, 6, 0),
        SPAWNERS("Spawners", Material.SPAWNER, 50, 0, 0);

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

    public record ShopItem(Material material, String displayName, double buyPrice, double sellPrice, boolean spawner, EntityType entityType) {}

    private final Map<Category, List<ShopItem>> items = new EnumMap<>(Category.class);
    private final Map<Material, ShopItem> lookup = new EnumMap<>(Material.class);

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

    private void add(Category c, Material mat, double buy, double sell, boolean spawner, EntityType entityType) {
        if (mat == null || !mat.isItem() || mat == Material.AIR) return;
        if (!spawner && lookup.containsKey(mat)) return;
        String name = spawner && entityType != null
                ? prettyEntityName(entityType) + " Spawner"
                : prettyName(mat);
        ShopItem item = new ShopItem(mat, name, buy, sell, spawner, entityType);
        items.get(c).add(item);
        if (!spawner) {
            lookup.put(mat, item);
        }
    }

    private void addSpawner(EntityType type, double price) {
        if (type == null) return;
        add(Category.SPAWNERS, Material.SPAWNER, price, 0, true, type);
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

    private String prettyEntityName(EntityType type) {
        String[] parts = type.name().toLowerCase(Locale.ROOT).split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
    }

    private void loadSpawners() {
        // Common / Passive
        addSpawner(EntityType.CHICKEN, 750000);
        addSpawner(EntityType.PIG, 850000);
        addSpawner(EntityType.SHEEP, 900000);
        addSpawner(EntityType.COW, 950000);
        addSpawner(EntityType.RABBIT, 900000);
        addSpawner(EntityType.SQUID, 1000000);
        addSpawner(EntityType.GLOW_SQUID, 1300000);
        addSpawner(EntityType.WOLF, 1100000);
        addSpawner(EntityType.FOX, 1200000);
        addSpawner(EntityType.BEE, 1350000);
        addSpawner(EntityType.MOOSHROOM, 2200000);
        addSpawner(EntityType.AXOLOTL, 1900000);
        addSpawner(EntityType.TURTLE, 1800000);
        addSpawner(EntityType.HORSE, 1500000);
        addSpawner(EntityType.DONKEY, 1600000);
        addSpawner(EntityType.GOAT, 1400000);
        addSpawner(EntityType.FROG, 1400000);

        // Hostile / Farming Mobs
        addSpawner(EntityType.SPIDER, 1250000);
        addSpawner(EntityType.CAVE_SPIDER, 1400000);
        addSpawner(EntityType.ZOMBIE, 1500000);
        addSpawner(EntityType.HUSK, 1650000);
        addSpawner(EntityType.DROWNED, 1950000);
        addSpawner(EntityType.ZOMBIFIED_PIGLIN, 2400000);
        addSpawner(EntityType.SLIME, 2600000);
        addSpawner(EntityType.PIGLIN, 2700000);
        addSpawner(EntityType.SKELETON, 2750000);
        addSpawner(EntityType.STRAY, 2900000);
        addSpawner(EntityType.BOGGED, 3100000);
        addSpawner(EntityType.HOGLIN, 3000000);
        addSpawner(EntityType.MAGMA_CUBE, 3200000);
        addSpawner(EntityType.CREEPER, 3500000);
        addSpawner(EntityType.ENDERMAN, 4200000);
        addSpawner(EntityType.WITCH, 4500000);
        addSpawner(EntityType.GUARDIAN, 5000000);
        addSpawner(EntityType.BLAZE, 5800000);
        addSpawner(EntityType.BREEZE, 6200000);

        // Rare & OP Mobs
        addSpawner(EntityType.VILLAGER, 7500000);
        addSpawner(EntityType.GHAST, 8000000);
        addSpawner(EntityType.PHANTOM, 6500000);
        addSpawner(EntityType.PILLAGER, 5200000);
        addSpawner(EntityType.VINDICATOR, 7200000);
        addSpawner(EntityType.IRON_GOLEM, 10000000);
        addSpawner(EntityType.SHULKER, 12000000);
        addSpawner(EntityType.EVOKER, 15000000);
    }

    private void loadCuratedOverrides() {
        // === 1. WOOD (Exact screenshot Page 1 order: Acacia -> Bamboo -> Birch, then all other woods auto-added) ===
        add(Category.WOOD, Material.ACACIA_DOOR, 10, 2.5, false, null);
        add(Category.WOOD, Material.ACACIA_FENCE, 6, 1.5, false, null);
        add(Category.WOOD, Material.ACACIA_FENCE_GATE, 8, 2, false, null);
        add(Category.WOOD, Material.ACACIA_HANGING_SIGN, 12, 3, false, null);
        add(Category.WOOD, Material.ACACIA_LOG, 8, 2, false, null);
        add(Category.WOOD, Material.ACACIA_PLANKS, 3, 0.75, false, null);
        add(Category.WOOD, Material.ACACIA_PRESSURE_PLATE, 4, 1, false, null);
        add(Category.WOOD, Material.ACACIA_SIGN, 8, 2, false, null);
        add(Category.WOOD, Material.ACACIA_SLAB, 2, 0.5, false, null);
        add(Category.WOOD, Material.ACACIA_STAIRS, 4, 1, false, null);
        add(Category.WOOD, Material.ACACIA_TRAPDOOR, 6, 1.5, false, null);
        add(Category.WOOD, Material.ACACIA_WOOD, 10, 2.5, false, null);
        add(Category.WOOD, Material.BAMBOO_BLOCK, 12, 3, false, null);
        add(Category.WOOD, Material.BAMBOO_BUTTON, 3, 0.75, false, null);
        add(Category.WOOD, Material.BAMBOO_DOOR, 10, 2.5, false, null);
        add(Category.WOOD, Material.BAMBOO_FENCE, 6, 1.5, false, null);
        add(Category.WOOD, Material.BAMBOO_FENCE_GATE, 8, 2, false, null);
        add(Category.WOOD, Material.BAMBOO_HANGING_SIGN, 12, 3, false, null);
        add(Category.WOOD, Material.BAMBOO_MOSAIC, 6, 1.5, false, null);
        add(Category.WOOD, Material.BAMBOO_MOSAIC_SLAB, 3, 0.75, false, null);
        add(Category.WOOD, Material.BAMBOO_MOSAIC_STAIRS, 5, 1.25, false, null);
        add(Category.WOOD, Material.BAMBOO_PLANKS, 3, 0.75, false, null);
        add(Category.WOOD, Material.BAMBOO_PRESSURE_PLATE, 4, 1, false, null);
        add(Category.WOOD, Material.BAMBOO_SIGN, 8, 2, false, null);
        add(Category.WOOD, Material.BAMBOO_SLAB, 2, 0.5, false, null);
        add(Category.WOOD, Material.BAMBOO_STAIRS, 4, 1, false, null);
        add(Category.WOOD, Material.BAMBOO_TRAPDOOR, 6, 1.5, false, null);
        add(Category.WOOD, Material.BIRCH_BUTTON, 3, 0.75, false, null);
        add(Category.WOOD, Material.BIRCH_DOOR, 10, 2.5, false, null);
        add(Category.WOOD, Material.BIRCH_FENCE, 6, 1.5, false, null);
        add(Category.WOOD, Material.BIRCH_FENCE_GATE, 8, 2, false, null);
        add(Category.WOOD, Material.BIRCH_HANGING_SIGN, 12, 3, false, null);
        add(Category.WOOD, Material.BIRCH_LOG, 8.63, 2.15, false, null);
        add(Category.WOOD, Material.BIRCH_PLANKS, 3, 0.75, false, null);
        add(Category.WOOD, Material.BIRCH_PRESSURE_PLATE, 4, 1, false, null);
        add(Category.WOOD, Material.BIRCH_SIGN, 8, 2, false, null);
        add(Category.WOOD, Material.BIRCH_SLAB, 2, 0.5, false, null);
        add(Category.WOOD, Material.BIRCH_STAIRS, 4, 1, false, null);
        add(Category.WOOD, Material.BIRCH_TRAPDOOR, 6, 1.5, false, null);
        add(Category.WOOD, Material.BIRCH_WOOD, 10, 2.5, false, null);

        // === 2. FARM & FOOD (Requested Cactus/SugarCane/Bamboo rates) ===
        add(Category.FARM_AND_FOOD, Material.CACTUS, 100, 80, false, null);
        add(Category.FARM_AND_FOOD, Material.SUGAR_CANE, 80, 60, false, null);
        add(Category.FARM_AND_FOOD, Material.BAMBOO, 80, 70, false, null);
        add(Category.FARM_AND_FOOD, Material.CARROT, 10, 4, false, null);
        add(Category.FARM_AND_FOOD, Material.POTATO, 10, 4, false, null);
        add(Category.FARM_AND_FOOD, Material.POISONOUS_POTATO, 6, 1.5, false, null);
        add(Category.FARM_AND_FOOD, Material.WHEAT, 12, 5, false, null);
        add(Category.FARM_AND_FOOD, Material.WHEAT_SEEDS, 4, 1, false, null);
        add(Category.FARM_AND_FOOD, Material.BEETROOT, 10, 4, false, null);
        add(Category.FARM_AND_FOOD, Material.BEETROOT_SEEDS, 4, 1, false, null);
        add(Category.FARM_AND_FOOD, Material.MELON_SLICE, 8, 3, false, null);
        add(Category.FARM_AND_FOOD, Material.MELON, 24, 10, false, null);
        add(Category.FARM_AND_FOOD, Material.MELON_SEEDS, 6, 1.5, false, null);
        add(Category.FARM_AND_FOOD, Material.PUMPKIN, 20, 8, false, null);
        add(Category.FARM_AND_FOOD, Material.PUMPKIN_SEEDS, 6, 1.5, false, null);
        add(Category.FARM_AND_FOOD, Material.COCOA_BEANS, 12, 5, false, null);
        add(Category.FARM_AND_FOOD, Material.NETHER_WART, 16, 7, false, null);
        add(Category.FARM_AND_FOOD, Material.SWEET_BERRIES, 8, 3, false, null);
        add(Category.FARM_AND_FOOD, Material.GLOW_BERRIES, 12, 4, false, null);
        add(Category.FARM_AND_FOOD, Material.KELP, 8, 3, false, null);
        add(Category.FARM_AND_FOOD, Material.DRIED_KELP, 10, 4, false, null);
        add(Category.FARM_AND_FOOD, Material.BROWN_MUSHROOM, 10, 4, false, null);
        add(Category.FARM_AND_FOOD, Material.RED_MUSHROOM, 10, 4, false, null);
        add(Category.FARM_AND_FOOD, Material.CHORUS_FRUIT, 20, 8, false, null);
        add(Category.FARM_AND_FOOD, Material.TORCHFLOWER_SEEDS, 30, 10, false, null);
        add(Category.FARM_AND_FOOD, Material.PITCHER_POD, 30, 10, false, null);
        add(Category.FARM_AND_FOOD, Material.HAY_BLOCK, 90, 35, false, null);
        add(Category.FARM_AND_FOOD, Material.BONE_MEAL, 8, 2.5, false, null);

        // === 3. ORES (Exact screenshot Page 1 order) ===
        add(Category.ORES, Material.AMETHYST_BLOCK, 72, 18, false, null);
        add(Category.ORES, Material.AMETHYST_SHARD, 18, 4.5, false, null);
        add(Category.ORES, Material.CHARCOAL, 8, 2, false, null);
        add(Category.ORES, Material.COAL, 10, 2.5, false, null);
        add(Category.ORES, Material.COAL_BLOCK, 90, 22.5, false, null);
        add(Category.ORES, Material.COPPER_BLOCK, 135, 33.75, false, null);
        add(Category.ORES, Material.COPPER_INGOT, 15, 3.75, false, null);
        add(Category.ORES, Material.DIAMOND, 120, 30, false, null);
        add(Category.ORES, Material.DIAMOND_BLOCK, 1080, 270, false, null);
        add(Category.ORES, Material.EMERALD, 100, 25, false, null);
        add(Category.ORES, Material.EMERALD_BLOCK, 900, 225, false, null);
        add(Category.ORES, Material.FLINT, 8, 2, false, null);
        add(Category.ORES, Material.GLOWSTONE_DUST, 14, 3.5, false, null);
        add(Category.ORES, Material.GOLD_BLOCK, 315, 78.75, false, null);
        add(Category.ORES, Material.GOLD_INGOT, 35, 8.75, false, null);
        add(Category.ORES, Material.IRON_BLOCK, 225, 56.25, false, null);
        add(Category.ORES, Material.IRON_INGOT, 25, 6.25, false, null);
        add(Category.ORES, Material.LAPIS_BLOCK, 126, 31.5, false, null);
        add(Category.ORES, Material.LAPIS_LAZULI, 14, 3.5, false, null);
        add(Category.ORES, Material.NETHERITE_INGOT, 2200, 550, false, null);
        add(Category.ORES, Material.NETHERITE_SCRAP, 550, 137.5, false, null);
        add(Category.ORES, Material.NETHERITE_BLOCK, 19800, 4950, false, null);
        add(Category.ORES, Material.QUARTZ, 16, 4, false, null);
        add(Category.ORES, Material.RAW_COPPER, 12, 3, false, null);
        add(Category.ORES, Material.RAW_COPPER_BLOCK, 108, 27, false, null);
        add(Category.ORES, Material.RAW_GOLD, 28, 7, false, null);
        add(Category.ORES, Material.RAW_GOLD_BLOCK, 252, 63, false, null);
        add(Category.ORES, Material.RAW_IRON, 20, 5, false, null);
        add(Category.ORES, Material.RAW_IRON_BLOCK, 180, 45, false, null);
        add(Category.ORES, Material.REDSTONE, 12, 3, false, null);
        add(Category.ORES, Material.REDSTONE_BLOCK, 108, 27, false, null);
        add(Category.ORES, Material.ANCIENT_DEBRIS, 500, 125, false, null);
        add(Category.ORES, Material.IRON_NUGGET, 3, 0.75, false, null);
        add(Category.ORES, Material.GOLD_NUGGET, 4, 1, false, null);

        // === 4. MOB DROPS (Exact screenshot Page 1 order) ===
        add(Category.MOB_DROPS, Material.ARMADILLO_SCUTE, 35, 8.75, false, null);
        add(Category.MOB_DROPS, Material.ARROW, 5, 1.25, false, null);
        add(Category.MOB_DROPS, Material.BLAZE_ROD, 40, 10, false, null);
        add(Category.MOB_DROPS, Material.BONE, 8, 2, false, null);
        add(Category.MOB_DROPS, Material.BREEZE_ROD, 45, 11.25, false, null);
        add(Category.MOB_DROPS, Material.DRAGONS_BREATH, 120, 30, false, null);
        add(Category.MOB_DROPS, Material.ENDER_PEARL, 35, 8.75, false, null);
        add(Category.MOB_DROPS, Material.FEATHER, 6, 1.5, false, null);
        add(Category.MOB_DROPS, Material.GHAST_TEAR, 80, 20, false, null);
        add(Category.MOB_DROPS, Material.GLOW_INK_SAC, 16, 4, false, null);
        add(Category.MOB_DROPS, Material.GUNPOWDER, 15, 3.75, false, null);
        add(Category.MOB_DROPS, Material.INK_SAC, 10, 2.5, false, null);
        add(Category.MOB_DROPS, Material.LEATHER, 12, 3, false, null);
        add(Category.MOB_DROPS, Material.MAGMA_CREAM, 20, 5, false, null);
        add(Category.MOB_DROPS, Material.NAUTILUS_SHELL, 60, 15, false, null);
        add(Category.MOB_DROPS, Material.PHANTOM_MEMBRANE, 30, 7.5, false, null);
        add(Category.MOB_DROPS, Material.PRISMARINE_CRYSTALS, 18, 4.5, false, null);
        add(Category.MOB_DROPS, Material.PRISMARINE_SHARD, 15, 3.75, false, null);
        add(Category.MOB_DROPS, Material.RABBIT_FOOT, 45, 11.25, false, null);
        add(Category.MOB_DROPS, Material.RABBIT_HIDE, 10, 2.5, false, null);
        add(Category.MOB_DROPS, Material.ROTTEN_FLESH, 6, 1.5, false, null);
        add(Category.MOB_DROPS, Material.SHULKER_SHELL, 250, 62.5, false, null);
        add(Category.MOB_DROPS, Material.SLIME_BALL, 18, 4.5, false, null);
        add(Category.MOB_DROPS, Material.SPIDER_EYE, 10, 2.5, false, null);
        add(Category.MOB_DROPS, Material.STRING, 8, 2, false, null);
        add(Category.MOB_DROPS, Material.TURTLE_SCUTE, 55, 13.75, false, null);
        add(Category.MOB_DROPS, Material.WIND_CHARGE, 25, 6.25, false, null);
        add(Category.MOB_DROPS, Material.NETHER_STAR, 4000, 1000, false, null);
        add(Category.MOB_DROPS, Material.TOTEM_OF_UNDYING, 1500, 375, false, null);

        // === 5. DECORATION (Exact screenshot Page 1 order) ===
        add(Category.DECORATION, Material.LANTERN, 18, 4.5, false, null);
        add(Category.DECORATION, Material.BELL, 200, 50, false, null);
        add(Category.DECORATION, Material.BLACK_BANNER, 20, 5, false, null);
        add(Category.DECORATION, Material.BLACK_BED, 25, 6.25, false, null);
        add(Category.DECORATION, Material.BLACK_CANDLE, 12, 3, false, null);
        add(Category.DECORATION, Material.BLACK_CARPET, 6, 1.5, false, null);
        add(Category.DECORATION, Material.BLACK_SHULKER_BOX, 1200, 300, false, null);
        add(Category.DECORATION, Material.BLUE_BANNER, 20, 5, false, null);
        add(Category.DECORATION, Material.BLUE_BED, 25, 6.25, false, null);
        add(Category.DECORATION, Material.BLUE_CANDLE, 12, 3, false, null);
        add(Category.DECORATION, Material.BLUE_CARPET, 6, 1.5, false, null);
        add(Category.DECORATION, Material.BLUE_SHULKER_BOX, 1200, 300, false, null);
        add(Category.DECORATION, Material.BOOKSHELF, 35, 8.75, false, null);
        add(Category.DECORATION, Material.CHISELED_BOOKSHELF, 35, 8.75, false, null);
        add(Category.DECORATION, Material.CAMPFIRE, 18, 4.5, false, null);
        add(Category.DECORATION, Material.SOUL_CAMPFIRE, 22, 5.5, false, null);
        add(Category.DECORATION, Material.SOUL_LANTERN, 22, 5.5, false, null);
        add(Category.DECORATION, Material.CHERRY_LEAVES, 8, 2, false, null);
        add(Category.DECORATION, Material.PINK_PETALS, 8, 2, false, null);
        add(Category.DECORATION, Material.BROWN_BED, 25, 6.25, false, null);
        add(Category.DECORATION, Material.BEACON, 5000, 0, false, null);

        // === 6. BUILDING BLOCKS (Exact screenshot Page 1 order) ===
        add(Category.BUILDING_BLOCKS, Material.ANDESITE, 6, 1.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.ANDESITE_SLAB, 3, 0.75, false, null);
        add(Category.BUILDING_BLOCKS, Material.ANDESITE_STAIRS, 6, 1.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.ANDESITE_WALL, 6, 1.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.BASALT, 8, 2, false, null);
        add(Category.BUILDING_BLOCKS, Material.BLACKSTONE, 8, 2, false, null);
        add(Category.BUILDING_BLOCKS, Material.BLACKSTONE_SLAB, 4, 1, false, null);
        add(Category.BUILDING_BLOCKS, Material.BLACKSTONE_STAIRS, 8, 2, false, null);
        add(Category.BUILDING_BLOCKS, Material.BLACKSTONE_WALL, 8, 2, false, null);
        add(Category.BUILDING_BLOCKS, Material.BLUE_ICE, 60, 15, false, null);
        add(Category.BUILDING_BLOCKS, Material.BRICKS, 14, 3.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.BRICK_SLAB, 7, 1.75, false, null);
        add(Category.BUILDING_BLOCKS, Material.BRICK_STAIRS, 14, 3.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.BRICK_WALL, 14, 3.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.CALCITE, 10, 2.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.CLAY, 10, 2.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.COBBLESTONE, 4, 1, false, null);
        add(Category.BUILDING_BLOCKS, Material.DEEPSLATE, 6, 1.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.DIORITE, 6, 1.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.DIRT, 4, 1, false, null);
        add(Category.BUILDING_BLOCKS, Material.GRANITE, 6, 1.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.GRAVEL, 6, 1.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.ICE, 15, 3.75, false, null);
        add(Category.BUILDING_BLOCKS, Material.NETHERRACK, 4, 1, false, null);
        add(Category.BUILDING_BLOCKS, Material.OBSIDIAN, 60, 15, false, null);
        add(Category.BUILDING_BLOCKS, Material.PACKED_ICE, 30, 7.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.SAND, 6, 1.5, false, null);
        add(Category.BUILDING_BLOCKS, Material.STONE, 6, 1.5, false, null);

        // === 7. MISCELLANEOUS (Exact screenshot Page 1 order — NO Armor & NO Tools) ===
        add(Category.MISCELLANEOUS, Material.SADDLE, 120, 30, false, null);
        add(Category.MISCELLANEOUS, Material.BUNDLE, 80, 20, false, null);
        add(Category.MISCELLANEOUS, Material.CHEST, 20, 5, false, null);
        add(Category.MISCELLANEOUS, Material.BARREL, 20, 5, false, null);
        add(Category.MISCELLANEOUS, Material.ENDER_CHEST, 500, 125, false, null);
        add(Category.MISCELLANEOUS, Material.SHULKER_BOX, 1200, 300, false, null);
        add(Category.MISCELLANEOUS, Material.SPONGE, 250, 62.5, false, null);
        add(Category.MISCELLANEOUS, Material.WET_SPONGE, 250, 62.5, false, null);
        add(Category.MISCELLANEOUS, Material.CRAFTING_TABLE, 15, 3.75, false, null);
        add(Category.MISCELLANEOUS, Material.FURNACE, 20, 5, false, null);
        add(Category.MISCELLANEOUS, Material.BLAST_FURNACE, 50, 12.5, false, null);
        add(Category.MISCELLANEOUS, Material.SMOKER, 35, 8.75, false, null);
        add(Category.MISCELLANEOUS, Material.ANVIL, 200, 50, false, null);
        add(Category.MISCELLANEOUS, Material.ENCHANTING_TABLE, 450, 112.5, false, null);
        add(Category.MISCELLANEOUS, Material.GRINDSTONE, 30, 7.5, false, null);
        add(Category.MISCELLANEOUS, Material.SMITHING_TABLE, 40, 10, false, null);
        add(Category.MISCELLANEOUS, Material.COMPOSTER, 20, 5, false, null);
        add(Category.MISCELLANEOUS, Material.LOOM, 20, 5, false, null);
        add(Category.MISCELLANEOUS, Material.HOPPER, 85, 21.25, false, null);
        add(Category.MISCELLANEOUS, Material.LODESTONE, 400, 100, false, null);
        add(Category.MISCELLANEOUS, Material.LADDER, 10, 2.5, false, null);
        add(Category.MISCELLANEOUS, Material.SCAFFOLDING, 12, 3, false, null);
        add(Category.MISCELLANEOUS, Material.BUCKET, 40, 10, false, null);
        add(Category.MISCELLANEOUS, Material.WATER_BUCKET, 45, 11.25, false, null);
        add(Category.MISCELLANEOUS, Material.LAVA_BUCKET, 60, 15, false, null);
        add(Category.MISCELLANEOUS, Material.COMPASS, 35, 8.75, false, null);
        add(Category.MISCELLANEOUS, Material.CLOCK, 45, 11.25, false, null);
        add(Category.MISCELLANEOUS, Material.SPYGLASS, 55, 13.75, false, null);
        add(Category.MISCELLANEOUS, Material.NAME_TAG, 150, 37.5, false, null);
        add(Category.MISCELLANEOUS, Material.LEAD, 40, 10, false, null);
        add(Category.MISCELLANEOUS, Material.SHEARS, 35, 8.75, false, null);
        add(Category.MISCELLANEOUS, Material.FLINT_AND_STEEL, 30, 7.5, false, null);
        add(Category.MISCELLANEOUS, Material.GLASS_BOTTLE, 8, 2, false, null);
        add(Category.MISCELLANEOUS, Material.FIREWORK_ROCKET, 25, 6.25, false, null);
        add(Category.MISCELLANEOUS, Material.BOOK, 20, 5, false, null);
        add(Category.MISCELLANEOUS, Material.STICK, 4, 1, false, null);
        add(Category.MISCELLANEOUS, Material.BOWL, 6, 1.5, false, null);
        add(Category.MISCELLANEOUS, Material.BRICK, 10, 2.5, false, null);
        add(Category.MISCELLANEOUS, Material.ELYTRA, 15000, 0, false, null);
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

            if (isArmor(n) || isTool(n)) {
                continue;
            }

            if (isWood(n)) {
                double p = priceForWood(n);
                add(Category.WOOD, mat, p, sellFor(p), false, null);
            } else if (isFarmOrFood(mat, n)) {
                double p = mat.isEdible() ? 12 : 8;
                add(Category.FARM_AND_FOOD, mat, p, sellFor(p), false, null);
            } else if (isMobDrop(n)) {
                double p = priceForMobDrop(n);
                add(Category.MOB_DROPS, mat, p, sellFor(p), false, null);
            } else if (isDecoration(n)) {
                double p = priceForDecoration(n);
                add(Category.DECORATION, mat, p, sellFor(p), false, null);
            } else if (mat.isBlock() && isBuildingBlock(n)) {
                double p = priceForBuilding(n);
                add(Category.BUILDING_BLOCKS, mat, p, sellFor(p), false, null);
            } else {
                add(Category.MISCELLANEOUS, mat, 20, 5, false, null);
            }
        }
    }

    private boolean isArmor(String n) {
        return n.endsWith("_HELMET") || n.endsWith("_CHESTPLATE")
                || n.endsWith("_LEGGINGS") || n.endsWith("_BOOTS")
                || n.endsWith("_HORSE_ARMOR") || n.equals("TURTLE_HELMET");
    }

    private boolean isTool(String n) {
        return n.endsWith("_SWORD") || n.endsWith("_PICKAXE") || n.endsWith("_AXE")
                || n.endsWith("_SHOVEL") || n.endsWith("_HOE") || n.equals("BOW")
                || n.equals("CROSSBOW") || n.equals("TRIDENT") || n.equals("MACE")
                || n.equals("SHIELD") || n.equals("FISHING_ROD") || n.equals("BRUSH")
                || n.equals("CARROT_ON_A_STICK") || n.equals("WARPED_FUNGUS_ON_A_STICK");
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

    private boolean isWood(String n) {
        return n.contains("OAK_") || n.contains("SPRUCE_") || n.contains("BIRCH_")
                || n.contains("JUNGLE_") || n.contains("ACACIA_") || n.contains("MANGROVE_")
                || n.contains("CHERRY_") || n.contains("CRIMSON_") || n.contains("WARPED_")
                || n.contains("PALE_OAK") || n.contains("BAMBOO_") || n.endsWith("_LOG")
                || n.endsWith("_WOOD") || n.endsWith("_STEM") || n.endsWith("_HYPHAE")
                || n.endsWith("_PLANKS") || n.endsWith("_SAPLING") || n.endsWith("_SHELF")
                || n.endsWith("_SIGN") || n.endsWith("_HANGING_SIGN") || n.endsWith("_BOAT")
                || n.endsWith("_CHEST_BOAT") || n.endsWith("_RAFT");
    }

    private boolean isFarmOrFood(Material mat, String n) {
        return mat.isEdible() || n.endsWith("_SEEDS") || n.equals("WHEAT") || n.equals("SUGAR_CANE")
                || n.equals("BAMBOO") || n.equals("CACTUS") || n.equals("PUMPKIN") || n.equals("MELON")
                || n.equals("HAY_BLOCK") || n.equals("HONEYCOMB") || n.equals("EGG") || n.equals("COCOA_BEANS")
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
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.2f);
    }

    public static void playNotSellableUmm(Player player) {
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 0.9f);
    }
}
