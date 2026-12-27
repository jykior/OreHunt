package plugin.oreHunt.command;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jspecify.annotations.NonNull;

public class oreHuntCommand implements CommandExecutor {

  private ItemStack[] savedContents;

  @Override
  public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
    if (sender instanceof Player player) {
      initPlayerStatus(player);
    }
    return false;
  }

  /**
   * ゲームを始める前にプレイヤーの状態を設定する。 体力と空腹度を最大にして、所持品と装備を保存した後、所持品を削除し鉄の装備一式と鉄のピッケル&鉄の剣を渡す。
   *
   * @param player コマンドを実行したプレイヤー
   */
  private void initPlayerStatus(Player player) {
    player.setHealth(20);
    player.setFoodLevel(20);
    PlayerInventory inventory = player.getInventory();
    savedContents = inventory.getContents();
    inventory.clear();

    inventory.setArmorContents(new ItemStack[]{
        new ItemStack(Material.IRON_BOOTS),
        new ItemStack(Material.IRON_LEGGINGS),
        new ItemStack(Material.IRON_CHESTPLATE),
        new ItemStack(Material.IRON_HELMET),
    });

    inventory.setItem(0, new ItemStack(Material.IRON_PICKAXE));
    inventory.setItem(1, new ItemStack(Material.IRON_SWORD));
    inventory.setItemInOffHand(new ItemStack(Material.SHIELD));
  }
}
