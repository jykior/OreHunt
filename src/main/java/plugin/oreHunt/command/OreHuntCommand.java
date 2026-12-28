package plugin.oreHunt.command;

import java.util.ArrayList;
import java.util.List;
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
  private List<PlayerScore> playerScoreList = new ArrayList<>();
  private int gameTime = 20;

  public OreHuntCommand(Main main) {
    this.main = main;
  }

  @Override
  public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
    if (sender instanceof Player player) {
      if (playerScoreList.isEmpty()) {
        addNewPlayer(player);
      } else {
        for (PlayerScore playerScore : playerScoreList) {
          if (!playerScore.getPlayerName().equals(player.getName())) {
            addNewPlayer(player);
          }
        }
      }
      gameTime = 20;
      playing = true;
      initPlayerStatus(player);
      player.sendMessage("ゲーム開始！制限時間は"+gameTime+"秒！");

      Bukkit.getScheduler().runTaskTimer(main, task -> {
        if (gameTime <= 0) {
          task.cancel();
          playing = false;
          player.sendMessage("ゲーム終了！");
          player.getInventory().setContents(savedContents);
          return;
        }
        gameTime--;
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
    if (Objects.isNull(player) || playerScoreList.isEmpty()) {
      return;
    }
    for (PlayerScore playerScore : playerScoreList) {
      if (playerScore.getPlayerName().equals(player.getName())) {
        if (type == Material.COPPER_ORE) {
          playerScore.setScore(playerScore.getScore() + 10);
          player.sendMessage("現在のスコア: " + playerScore.getScore() + "点");
        }
      }
    }
  }


  /**
   * 新規のプレイヤー情報をリストに追加します。
   *
   * @param player コマンドを実行したプレイヤー
   */
  private void addNewPlayer(Player player) {
    PlayerScore newPlayer = new PlayerScore();
    newPlayer.setPlayerName(player.getName());
    playerScoreList.add(newPlayer);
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
