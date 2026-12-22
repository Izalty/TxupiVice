package com.txupivice.game;

public class BattleState {
    public final Fighter player;
    public final Fighter enemy;
    public final boolean isFriend;
    public int round = 0;
    public boolean finished = false;
    public boolean playerWon = false;
    // último asalto
    public Move lastPlayerMove;
    public Move lastEnemyMove;
    public int lastDmgToEnemy;
    public int lastDmgToPlayer;
    public String lastText;

    public BattleState(Fighter player, Fighter enemy, boolean isFriend) {
        this.player = player;
        this.enemy = enemy;
        this.isFriend = isFriend;
    }
}
