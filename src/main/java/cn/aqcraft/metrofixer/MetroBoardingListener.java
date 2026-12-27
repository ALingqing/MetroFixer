package cn.aqcraft.metrofixer;

import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.persistence.PersistentDataType;

final class MetroBoardingListener implements Listener {
    private static final NamespacedKey METRO_MINECART_KEY = NamespacedKey.fromString("metro:is_metro");
    private static final Component LOGIN_REQUIRED_MESSAGE =
            Component.text("请先登录后再乘坐地铁。", NamedTextColor.RED);

    private final Predicate<Player> authenticated;

    MetroBoardingListener(Predicate<Player> authenticated) {
        this.authenticated = authenticated;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onVehicleEnter(VehicleEnterEvent event) {
        if (!(event.getEntered() instanceof Player player)
                || !(event.getVehicle() instanceof Minecart minecart)
                || !isMetroMinecart(minecart)
                || authenticated.test(player)) {
            return;
        }

        event.setCancelled(true);
        player.sendMessage(LOGIN_REQUIRED_MESSAGE);
    }

    private boolean isMetroMinecart(Minecart minecart) {
        return METRO_MINECART_KEY != null
                && minecart.getPersistentDataContainer().has(METRO_MINECART_KEY, PersistentDataType.BYTE);
    }
}