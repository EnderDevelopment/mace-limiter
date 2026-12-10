package com.enderdevelopment.plugin;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Plugin entry point. Limits the number of maces per server to 3 and makes
 * crafted maces unbreakable while the limit is not reached.
 */
public final class Main extends JavaPlugin {

    private MaceManager maceManager;
    private MaceListener maceListener;

    @Override
    public void onEnable() {
        maceManager = new MaceManager(this);
        maceListener = new MaceListener(this, maceManager);
        getServer().getPluginManager().registerEvents(maceListener, this);
        getLogger().info("MaceLimit enabled: server mace limit is " + MaceManager.MACE_LIMIT + ".");
    }

    @Override
    public void onDisable() {
        getLogger().info("MaceLimit disabled.");
    }
}
