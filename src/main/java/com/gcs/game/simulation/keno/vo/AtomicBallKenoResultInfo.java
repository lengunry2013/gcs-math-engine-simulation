package com.gcs.game.simulation.keno.vo;

import lombok.Data;

@Data
public class AtomicBallKenoResultInfo extends KenoResultInfo {
    private long hitLastBall = 0L;
    private long noWinLastBallHit = 0L;
    private long win4xLastBallHit = 0L;
    private long[] lastBallHit = new long[2];
    private long[] lastBallWin = new long[2];
}
