package plugin.oreHunt;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import plugin.oreHunt.command.OreHuntCommand;

public final class Main extends JavaPlugin {

  @Override
  public void onEnable() {
    OreHuntCommand oreHuntCommand =new OreHuntCommand(this);
    Bukkit.getPluginManager().registerEvents(oreHuntCommand, this);
    getCommand("oreHunt").setExecutor(oreHuntCommand);
  }
}
