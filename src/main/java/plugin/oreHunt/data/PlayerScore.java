package plugin.oreHunt.data;

import lombok.Getter;
import lombok.Setter;

/**
 * OreHuntのゲームを実行する際のスコア情報を扱うオブジェクト。 プレイヤー名、合計点数,ゲーム時間の情報を持つ。
 */
@Getter
@Setter
public class PlayerScore {

  private String playerName;
  private int score;
  private int gameTime;

  public PlayerScore(String playerName) {
    this.playerName = playerName;
  }
}
