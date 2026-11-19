package com.gcs.game.simulation.slot.vo;

import com.gcs.game.simulation.slot.common.vo.BaseResultInfo;
import lombok.Data;

@Data
public class KingsOfCash2ResultInfo extends BaseResultInfo {

    private long Sc1Hit = 0L;
    private long Sc1EntryWin = 0L;
    private long[] basePrizeHit = new long[17];
    private long[] basePrizeWin = new long[17];
    private long grandHit = 0L;

    private long fsTriggerBonusHit = 0L;
    private long fsTriggerBonusWin = 0L;
    private long normalFsWin = 0L;
    private long fsSc1Hit = 0L;
    private long fsSc1EntryWin = 0L;

}
