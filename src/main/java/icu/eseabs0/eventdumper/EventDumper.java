package icu.eseabs0.eventdumper;

import org.bukkit.plugin.java.JavaPlugin;

public final class EventDumper extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        this.getCommand("dumpevent").setExecutor(new DumpEventCommand(this));
        this.getCommand("dumpevent").setTabCompleter(new DumpEventCommand(this));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
