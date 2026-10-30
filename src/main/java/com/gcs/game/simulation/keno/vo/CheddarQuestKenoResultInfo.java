package com.gcs.game.simulation.keno.vo;

import lombok.Data;

@Data
public class CheddarQuestKenoResultInfo extends KenoResultInfo {
    private long[][] baseSetABCHit = new long[3][2];
    private long[] baseMixSetHit = new long[6];
    private long[][] fsSetABCHit = new long[3][2];
    private long[] fsMixSetHit = new long[6];
    private long[] fsSetDHit = new long[2];
}
