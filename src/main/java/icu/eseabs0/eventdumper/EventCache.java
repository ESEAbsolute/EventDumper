package icu.eseabs0.eventdumper;

import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.RegisteredListener;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class EventCache {
    private static final Map<String, Class<? extends Event>> EVENT_CLASSES = new ConcurrentHashMap<>();
    private static boolean initialized = false;

    public static synchronized void initialize() {
        if (initialized) return;

        for (HandlerList hl : HandlerList.getHandlerLists()) {
            for (RegisteredListener rl : hl.getRegisteredListeners()) {
                Class<?> listenerClass = rl.getListener().getClass();

                for (Method m : listenerClass.getDeclaredMethods()) {
                    if (!m.isAnnotationPresent(EventHandler.class)) continue;

                    Class<?>[] params = m.getParameterTypes();
                    if (params.length != 1) continue;

                    if (!Event.class.isAssignableFrom(params[0])) continue;

                    @SuppressWarnings("unchecked")
                    Class<? extends Event> candidate = (Class<? extends Event>) params[0];

                    EVENT_CLASSES.put(candidate.getSimpleName(), candidate);
                }
            }
        }

        initialized = true;
    }


    public static Set<String> getEventNames() {
        initialize();
        return EVENT_CLASSES.keySet();
    }

    public static Class<? extends Event> getEventClass(String name) {
        initialize();
        return EVENT_CLASSES.get(name);
    }

    public static synchronized void refresh() {
        EVENT_CLASSES.clear();
        initialized = false;
        initialize();
    }
}
