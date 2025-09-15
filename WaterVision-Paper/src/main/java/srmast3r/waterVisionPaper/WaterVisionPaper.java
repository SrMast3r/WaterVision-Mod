package srmast3r.waterVisionPaper;

import org.bukkit.plugin.java.JavaPlugin;

public final class WaterVisionPaper extends JavaPlugin {

    @Override
    public void onEnable() {
        VideoPaperCommand cmd = new VideoPaperCommand(this);

        this.getCommand("videopaper").setExecutor(cmd);
        this.getCommand("videopaper").setTabCompleter(cmd);

    }

    @Override
    public void onDisable() {
    }
}
