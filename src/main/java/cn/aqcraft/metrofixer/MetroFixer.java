package cn.aqcraft.metrofixer;

import java.util.logging.Level;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class MetroFixer extends JavaPlugin {
    @Override
    public void onEnable() {
        Plugin authMe = getServer().getPluginManager().getPlugin("AuthMe");
        if (authMe == null || !authMe.isEnabled()) {
            getLogger().severe("AuthMe Reloaded is required; disabling MetroFixer.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        try {
            AuthMeBridge authMeBridge = new AuthMeBridge(authMe, getLogger());
            getServer().getPluginManager().registerEvents(new MetroBoardingListener(authMeBridge::isAuthenticated), this);
        } catch (ReflectiveOperationException | IllegalStateException exception) {
            getLogger().log(Level.SEVERE, "Could not connect to the AuthMe Reloaded API; disabling MetroFixer.", exception);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("MetroFixer enabled: unauthenticated players cannot board Metro trains.");
    }
}