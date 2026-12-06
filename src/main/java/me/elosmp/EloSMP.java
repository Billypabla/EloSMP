package me.elosmp;

import me.elosmp.command.EloAdminCommand;
import me.elosmp.command.EloCommand;
import me.elosmp.data.EloManager;
import me.elosmp.listener.EloDeathListener;
import me.elosmp.upgrade.UpgradeManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class EloSMP extends JavaPlugin {
    private EloManager eloManager;
    private UpgradeManager upgradeManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            eloManager = new EloManager(this);
        } catch (Exception exception) {
            getLogger().severe("Could not initialise the ELO database: " + exception.getMessage());
            exception.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        upgradeManager = new UpgradeManager(this, eloManager);
        getServer().getPluginManager().registerEvents(new EloDeathListener(this, eloManager), this);
        getServer().getPluginManager().registerEvents(upgradeManager, this);
        Objects.requireNonNull(getCommand("elo")).setExecutor(new EloCommand(this, eloManager));
        Objects.requireNonNull(getCommand("eloadmin")).setExecutor(new EloAdminCommand(this, eloManager));
        Objects.requireNonNull(getCommand("eloshop")).setExecutor(new me.elosmp.command.UpgradeCommand(upgradeManager, false));
        Objects.requireNonNull(getCommand("elovault")).setExecutor(new me.elosmp.command.UpgradeCommand(upgradeManager, true));
        getLogger().info("EloSMP has been enabled.");
    }

    @Override
    public void onDisable() {
        if (eloManager != null) eloManager.close();
    }
}
