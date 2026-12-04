package br.uemg.passos.farois;

import static org.junit.Assert.*;

import org.junit.Test;

public class GameTest {
  @Test
  public void allSixMapsCanBeCrossedUsingOnlyPlayerInputs() {
    int score = 0, lives = 3;
    for (int level = 0; level < Stage.ALL.length; level++) {
      Game g = new Game(level, score, level==Stage.BONUS?3:lives);
      boolean crossingTrap = false;
      for (int tick = 0; tick < 16000 && g.status == Game.RUN; tick++) {
        Stage s = g.stage;
        if(g.swimming() && g.y>=309 && g.velocityY>=0)g.jump();
        if (g.grounded) crossingTrap = false;
        if (g.grounded && g.x < g.trapX() && g.trapX() - g.x < 50) {
          g.jump();
          crossingTrap = true;
        }
        if (g.grounded) {
          for (int i = 0; i < s.left.length - 1; i++) {
            float distance = s.left[i] + s.width[i] - g.x;
            if (distance >= 0 && distance < 7) {
              g.jump();
              break;
            }
          }
        }
        for (int i = 0; i < g.enemyX.length; i++) {
          float ahead = g.enemyX[i] - g.x;
          if (!g.dead[i] && ahead >= -5 && ahead < 68 && Math.abs(g.y - g.enemyY[i]) < 85) g.echo();
        }
        int direction=crossingTrap && g.x > g.trapX() + 32 ? 0 : 1;
        if(g.fighting() && g.x>=g.bossX()-110){
          direction=0;
          if(g.vulnerable())g.echo();
          float distance=g.waveX()-g.x;
          if(g.grounded && g.cycle()>1 && distance>0 && distance<67)g.jump();
        }
        g.step(direction);
      }
      assertEquals("Travessia de " + g.stage.name, Game.CLEAR, g.status);
      assertTrue(g.checkpoint);
      assertTrue(g.score >= score + 150);
      score = g.score;
      lives = g.lives;
    }
  }

  @Test public void strokeClimbAndDrop(){
    Game g=new Game(2,0,3);Stage s=g.stage;
    g.x=s.waterStart()+90;g.y=357;g.grounded=false;g.jump();g.step(1);
    assertTrue(g.y<357 && g.velocityY<0);
    g.x=s.trunk();g.y=s.top[s.grove];g.jump();
    for(int i=0;i<180;i++)g.step(0);
    assertEquals(s.canopy(),g.y,.1);assertTrue(g.coins[s.grove]);
    g.jump();for(int i=0;i<150;i++)g.step(0);
    assertEquals(s.top[s.grove],g.y,.1);
  }

  @Test public void guardianRequiresThreeSeparateOpenings(){
    Game g=new Game(Stage.BONUS,0,3);
    g.x=g.bossX()-90;g.y=g.stage.top[g.stage.grove+1];
    g.echo();assertEquals(3,g.bossLife);
    for(int i=0;i<3;i++){g.bossTime=2.7f;g.echoCooldown=0;g.struck=false;g.echo();
      g.echoCooldown=0;g.echo();assertEquals(2-i,g.bossLife);}
    g.x=g.stage.goal;g.step(0);assertEquals(Game.CLEAR,g.status);
  }
  @Test
  public void trapConsumesOneLifeAndBirdAndFrogLeaveGround() {
    Game g = new Game(3, 0, 3);
    g.shield = 0;
    g.x = g.trapX();
    g.step(0);
    assertEquals(2, g.lives);
    Game gull = new Game(1, 0, 3);
    assertTrue(gull.enemyY[0] < gull.stage.top[gull.stage.guards[0]]);
    Game frog = new Game(2, 0, 3);
    frog.time = .5f;
    frog.moveGuards(Game.DT);
    assertTrue(frog.enemyY[0] < frog.stage.top[frog.stage.guards[0]]);
  }

  @Test
  public void coinOnlyScoresOnceAcrossRespawns() {
    Game g = new Game(0, 0, 3);
    g.x = g.coinX(0);
    g.step(0);
    assertEquals(25, g.score);
    g.damage();
    g.x = g.coinX(0);
    g.step(0);
    assertEquals(25, g.score);
  }

  @Test
  public void fallingReturnsToFlagAndUsesLastLife() {
    Game g = new Game(2, 100, 2);
    g.x = g.stage.left[g.stage.checkpoint] + 35;
    g.y = g.stage.top[g.stage.checkpoint];
    g.step(0);
    assertTrue(g.checkpoint);
    g.y = 430;
    g.step(0);
    assertEquals(1, g.lives);
    assertEquals(g.stage.left[g.stage.checkpoint] + 28, g.x, .01);
    g.y = 430;
    g.step(0);
    assertEquals(Game.OVER, g.status);
    int score = g.score;
    g.step(1);
    assertEquals(score, g.score);
  }

  @Test
  public void echoHasRangeAndCooldown() {
    Game g = new Game(4, 0, 3);
    g.x = g.enemyX[0];
    g.y = g.stage.top[g.stage.guards[0]];
    g.echo();
    assertTrue(g.stun[0] > 0);
    assertEquals(0, g.stun[g.stun.length - 1], 0);
    g.stun[0] = 0;
    g.echo();
    assertEquals(0, g.stun[0], 0);
  }

  @Test
  public void stompDefeatsGuardAndBounces() {
    Game g = new Game(1, 0, 3);
    g.x = g.enemyX[0];
    g.y = g.enemyY[0] - 20;
    g.coins[g.stage.guards[0]] = true;
    g.grounded = false;
    g.velocityY = 300;
    g.step(0);
    assertTrue(g.dead[0]);
    assertEquals(50, g.score);
    assertTrue(g.velocityY < 0);
  }
}
