package com.gcs.game.simulation.keno.vo;

import lombok.Data;

@Data
public class MonkeyPartyKenoResultInfo extends KenoResultInfo {
    private long[] baseWinMulHit = new long[5];
}
