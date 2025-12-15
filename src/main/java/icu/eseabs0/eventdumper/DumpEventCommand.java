package icu.eseabs0.eventdumper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.*;

public class DumpEventCommand implements TabExecutor {
    private final JavaPlugin plugin;
    private final Set<String> eventNames;

    public DumpEventCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        this.eventNames = EventCache.getEventNames();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (!sender.hasPermission("eventdumper.dump")) {
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage("Usage: /dumpevent <EventName>");
            return true;
        }

        String eventSimpleName = args[0];

        if ("refresh".equals(eventSimpleName)) {
            EventCache.refresh();
            sender.sendMessage("Event cache refreshed");
            return true;
        }

        Class<? extends Event> eventClass = EventCache.getEventClass(eventSimpleName);

        if (!eventNames.contains(eventSimpleName) || eventClass == null) {
            EventCache.refresh();
            eventClass = EventCache.getEventClass(eventSimpleName);
            if (!eventNames.contains(eventSimpleName) || eventClass == null) {
                sender.sendMessage("Unknown event (case-sensitive): " + eventSimpleName);
                return true;
            }
        }

        HandlerList handlerList;
        try {
            Method m = eventClass.getMethod("getHandlerList");
            handlerList = (HandlerList) m.invoke(null);
        } catch (ReflectiveOperationException e) {
            sender.sendMessage("Event has no HandlerList: " + eventSimpleName);
            return true;
        }

        RegisteredListener[] listeners = handlerList.getRegisteredListeners();
        if (listeners.length == 0) {
            sender.sendMessage("No listeners registered.");
            return true;
        }

        Map<String, List<RegisteredListener>> byPlugin = new LinkedHashMap<>();

        for (RegisteredListener rl : listeners) {
            byPlugin.computeIfAbsent(
                            rl.getPlugin().getName(),
                            k -> new ArrayList<>()
                    ).add(rl);
        }

        // =================== Output ===================

        Component separator =
                Component.text(
                        "========================================",
                        NamedTextColor.GRAY
                );

        sender.sendMessage(separator);
        sender.sendMessage(
                Component.text("Listeners of ", NamedTextColor.WHITE)
                        .append(Component.text(eventClass.getSimpleName(), NamedTextColor.WHITE))
        );
        sender.sendMessage(separator);

        for (Map.Entry<String, List<RegisteredListener>> entry : byPlugin.entrySet()) {

            sender.sendMessage(
                    Component.text("In plugin ", NamedTextColor.YELLOW)
                            .append(Component.text(entry.getKey(), NamedTextColor.YELLOW))
                            .append(Component.text(":", NamedTextColor.YELLOW))
            );

            for (RegisteredListener rl : entry.getValue()) {

                Component line =
                        Component.text(" -  ")
                                .append(
                                        Component.text(
                                                rl.getListener().getClass().getName(),
                                                NamedTextColor.GREEN
                                        )
                                )
                                .append(Component.text("; Priority=", NamedTextColor.WHITE))
                                .append(
                                        Component.text(
                                                rl.getPriority().name(),
                                                NamedTextColor.DARK_PURPLE
                                        )
                                );

                sender.sendMessage(line);
            }
        }

        sender.sendMessage(separator);

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length != 1) {
            return List.of();
        }

        if(!sender.hasPermission("eventdumper.dump")) {
            return List.of();
        }

        String input = args[0].toLowerCase(Locale.ROOT);

        return EventCache.getEventNames().stream()
                .filter(name -> matchesCamelCase(name, input))
                .sorted()
                .toList();

    }

    private static boolean matchesCamelCase(String name, String input) {
        if (name.equalsIgnoreCase(input)) return true; // 完全匹配

        String[] parts = name.split("(?=[A-Z])");

        StringBuilder sb = new StringBuilder();
        for (String part : parts) sb.append(part.toLowerCase(Locale.ROOT));

        String joined = sb.toString();
        return joined.startsWith(input.toLowerCase(Locale.ROOT)) || "refresh".startsWith(input.toLowerCase(Locale.ROOT));
    }
}
