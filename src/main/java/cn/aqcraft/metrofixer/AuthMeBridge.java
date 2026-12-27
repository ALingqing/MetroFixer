package cn.aqcraft.metrofixer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class AuthMeBridge {
    private static final String API_CLASS = "fr.xephi.authme.api.v3.AuthMeApi";

    private final Object api;
    private final Method isAuthenticated;
    private final Logger logger;
    private final AtomicBoolean failureLogged = new AtomicBoolean();

    AuthMeBridge(Plugin authMe, Logger logger) throws ReflectiveOperationException {
        Class<?> apiClass = Class.forName(API_CLASS, true, authMe.getClass().getClassLoader());
        Method getInstance = apiClass.getMethod("getInstance");
        api = getInstance.invoke(null);
        if (api == null) {
            throw new IllegalStateException("AuthMe API is not initialized.");
        }
        isAuthenticated = apiClass.getMethod("isAuthenticated", Player.class);
        this.logger = logger;
    }

    boolean isAuthenticated(Player player) {
        try {
            return Boolean.TRUE.equals(isAuthenticated.invoke(api, player));
        } catch (IllegalAccessException | InvocationTargetException exception) {
            if (failureLogged.compareAndSet(false, true)) {
                logger.log(Level.SEVERE, "AuthMe authentication check failed; Metro boarding will be denied.", exception);
            }
            return false;
        }
    }
}