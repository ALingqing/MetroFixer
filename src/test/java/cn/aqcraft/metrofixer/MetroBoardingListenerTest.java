package cn.aqcraft.metrofixer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.Test;

class MetroBoardingListenerTest {
    private static final NamespacedKey METRO_KEY = NamespacedKey.fromString("metro:is_metro");

    @Test
    void deniesUnauthenticatedPlayerBoardingMetroMinecart() {
        Player player = mock(Player.class);
        Minecart minecart = metroMinecart();
        VehicleEnterEvent event = new VehicleEnterEvent(minecart, player);
        MetroBoardingListener listener = new MetroBoardingListener(ignored -> false);

        listener.onVehicleEnter(event);

        assertTrue(event.isCancelled());
        verify(player).sendMessage(any(Component.class));
    }

    @Test
    void allowsAuthenticatedPlayerAndDoesNotMessage() {
        Player player = mock(Player.class);
        VehicleEnterEvent event = new VehicleEnterEvent(metroMinecart(), player);
        MetroBoardingListener listener = new MetroBoardingListener(ignored -> true);

        listener.onVehicleEnter(event);

        assertFalse(event.isCancelled());
        verify(player, never()).sendMessage(any(Component.class));
    }

    @Test
    void ignoresOrdinaryMinecarts() {
        Player player = mock(Player.class);
        Minecart minecart = mock(Minecart.class);
        PersistentDataContainer data = mock(PersistentDataContainer.class);
        when(minecart.getPersistentDataContainer()).thenReturn(data);
        when(data.has(any(NamespacedKey.class), eq(PersistentDataType.BYTE))).thenReturn(false);
        VehicleEnterEvent event = new VehicleEnterEvent(minecart, player);
        MetroBoardingListener listener = new MetroBoardingListener(ignored -> false);

        listener.onVehicleEnter(event);

        assertFalse(event.isCancelled());
        verify(data).has(METRO_KEY, PersistentDataType.BYTE);
        verify(player, never()).sendMessage(any(Component.class));
    }

    private Minecart metroMinecart() {
        Minecart minecart = mock(Minecart.class);
        PersistentDataContainer data = mock(PersistentDataContainer.class);
        when(minecart.getPersistentDataContainer()).thenReturn(data);
        when(data.has(eq(METRO_KEY), eq(PersistentDataType.BYTE))).thenReturn(true);
        return minecart;
    }
}