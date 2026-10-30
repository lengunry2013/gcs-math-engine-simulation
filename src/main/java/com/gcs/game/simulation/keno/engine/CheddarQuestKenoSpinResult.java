package com.gcs.game.simulation.keno.engine;

import com.gcs.game.engine.IGameEngine;
import com.gcs.game.engine.keno.model.BaseKenoModel;
import com.gcs.game.engine.keno.vo.KenoGameLogicBean;
import com.gcs.game.engine.keno.vo.KenoResult;
import com.gcs.game.engine.math.model20261021.Model20261021;
import com.gcs.game.exception.InvalidBetException;
import com.gcs.game.exception.InvalidGameStateException;
import com.gcs.game.exception.InvalidPlayerInputException;
import com.gcs.game.simulation.keno.vo.CheddarQuestKenoResultInfo;
import com.gcs.game.simulation.keno.vo.KenoConfigInfo;
import com.gcs.game.simulation.keno.vo.KenoResultInfo;
import com.gcs.game.simulation.util.BaseConstant;
import com.gcs.game.simulation.util.FileWriteUtil;
import com.gcs.game.simulation.util.StringUtil;
import com.gcs.game.simulation.vo.BaseConfigInfo;
import com.gcs.game.utils.GameConstant;
import com.gcs.game.utils.RandomUtil;
import com.gcs.game.vo.BaseGameLogicBean;
import com.gcs.game.vo.PlayerInputInfo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CheddarQuestKenoSpinResult extends KenoEngineResult {

    public static final long[] BET_LEVEL = new long[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10};

    public CheddarQuestKenoSpinResult() {

    }

    public void spinResult(IGameEngine engine, BaseGameLogicBean gameLogicBean, BaseConfigInfo configInfo, BaseKenoModel kenoModel) throws InvalidGameStateException, InvalidBetException, InvalidPlayerInputException {
        KenoConfigInfo kenoConfigInfo = (KenoConfigInfo) configInfo;
        KenoGameLogicBean kenoGameLogicBean = (KenoGameLogicBean) gameLogicBean;
        CheddarQuestKenoResultInfo resultInfo = new CheddarQuestKenoResultInfo();
        long spinCount = 0L;
        long simulationCount = configInfo.getSimulationCount();
        int playTime = configInfo.getPlayTimesPerPlayer();
        long initCredit = configInfo.getInitCredit();
        resultInfo.setDenom(configInfo.getDenom());
        initKenoWinInfo(kenoGameLogicBean, resultInfo, kenoModel);
        KenoResult kenoResult;
        Model20261021 model = null;
        if (kenoModel instanceof Model20261021) {
            model = (Model20261021) kenoModel;
        }
        long totalWon;
        FileWriteUtil.writeFileHeadInfo(configInfo.getOutputFileName(), getCheddarQuestKenoHeadInfo(configInfo, kenoModel, resultInfo));
        for (int i = 0; i < simulationCount; i++) {
            //spin
            spinCount++;
            totalWon = 0L;
            List<List<Integer>> additionsSetsNumbers = getAdditionSetsNumber(model, kenoConfigInfo);
            List<Integer> selectNumbers = getSelectNumbers(kenoModel, kenoConfigInfo, additionsSetsNumbers);
            Map gameLogicMap = new LinkedHashMap();
            gameLogicMap.put("lines", kenoConfigInfo.getLines());
            if (kenoConfigInfo.isRandomBet()) {
                int betIndex = RandomUtil.getRandomInt(BET_LEVEL.length);
                gameLogicMap.put("bet", BET_LEVEL[betIndex]);
            } else {
                gameLogicMap.put("bet", kenoConfigInfo.getBet());
            }
            gameLogicMap.put("denom", configInfo.getDenom());
            gameLogicMap.put("selectNumbers", selectNumbers);
            gameLogicMap.put("additionsSetsNumbers", additionsSetsNumbers);
            kenoGameLogicBean = (KenoGameLogicBean) engine.gameStart(kenoGameLogicBean, gameLogicMap, null, null);
            kenoResult = kenoGameLogicBean.getKenoResult();
            long totalBet = gameLogicBean.getSumBetCredit();
            initCredit -= totalBet;
            int totalMatchCount = 0;
            List<Integer> baseSetsMatchCount = kenoResult.getSetsMatchCount();
            int setIndex = 0;
            for (int matchCount : baseSetsMatchCount) {
                totalMatchCount += matchCount;
                if (matchCount >= 3) {
                    int index = matchCount - 3;
                    resultInfo.getBaseSetABCHit()[setIndex][index]++;
                }
                setIndex++;
            }
            if (totalMatchCount == 0) {
                resultInfo.getBaseMixSetHit()[0]++;
            } else if (totalMatchCount >= 6) {
                int index = totalMatchCount - 5;
                if (index > 5) {
                    index = 5;
                }
                resultInfo.getBaseMixSetHit()[index]++;
            }
            long maxTotalPay = kenoModel.maxTotalPay();
            long winCredit = gameLogicBean.getSumWinCredit();
            int matchCount = kenoResult.getMatchCount();
            int selectIndex = kenoResult.getSelectNumbers().size() - 2;
            resultInfo.getPayTableHit().get(selectIndex).set(matchCount, resultInfo.getPayTableHit().get(selectIndex).get(matchCount) + 1l);
            resultInfo.getPayTableWin().get(selectIndex).set(matchCount, resultInfo.getPayTableWin().get(selectIndex).get(matchCount) + winCredit);
            if (gameLogicBean.getGamePlayStatus() == GameConstant.SLOT_GAME_STATUS_COMPLETE) {
                if (winCredit > 0) {
                    resultInfo.setBaseTotalHit(resultInfo.getBaseTotalHit() + 1);
                    resultInfo.setBaseTotalWin(resultInfo.getBaseTotalWin() + winCredit);
                }
            } else {
                if (winCredit > 0) {
                    resultInfo.setBaseTotalHit(resultInfo.getBaseTotalHit() + 1);
                    resultInfo.setBaseTotalWin(resultInfo.getBaseTotalWin() + winCredit);
                }
                long fsCoinOut = 0L;
                long fsTotalTimes = 0L;
                while (true) {
                    if (kenoGameLogicBean.getGamePlayStatus() == GameConstant.KENO_GAME_STATUS_TRIGGER_FREESPIN) {
                        while (kenoGameLogicBean.getGamePlayStatus() == GameConstant.KENO_GAME_STATUS_TRIGGER_FREESPIN) {
                            PlayerInputInfo playerInput = new PlayerInputInfo();
                            playerInput.setRequestGameStatus(200);
                            kenoGameLogicBean = (KenoGameLogicBean) engine.gameProgress(gameLogicBean, gameLogicMap, playerInput, null, null, null);

                            KenoResult fsKenoResult = ((KenoGameLogicBean) gameLogicBean).getKenoFsResult().get(kenoGameLogicBean.getKenoFsResult().size() - 1);
                            long freespinWon = fsKenoResult.getKenoPay();
                            fsCoinOut += freespinWon;
                            fsTotalTimes++;

                            List<Integer> fsSetsMatchCount = fsKenoResult.getSetsMatchCount();
                            int fsSetIndex = 0;
                            int fsTotalMatchCount = 0;
                            for (int setMatchCount : fsSetsMatchCount) {
                                fsTotalMatchCount += setMatchCount;
                                if (fsSetIndex < 3) {
                                    if (setMatchCount >= 3) {
                                        int index = setMatchCount - 3;
                                        resultInfo.getFsSetABCHit()[fsSetIndex][index]++;
                                    }
                                } else {
                                    if (setMatchCount >= 2) {
                                        int index = setMatchCount - 2;
                                        resultInfo.getFsSetDHit()[index]++;
                                    }
                                }
                                fsSetIndex++;
                            }
                            if (fsTotalMatchCount == 0) {
                                resultInfo.getFsMixSetHit()[0]++;
                            } else if (fsTotalMatchCount >= 9) {
                                int index = fsTotalMatchCount - 8;
                                if (index > 5) {
                                    index = 5;
                                }
                                resultInfo.getFsMixSetHit()[index]++;
                            }
                        }
                        if (fsTotalTimes > 0) {
                            resultInfo.setFsTotalHit(resultInfo.getFsTotalHit() + 1);
                            resultInfo.setFsTotalTimes(resultInfo.getFsTotalTimes() + fsTotalTimes);
                            resultInfo.setFsTotalWin(resultInfo.getFsTotalWin() + fsCoinOut);
                            //大于$800的话奖金只能是$800,所以fsTotalWin可能少于实际值
                            long fsTotalWin = 0l;
                            if (maxTotalPay > 0 && kenoGameLogicBean.getSumWinCredit() >= maxTotalPay) {
                                fsTotalWin = kenoGameLogicBean.getSumWinCredit() - kenoResult.getKenoPay();
                                resultInfo.setFsActualTotalWin(resultInfo.getFsActualTotalWin() + fsTotalWin);
                            } else {
                                resultInfo.setFsActualTotalWin(resultInfo.getFsActualTotalWin() + fsCoinOut);
                            }
                        }
                    } else if (kenoGameLogicBean.getGamePlayStatus() == GameConstant.GAME_STATUS_COMPLETE) {
                        break;
                    }
                }
            }
            totalWon += kenoGameLogicBean.getSumWinCredit();
            initCredit += totalWon;
            setBaseCommInfo(spinCount, initCredit, totalWon, kenoGameLogicBean, resultInfo);
            if (spinCount > 0 && spinCount % playTime == 0) {
                outResultInfo(kenoConfigInfo, resultInfo);
            }

        }
    }

    private String getCheddarQuestKenoHeadInfo(BaseConfigInfo configInfo, BaseKenoModel kenoModel, CheddarQuestKenoResultInfo resultInfo) {
        StringBuilder strbHeader = new StringBuilder();
        strbHeader.append("Num of Spin").append(BaseConstant.TAB_STR);
        strbHeader.append("Left Credit").append(BaseConstant.TAB_STR);
        strbHeader.append("lines").append(BaseConstant.TAB_STR);
        strbHeader.append("bet").append(BaseConstant.TAB_STR);
        strbHeader.append("Total Bet").append(BaseConstant.TAB_STR);
        strbHeader.append("Denom").append(BaseConstant.TAB_STR);
        strbHeader.append("Total Amount").append(BaseConstant.TAB_STR);
        strbHeader.append("Total Hit").append(BaseConstant.TAB_STR);
        strbHeader.append("TotalCoinIn").append(BaseConstant.TAB_STR);
        strbHeader.append("TotalCoinOut").append(BaseConstant.TAB_STR);
        strbHeader.append("Hit Rate").append(BaseConstant.TAB_STR);
        strbHeader.append("Payback").append(BaseConstant.TAB_STR);
        strbHeader.append("BaseTotalHit").append(BaseConstant.TAB_STR);
        strbHeader.append("BaseTotalWin").append(BaseConstant.TAB_STR);
        strbHeader.append("Fs Total Hit").append(BaseConstant.TAB_STR);
        strbHeader.append("Fs Total Times").append(BaseConstant.TAB_STR);
        //strbHeader.append("Fs Actual Total Win").append(BaseConstant.TAB_STR);
        strbHeader.append("Fs Total Win").append(BaseConstant.TAB_STR);
        for (int i = 0; i < resultInfo.getBaseSetABCHit().length; i++) {
            for (int j = 0; j < resultInfo.getBaseSetABCHit()[i].length; j++) {
                strbHeader.append("Base Set").append(getSetInfo(i)).append(" Count").append(3 + j).append(" Hit").append(BaseConstant.TAB_STR);
            }
        }
        for (int i = 0; i < resultInfo.getBaseMixSetHit().length; i++) {
            if (i == 0) {
                strbHeader.append("Base Mix Set Count0 Hit").append(BaseConstant.TAB_STR);
            } else {
                strbHeader.append("Base Mix Set Count").append(i + 5).append(" Hit").append(BaseConstant.TAB_STR);
            }
        }
        for (int i = 0; i < resultInfo.getFsSetABCHit().length; i++) {
            for (int j = 0; j < resultInfo.getFsSetABCHit()[i].length; j++) {
                strbHeader.append("Fs Set").append(getSetInfo(i)).append(" Count").append(3 + j).append(" Hit").append(BaseConstant.TAB_STR);
            }
        }
        for (int i = 0; i < resultInfo.getFsMixSetHit().length; i++) {
            if (i == 0) {
                strbHeader.append("Fs Mix Set Count0 Hit").append(BaseConstant.TAB_STR);
            } else {
                strbHeader.append("Fs Mix Set Count").append(i + 8).append(" Hit").append(BaseConstant.TAB_STR);
            }
        }
        for (int i = 0; i < resultInfo.getFsSetDHit().length; i++) {
            strbHeader.append("Fs SetD Count").append(i + 2).append(" Hit").append(BaseConstant.TAB_STR);
        }
        for (int i = 0; i < resultInfo.getPayTableHit().size(); i++) {
            List<Long> payHit = resultInfo.getPayTableHit().get(i);
            for (int j = 0; j < payHit.size(); j++) {
                strbHeader.append("Pick").append(i + 2).append(" Match").append(j).append(" Hit").append(BaseConstant.TAB_STR);
            }
        }
        for (int i = 0; i < resultInfo.getPayTableWin().size(); i++) {
            List<Long> payWin = resultInfo.getPayTableWin().get(i);
            for (int j = 0; j < payWin.size(); j++) {
                strbHeader.append("Pick").append(i + 2).append(" Match").append(j).append(" Win").append(BaseConstant.TAB_STR);
            }
        }
        return strbHeader.toString();
    }

    private String getSetInfo(int index) {
        String str = "";
        switch (index) {
            case 0:
                str = "A";
                break;
            case 1:
                str = "B";
                break;
            case 2:
                str = "C";
                break;
            default:
                str = "A";
                break;
        }
        return str;
    }

    private List<List<Integer>> getAdditionSetsNumber(Model20261021 model, KenoConfigInfo kenoConfigInfo) {
        int[] allNumbers = model.getAllRandomDigits();
        List<Integer> leftNumbers = com.gcs.game.utils.StringUtil.IntegerArrayToList(allNumbers);
        List<Integer> setANumbers = model.getExtraDrawNumbers(leftNumbers, model.baseSetNumbersCount());
        List<Integer> setBNumbers = model.getExtraDrawNumbers(leftNumbers, model.baseSetNumbersCount());
        List<Integer> setCNumbers = model.getExtraDrawNumbers(leftNumbers, model.baseSetNumbersCount());
        List<List<Integer>> additionSetsNumbers = new ArrayList<>();
        additionSetsNumbers.add(setANumbers);
        additionSetsNumbers.add(setBNumbers);
        additionSetsNumbers.add(setCNumbers);
        return additionSetsNumbers;
    }

    private List<Integer> getSelectNumbers(BaseKenoModel kenoModel, KenoConfigInfo kenoConfigInfo, List<List<Integer>> additionsSetsNumbers) {
        int[] selectCounts = kenoConfigInfo.getPicks();
        int countIndex = RandomUtil.getRandomInt(selectCounts.length);
        int count = selectCounts[countIndex];
        int[] allNumbers = kenoModel.getAllRandomDigits();
        List<Integer> leftNumbers = com.gcs.game.utils.StringUtil.IntegerArrayToList(allNumbers);
        for (List<Integer> additionNumbers : additionsSetsNumbers) {
            leftNumbers.removeAll(additionNumbers);
        }
        return kenoModel.getRandomNumbers(StringUtil.changeListToIntegerArray(leftNumbers), count);
    }

    protected void outResultInfo(KenoConfigInfo kenoConfigInfo, CheddarQuestKenoResultInfo resultInfo) {
        StringBuilder strContent = new StringBuilder();
        strContent.append(resultInfo.getSpinCount())
                .append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getLeftCredit())
                .append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getLines()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getBet())
                .append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getTotalBet()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getDenom()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getTotalAmount())
                .append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getTotalHit())
                .append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getTotalCoinIn())
                .append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getTotalCoinOut())
                .append(BaseConstant.TAB_STR);
        double hitRate = resultInfo.getTotalHit() * 1.0
                / resultInfo.getSpinCount();
        strContent.append(hitRate).append(BaseConstant.TAB_STR);
        double payBack = resultInfo.getTotalCoinOut() * 1.0
                / resultInfo.getTotalCoinIn();
        strContent.append(payBack).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getBaseTotalHit()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getBaseTotalWin()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getFsTotalHit()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getFsTotalTimes()).append(BaseConstant.TAB_STR);
        strContent.append(resultInfo.getFsTotalWin()).append(BaseConstant.TAB_STR);
        for (long[] setABCHit : resultInfo.getBaseSetABCHit()) {
            for (long setHit : setABCHit) {
                strContent.append(setHit).append(BaseConstant.TAB_STR);
            }
        }
        for (long baseHit : resultInfo.getBaseMixSetHit()) {
            strContent.append(baseHit).append(BaseConstant.TAB_STR);
        }
        for (long[] setABCHit : resultInfo.getFsSetABCHit()) {
            for (long setHit : setABCHit) {
                strContent.append(setHit).append(BaseConstant.TAB_STR);
            }
        }
        for (long fsHit : resultInfo.getFsMixSetHit()) {
            strContent.append(fsHit).append(BaseConstant.TAB_STR);
        }
        for (long fsSetDHit : resultInfo.getFsSetDHit()) {
            strContent.append(fsSetDHit).append(BaseConstant.TAB_STR);
        }
        resultInfo.getPayTableHit().forEach(payTableHit ->
                payTableHit.forEach(payHit -> strContent.append(payHit).append(BaseConstant.TAB_STR)));
        resultInfo.getPayTableWin().forEach(payTableWin ->
                payTableWin.forEach(payWin -> strContent.append(payWin).append(BaseConstant.TAB_STR)));
        FileWriteUtil.outputPrint(strContent.toString(), kenoConfigInfo.getOutputFileName(), kenoConfigInfo, 0);
    }

    private void initKenoWinInfo(KenoGameLogicBean kenoGameLogicBean, KenoResultInfo resultInfo, BaseKenoModel kenoModel) {

        List<List<Long>> payTableHit = new ArrayList<>();
        List<List<Long>> payTableWin = new ArrayList<>();
        long[][] payTable = kenoModel.getPayTable(kenoGameLogicBean);
        for (int i = 0; i < payTable.length; i++) {
            List<Long> tempHitList = new ArrayList<>();
            List<Long> tempWinList = new ArrayList<>();
            for (int j = 0; j < payTable[i].length; j++) {
                tempHitList.add(0L);
                tempWinList.add(0L);
            }
            payTableHit.add(tempHitList);
            payTableWin.add(tempWinList);
        }
        resultInfo.setPayTableHit(payTableHit);
        resultInfo.setPayTableWin(payTableWin);
    }
}
