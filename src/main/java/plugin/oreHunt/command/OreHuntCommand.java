package plugin.oreHunt.command;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jspecify.annotations.NonNull;

public class OreHuntCommand implements CommandExecutor, Listener {

  private ItemStack[] savedContents;
  private boolean playing = false;
  private Player player;
  private int score;

  @Override
  public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
    if (sender instanceof Player player) {
      this.player = player;
      playing = true;
      score = 0;
      initPlayerStatus(player);
    }
    return false;
  }

  @EventHandler
  public void onBlockBreak(BlockBreakEvent e) {
    if (!playing) {
      return;
    }
    Player player = e.getPlayer();
    Material type = e.getBlock().getType();
    if (this.player.getName().equals(player.getName())) {
      if (type == Material.COPPER_ORE) {
        score += 10;
        player.sendMessage("現在のスコア: " + score + "点");
      }
    }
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
