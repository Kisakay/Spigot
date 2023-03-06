package fr.paladrillspigot;

import fr.paladrillspigot.CapeCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class PalaDrillSpigot extends JavaPlugin {
    @Override
    public void onEnable() {

        //Register your commands one by one and provide an instance of the class
        getCommand("cape").setExecutor(new CapeCommand());

    }
    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
