package plugin.oreHunt.command;

import java.util.Objects;
import org.bukkit.Bukkit;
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
import plugin.oreHunt.Main;
import plugin.oreHunt.data.PlayerScore;

public class OreHuntCommand implements CommandExecutor, Listener {

  private Main main;
  private ItemStack[] savedContents;
  private boolean playing = false;
  private PlayerScore playerScore;

  public OreHuntCommand(Main main) {
    this.main = main;
  }

  @Override
  public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
    if (sender instanceof Player player) {
      if (playing) {
        player.sendMessage("すでにゲーム中です");
        return true;
      }
      playerScore = new PlayerScore();
      playerScore.setPlayerName(player.getName());
      playerScore.setGameTime(20);
      playing = true;
      initPlayerStatus(player);
      player.sendTitle("ゲーム開始！",
          "制限時間は" + playerScore.getGameTime() + "秒！",
          10, 70, 20);

      Bukkit.getScheduler().runTaskTimer(main, task -> {
        if (playerScore.getGameTime() <= 0) {
          task.cancel();
          playing = false;
          player.sendTitle("ゲーム終了！",
              playerScore.getPlayerName() + "合計" + playerScore.getScore() + "点！",
              10, 70, 20);

          playerScore.setScore(0);
          player.getInventory().setContents(savedContents);
          return;
        }
        playerScore.setGameTime(playerScore.getGameTime() - 1);
      }, 10, 20);
    }
    return false;
  }

  /**
   * ゲーム中に銅鉱石ブロックが壊された時、点数をスコアに加算します。
   *
   * @param e 鉱石採掘イベント
   */
  @EventHandler
  public void onBlockBreak(BlockBreakEvent e) {
    Player player = e.getPlayer();
    Material type = e.getBlock().getType();
    if (!playing) {
      return;
    }
    if (Objects.isNull(player) || player.getName().isEmpty()) {
      return;
    }
    if (playerScore.getPlayerName().equals(player.getName())) {
      int point = oreScore(type);
      playerScore.setScore(playerScore.getScore() + point);
      player.sendMessage("現在のスコア: " + playerScore.getScore() + "点");
    }
  }

  /**
   * プレイヤーが壊した鉱石の種類によってスコアを返します。
   *
   * @param type 壊した鉱石の種類
   * @return 壊した鉱石のスコア
   */
  private int oreScore(Material type) {
    int point = switch (type) {
      case COPPER_ORE -> 10;
      case IRON_ORE -> 20;
      case GOLD_ORE -> 30;
      case DIAMOND_ORE -> 40;
      default -> 0;
    };
    return point;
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
