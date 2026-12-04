package com.gcs.game.simulation.keno.vo;

import lombok.Data;

@Data
public class GoldenCloverKenoResultInfo extends KenoResultInfo {
    private long[] baseWinMulHit = new long[5];
    private long[] baseWinFsHit = new long[6];

    private long[] fsWinMulHit = new long[5];
    private long[] fsWinFsHit = new long[7];
    private long rainBowHit = 0L;
}
