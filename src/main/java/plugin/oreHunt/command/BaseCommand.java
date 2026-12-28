package plugin.oreHunt.command;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

/**
 * コマンドを実行して動かすプラグインの基底クラスです。
 * 実行者がプレイヤーの場合はゲーム中かどうかを判定し、ゲーム中でなければ処理を実行します。
 */
@Getter
@Setter

public abstract class BaseCommand implements CommandExecutor {

  private boolean playing = false;

  @Override
  public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
    if (sender instanceof Player player) {
      if (isPlaying()) {
        player.sendMessage("すでにゲーム中です");
        return true;
      }
      return onExecutePlayerCommand(player);
    } else {
      return onExecuteNPCCommand(sender);
    }
  }

  /**
   * コマンド実行者がプレイヤーだった場合に処理を実行します。
   *
   * @param player コマンドを実行したプレイヤー
   * @return 処理の実行有無
   */
  public abstract boolean onExecutePlayerCommand(Player player);

  /**
   * コマンド実行者がプレイヤー以外だった場合に処理を実行します。
   *
   * @param sender コマンドを実行
   * @return 処理の実行有無
   */
  public abstract boolean onExecuteNPCCommand(@NonNull CommandSender sender);
}