package com.gcs.game.simulation.slot.engine;

import cn.hutool.core.util.ObjectUtil;
import com.gcs.game.engine.IGameEngine;
import com.gcs.game.engine.math.model20261109.Model20261109SpinResult;
import com.gcs.game.engine.slots.model.BaseSlotModel;
import com.gcs.game.engine.slots.vo.SlotGameLogicBean;
import com.gcs.game.exception.InvalidGameStateException;
import com.gcs.game.simulation.slot.vo.KingsOfCash2ResultInfo;
import com.gcs.game.simulation.slot.vo.SlotConfigInfo;
import com.gcs.game.simulation.util.BaseConstant;
import com.gcs.game.simulation.util.FileWriteUtil;
import com.gcs.game.simulation.util.StringUtil;
import com.gcs.game.simulation.vo.BaseConfigInfo;
import com.gcs.game.testengine.math.model20261109.Model20261109Test;
import com.gcs.game.utils.GameConstant;
import com.gcs.game.vo.BaseGameLogicBean;
import com.gcs.game.vo.PlayerInputInfo;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kings Of Cash2 spin result
 *
 * @author Jiangqx
 * @create 2026-11-09-8:02
 **/
@Slf4j
public class KingsOfCash2SpinResult extends LittleDragonBunsSpinResult {

    public KingsOfCash2SpinResult() {

    }

