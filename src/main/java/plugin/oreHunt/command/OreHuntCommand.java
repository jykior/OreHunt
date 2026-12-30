package plugin.oreHunt.command;

import java.util.SplittableRandom;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jspecify.annotations.NonNull;
import plugin.oreHunt.Main;
import plugin.oreHunt.data.PlayerScore;

/**
 * 制限時間内に鉱石を採掘して、スコアを獲得するゲームを起動するコマンドです。 スコアは鉱石の種類によって変わり、採掘した鉱石の合計によってスコアが変動します。 結果はプレイヤー名、点数などで保存されます。
 */
public class OreHuntCommand extends BaseCommand implements Listener {

  private static final int GAME_TIME = 20;
  private final Main main;
  private ItemStack[] savedContents;
  private PlayerScore playerScore;

  public OreHuntCommand(Main main) {
    this.main = main;
  }

  @Override
  public boolean onExecutePlayerCommand(Player player) {
    Location returnLocation = teleportPlayer(player);
    playerScore = new PlayerScore(player.getName());
    playerScore.setGameTime(GAME_TIME);
    setPlaying(true);
    initPlayerStatus(player);

    player.sendTitle("ゲーム開始！",
        "制限時間は" + playerScore.getGameTime() + "秒！",
        10, 70, 20);

    Bukkit.getScheduler().runTaskTimer(main, task -> {
      if (playerScore.getGameTime() <= 0) {
        task.cancel();
        setPlaying(false);

        player.sendTitle("ゲーム終了！",
            playerScore.getPlayerName() + " 合計 " + playerScore.getScore() + "点！",
            10, 70, 20);

        player.getInventory().setContents(savedContents);
        removePotionEffects(player);
        player.teleport(returnLocation);
        return;
      }
      playerScore.setGameTime(playerScore.getGameTime() - 1);
    }, 10, 20);
    return true;
  }

  @Override
  public boolean onExecuteNPCCommand(@NonNull CommandSender sender) {
    return false;
  }

  /**
   * ゲーム中に鉱石が壊された時、鉱石の種類に応じた点数をスコアに加算します。
   *
   * @param e 鉱石採掘イベント
   */
  @EventHandler
  public void onBlockBreak(BlockBreakEvent e) {
    Player player = e.getPlayer();
    if (!isPlaying()) {
      return;
    }
    if (playerScore.getPlayerName().equals(player.getName())) {
      int point = getOreScore(e.getBlock().getType());
      playerScore.setScore(playerScore.getScore() + point);
      if (point > 0) {
        player.sendMessage(point + "点追加！現在のスコアは: " + playerScore.getScore() + "点");
        randomSpawnEnemy(e);
      }
    }
  }

  /**
   * ブロックを壊したときにランダムで敵を出現させます。
   * @param e 鉱石採掘イベント
   */
  private void randomSpawnEnemy(BlockBreakEvent e) {
    if (new SplittableRandom().nextInt(10) == 0) {
      e.getBlock().getWorld()
          .spawnEntity(e.getBlock().getLocation(), EntityType.ZOMBIE);
    }
  }

  /**
   * コマンド実行時の場所を保存し、プレイヤーを開始地点にテレポートします。
   *
   * @param player コマンドを実行したプレイヤー
   * @return テレポート前の場所
   */
  private @NonNull Location teleportPlayer(Player player) {
    Location returnLocation = player.getLocation();
    player.teleport(new Location(Bukkit.getWorld("world"), 477, 66, -159));
    return returnLocation;
  }

  /**
   * ゲームを始める前にプレイヤーの状態を設定します。 体力と空腹度を最大にして、所持品と装備を保存した後、所持品を削除し鉄の装備一式と鉄のピッケルと鉄の剣を渡します。
   *
   * @param player コマンドを実行したプレイヤー
   */
  private void initPlayerStatus(Player player) {
    player.setHealth(20);
    player.setFoodLevel(20);
    removePotionEffects(player);
    player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, (GAME_TIME + 15) * 20, 0));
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

  /**
   * プレイヤーに設定されている特殊効果を除外します。
   *
   * @param player コマンドを実行したプレイヤー
   */
  private void removePotionEffects(Player player) {
    player.getActivePotionEffects().stream()
        .map(PotionEffect::getType)
        .forEach(player::removePotionEffect);
  }

  /**
   * プレイヤーが壊した鉱石の種類によってスコアを返します。
   *
   * @param type 壊した鉱石の種類
   * @return 壊した鉱石のスコア
   */
  private int getOreScore(Material type) {
    return switch (type) {
      case COAL_ORE -> 5;
      case COPPER_ORE -> 10;
      case IRON_ORE -> 20;
      case GOLD_ORE -> 30;
      case DIAMOND_ORE -> 40;
      default -> 0;
    };
  }
}
