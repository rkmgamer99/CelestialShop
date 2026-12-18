package org.celestialpixel.shop;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.celestialpixel.shop.data.ShopCatalog;
import org.celestialpixel.shop.gui.MarketplaceMenu;
import org.celestialpixel.shop.gui.SellMenu;

public class CelestialShopPlugin extends JavaPlugin {

    private static CelestialShopPlugin instance;
    private Economy economy;
    private ShopCatalog catalog;
    private MarketplaceMenu marketplaceMenu;
    private SellMenu sellMenu;

    public static CelestialShopPlugin getInstance() {
        return instance;
    }

    public Economy getEconomy() {
        return economy;
    }

    public ShopCatalog getCatalog() {
        return catalog;
    }

    public MarketplaceMenu getMarketplaceMenu() {
        return marketplaceMenu;
    }

    public SellMenu getSellMenu() {
        return sellMenu;
    }

    @Override
    public void onEnable() {
        instance = this;

        if (!setupEconomy()) {
            getLogger().severe("Vault economy not found! Disabling CelestialShop.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.catalog = new ShopCatalog();
        this.marketplaceMenu = new MarketplaceMenu(this);
        this.sellMenu = new SellMenu(this);

        getServer().getPluginManager().registerEvents(this.marketplaceMenu, this);
        getServer().getPluginManager().registerEvents(this.sellMenu, this);

        getLogger().info("CelestialShop enabled for CELESTIALPIXEL.ORG!");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        String cmd = command.getName().toLowerCase();
        if (cmd.equals("shop")) {
            ShopCatalog.playOpenTung(player);
            marketplaceMenu.open(player);
            return true;
        }

        if (cmd.equals("sell")) {
            ShopCatalog.playOpenTung(player);
            sellMenu.open(player);
            return true;
        }

        return false;
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