    public void cycleSpinForKingsOfCash2(IGameEngine engine, BaseGameLogicBean baseGameLogicBean, BaseConfigInfo configInfo, BaseSlotModel model) {
        try {
            long spinCount = 0L;
            long simulationCount = configInfo.getSimulationCount();
            int playTime = configInfo.getPlayTimesPerPlayer();
            long initCredit = configInfo.getInitCredit();
            SlotConfigInfo slotConfigInfo = (SlotConfigInfo) configInfo;
            KingsOfCash2ResultInfo resultInfo = new KingsOfCash2ResultInfo();
            initFsResultInfo(slotConfigInfo);

            long totalWon = 0L;
            SlotGameLogicBean gameSessionBean = (SlotGameLogicBean) baseGameLogicBean;
            Model20261109Test mathModel = (Model20261109Test) model;
            initFsSymbolInfo(mathModel, resultInfo);
            GameEngineCompute.initPayTableHit(mathModel.getPayTable(), resultInfo);

            for (int i = 0; i < simulationCount; i++) {
                spinCount++;
                totalWon = 0;
                Map gameLogicMap = new LinkedHashMap();
                gameLogicMap.put("lines", slotConfigInfo.getLines());
                gameLogicMap.put("bet", slotConfigInfo.getBet());
                gameLogicMap.put("denom", slotConfigInfo.getDenom());

                long totalBet = gameSessionBean.getSumBetCredit();
                initCredit -= totalBet;

                gameSessionBean = (SlotGameLogicBean) engine.gameStart(gameSessionBean, gameLogicMap, null, null);
                Model20261109SpinResult spinResult = (Model20261109SpinResult) gameSessionBean.getSlotSpinResult();
                long winCredit = gameSessionBean.getSumWinCredit();
                totalWon += winCredit;
                GameEngineCompute.computePayTableHit(gameSessionBean, gameSessionBean.getSlotSpinResult(), resultInfo, getScatterSymbol());
                computeSc1Win(resultInfo, spinResult, true);
                long linkBonusWin = computeSc2Info(resultInfo, spinResult, totalBet, true);
                long baseWin = winCredit - linkBonusWin;
                if (winCredit > resultInfo.getBaseGameTopAward()) {
                    resultInfo.setBaseGameTopAward(winCredit);
                    resultInfo.setBaseTopAwardReelStop(StringUtil.IntegerArrayToStr(gameSessionBean.getSlotSpinResult().getSlotReelStopPosition(), " "));
                    resultInfo.setBaseTopAwardType("Base");
                }

                if (gameSessionBean.getGamePlayStatus() == GameConstant.SLOT_GAME_STATUS_COMPLETE) {
                    if (baseWin > 0) {
                        resultInfo.setBaseGameHit(resultInfo.getBaseGameHit() + 1);
                        resultInfo.setBaseGameTotalWin(
                                resultInfo.getBaseGameTotalWin() + baseWin);
                    }
                } else {
                    if (baseWin > 0) {
                        resultInfo.setBaseGameHit(resultInfo.getBaseGameHit() + 1);
                        resultInfo.setBaseGameTotalWin(
                                resultInfo.getBaseGameTotalWin() + baseWin);
                    }
                    long fsCoinOut = 0L;
                    long fsTotalTimes = 0L;
                    //start freespin or bonus
                    while (true) {
                        if (gameSessionBean.getGamePlayStatus() == GameConstant.SLOT_GAME_STATUS_TRIGGER_FREESPIN) {
                            while (gameSessionBean.getGamePlayStatus() == GameConstant.SLOT_GAME_STATUS_TRIGGER_FREESPIN) {
                                PlayerInputInfo playerInput = new PlayerInputInfo();
                                playerInput.setRequestGameStatus(200);
                                gameSessionBean = (SlotGameLogicBean) engine.gameProgress(gameSessionBean, gameLogicMap, playerInput, null, null, null);

                                long freespinWon = 0L;
                                Model20261109SpinResult fsSpinResult = (Model20261109SpinResult) gameSessionBean.getSlotFsSpinResults().get(gameSessionBean.getSlotFsSpinResults().size() - 1);
                                freespinWon = fsSpinResult.getSlotPay();
                                totalWon += freespinWon;
                                fsCoinOut += freespinWon;
                                fsTotalTimes++;
                                long fsLinkBonusWin = computeSc2Info(resultInfo, fsSpinResult, totalBet, false);
                                computeSc1Win(resultInfo, fsSpinResult, false);
                                long normalWin = freespinWon - fsLinkBonusWin;
                                resultInfo.setNormalFsWin(resultInfo.getNormalFsWin() + normalWin);

                                GameEngineCompute.addFreeSpinSymbolDetailInfo(fsSpinResult,
                                        resultInfo);
                                if (freespinWon > resultInfo.getFreespinTopAward()) {
                                    resultInfo.setFreespinTopAward(freespinWon);
                                    resultInfo.setFsTopAwardReelStop(StringUtil.IntegerArrayToStr(fsSpinResult.getSlotReelStopPosition(), " "));
                                    resultInfo.setFsTopAwardType("Fs");
                                }
                            }

                            //end freespin
                            if (fsTotalTimes > 0) {
                                resultInfo.setFreespinTotalTimes(resultInfo.getFreespinTotalTimes()
                                        + fsTotalTimes);
                                resultInfo.setFreespinTotalHit(
                                        resultInfo.getFreespinTotalHit() + 1);
                                resultInfo.setFreespinTotalWin(
                                        resultInfo.getFreespinTotalWin()
                                                + fsCoinOut);
                            }
                        } else if (gameSessionBean.getGamePlayStatus() == GameConstant.SLOT_GAME_STATUS_COMPLETE) {
                            break;
                        }

                    }

                }

                initCredit += totalWon;
                setBaseCommInfo(spinCount, initCredit, totalWon, gameSessionBean, resultInfo);
                if (spinCount > 0 && spinCount % playTime == 0) {
                    outResultInfo(slotConfigInfo, resultInfo);
                    outFsSymbolResultInfo(slotConfigInfo, resultInfo);
                }
            }
        } catch (InvalidGameStateException e) {
            log.error("engine gameStart", e);
            System.out.println("game spin error" + e.getMessage());
            System.out.println(e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("simulation error" + e.getMessage());
            log.error("cycleSpinForKingsOfCash2 run exception", e);
        }

    }

    private long computeSc2Info(KingsOfCash2ResultInfo resultInfo, Model20261109SpinResult spinResult, long totalBet, boolean isSlot) {
        try {
            int[] hitSymbols = spinResult.getHitSlotSymbols();
            int[] hitCounts = spinResult.getHitSlotSymbolCount();
            long[] hitPays = spinResult.getHitSlotPays();
            long linkBonusWin = 0;
            if (hitSymbols != null) {
                for (int i = 0; i < hitSymbols.length; i++) {
                    if (hitSymbols[i] == Model20261109Test.SC2_SYMBOL && hitCounts[i] >= Model20261109Test.TRIGGER_SC) {
                        if (isSlot) {
                            List<int[]> linkRandomIndexs = spinResult.getLinkBonusPaysType();
                            List<long[]> linkBonusPays = spinResult.getLinkBonusPays();
                            if (linkBonusPays.size() != linkRandomIndexs.size()) {
                                System.out.println("SIZE MISMATCH: pays=" + linkBonusPays.size() + ", types=" + linkRandomIndexs.size());
                            }
                            if (ObjectUtil.isNotEmpty(linkBonusPays)) {
                                for (int k = 0; k < linkBonusPays.size(); k++) {
                                    long[] linkBonusPay = linkBonusPays.get(k);
                                    int[] linkBonusTypes = linkRandomIndexs.get(k);
                                    if (linkBonusPay.length != linkBonusTypes.length) {
                                        System.out.println("LEN MISMATCH k=" + k + ", pay=" + linkBonusPay.length + ", type=" + linkBonusTypes.length);
                                    }
                                    int index = 0;
                                    for (int type : linkBonusTypes) {
                                        if (type >= 0) {
                                            if (type > 20) {
                                                type -= 10;
                                            }
                                            resultInfo.getBasePrizeHit()[type]++;
                                            resultInfo.getBasePrizeWin()[type] += linkBonusPay[index] * totalBet;
                                        }
                                        index++;
                                    }
                                }
                            }
                            if (spinResult.isFullBalls()) {
                                resultInfo.setGrandHit(resultInfo.getGrandHit() + 1);
                            }
                            //link bonus win
                            resultInfo.setBonusTotalHit(resultInfo.getBonusTotalHit() + 1);
                            resultInfo.setBonusTotalWin(resultInfo.getBonusTotalWin() + hitPays[i]);
                        } else {
                            resultInfo.setFsTriggerBonusHit(resultInfo.getFsTriggerBonusHit() + 1);
                            resultInfo.setFsTriggerBonusWin(resultInfo.getFsTriggerBonusWin() + hitPays[i]);
                        }
                        linkBonusWin = hitPays[i];
                        break;
                    }
                }
            }
            return linkBonusWin;
        } catch (Exception e) {
            System.out.println("computeSc2Info run exception");
            return 0;
        }

    }

    private void computeSc1Win(KingsOfCash2ResultInfo resultInfo, Model20261109SpinResult spinResult, boolean isSlot) {
        int[] hitSymbols = spinResult.getHitSlotSymbols();
        long[] hitPays = spinResult.getHitSlotPays();
        if (hitSymbols != null) {
            for (int i = 0; i < hitSymbols.length; i++) {
                if (hitSymbols[i] == Model20261109Test.SC1_SYMBOL) {
                    if (isSlot) {
                        resultInfo.setSc1Hit(resultInfo.getSc1Hit() + 1);
                        resultInfo.setSc1EntryWin(resultInfo.getSc1EntryWin() + hitPays[i]);
                    } else {
                        resultInfo.setFsSc1Hit(resultInfo.getFsSc1Hit() + 1);
                        resultInfo.setFsSc1EntryWin(resultInfo.getFsSc1EntryWin() + hitPays[i]);
                    }
                    break;
                }
            }
        }
    }

    protected int[] getScatterSymbol() {
        return new int[]{11, 12};
    }

    protected void outResultInfo(SlotConfigInfo configInfo,
                                 KingsOfCash2ResultInfo resultInfo) {

        if (resultInfo.getSpinCount() == configInfo.getPlayTimesPerPlayer()) {
            StringBuilder strbHeader = new StringBuilder();
            strbHeader.append(StringUtil.getCommonHeaderInfo(resultInfo));
            strbHeader.append(StringUtil.getBonusHeaderInfo(resultInfo));
            strbHeader.append("Base SC1 Hit").append(BaseConstant.TAB_STR);
            strbHeader.append("Base SC1 Entry Win").append(BaseConstant.TAB_STR);
            for (int i = 0; i < resultInfo.getBasePrizeHit().length; i++) {
                strbHeader.append("Base SC2 Prize").append(i + 1).append(" Hit").append(BaseConstant.TAB_STR);
            }
            for (int i = 0; i < resultInfo.getBasePrizeWin().length; i++) {
                strbHeader.append("Base SC2 Prize").append(i + 1).append(" Win").append(BaseConstant.TAB_STR);
            }
            strbHeader.append("Base Grant Hit").append(BaseConstant.TAB_STR);
            strbHeader.append("Fs Trigger Link Hit").append(BaseConstant.TAB_STR);
            strbHeader.append("Fs Trigger Link Win").append(BaseConstant.TAB_STR);
            strbHeader.append("Fs Normal Win").append(BaseConstant.TAB_STR);
            strbHeader.append("Fs SC1 Hit").append(BaseConstant.TAB_STR);
            strbHeader.append("Fs SC1 Entry Win").append(BaseConstant.TAB_STR);
            strbHeader.append(StringUtil.getPayTableHeaderInfo(resultInfo));
            FileWriteUtil.writeFileHeadInfo(configInfo.getOutputFileName(), strbHeader.toString());
        }
        StringBuilder strContent = new StringBuilder();
        strContent.append(StringUtil.getBaseResultInfo(resultInfo));
        strContent.append(StringUtil.getBonusResultInfo(resultInfo));
        strContent.append(resultInfo.getSc1Hit()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getSc1EntryWin()).append(BaseConstant.TAB_STR);
        for (long prizeHit : resultInfo.getBasePrizeHit()) {
            strContent.append(prizeHit).append(BaseConstant.TAB_STR);
        }
        for (long prizeWin : resultInfo.getBasePrizeWin()) {
            strContent.append(prizeWin).append(BaseConstant.TAB_STR);
        }
        strContent.append(resultInfo.getGrandHit()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getFsTriggerBonusHit()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getFsTriggerBonusWin()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getNormalFsWin()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getFsSc1Hit()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getFsSc1EntryWin()).append(BaseConstant.TAB_STR);
        strContent.append(StringUtil.getPayTableHit(resultInfo));
        FileWriteUtil.outputPrint(strContent.toString(), configInfo.getOutputFileName(), configInfo, 0);
    }

}
