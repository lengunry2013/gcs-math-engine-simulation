package com.gcs.game.testengine;

import com.gcs.game.engine.GameModelFactory;
import com.gcs.game.engine.blackJack.model.BaseBlackJackModel;
import com.gcs.game.engine.keno.model.BaseKenoModel;
import com.gcs.game.engine.math.model20260104.Model20260104;
import com.gcs.game.engine.math.model20260508.Model20260508;
import com.gcs.game.engine.math.model20260530.Model20260530Bonus;
import com.gcs.game.engine.poker.bonus.PokerBonus;
import com.gcs.game.engine.poker.model.BasePokerModel;
import com.gcs.game.engine.slots.bonus.BaseBonus;
import com.gcs.game.engine.slots.model.BaseSlotModel;
import com.gcs.game.testengine.math.model1010802.Model1010802Test;
import com.gcs.game.testengine.math.model1260130.Model1260130BonusTest;
import com.gcs.game.testengine.math.model1260130.Model1260130Test;
import com.gcs.game.testengine.math.model20260103.Model20260103Test;
import com.gcs.game.testengine.math.model20260201.Model20260201BonusTest;
import com.gcs.game.testengine.math.model20260201.Model20260201FSBonusTest;
import com.gcs.game.testengine.math.model20260201.Model20260201Test;
import com.gcs.game.testengine.math.model20260507.Model20260507Test;
import com.gcs.game.testengine.math.model20260520.Model20260520Test;
import com.gcs.game.testengine.math.model20260530.Model20260530Test;
import com.gcs.game.testengine.math.model20260531.Model20260531Test;
import com.gcs.game.testengine.math.model20260618.Model20260618Test;
import com.gcs.game.testengine.math.model20260625.Model20260625BonusTest;
import com.gcs.game.testengine.math.model20260625.Model20260625Test;
import com.gcs.game.testengine.math.model20260701.Model20260701Test;
import com.gcs.game.testengine.math.model20260715.Model20260715Test;
import com.gcs.game.testengine.math.model20260804.Model20260804Test;
import com.gcs.game.testengine.math.model20260825.Model20260825BonusTest;
import com.gcs.game.testengine.math.model20260825.Model20260825Test;
import com.gcs.game.testengine.math.model20260903.Model20260903Test;
import com.gcs.game.testengine.math.model20260923.Model20260923Test;
import com.gcs.game.testengine.math.model20261007.Model20261007Test;
import com.gcs.game.testengine.math.model20261021.Model20261021Test;
import com.gcs.game.testengine.math.model20261109.Model20261109Test;
import com.gcs.game.testengine.math.model20261124.Model20261124Test;
import com.gcs.game.testengine.math.model20261208.Model20261208Test;
import com.gcs.game.testengine.math.model5070530.Model5070530Test;
import com.gcs.game.testengine.math.model6060630.Model6060630BonusTest;
import com.gcs.game.testengine.math.model6060630.Model6060630Test;
import com.gcs.game.testengine.math.model6080630.Model6080630BonusTest;
import com.gcs.game.testengine.math.model6080630.Model6080630Test;
import com.gcs.game.testengine.math.model8140802.Model8140802Test;
import com.gcs.game.testengine.math.modelGCBJ00101.ModelGCBJ00101Test;
import com.gcs.game.testengine.math.modelGCBJ00102.ModelGCBJ00102Test;

public class GameModelFactoryTest extends GameModelFactory {
    public BaseBlackJackModel getBlackJackModel(String mathModel) {
        BaseBlackJackModel model = null;
        switch (mathModel) {
            case "GCBJ00101":
                model = new ModelGCBJ00101Test();
                break;
            case "GCBJ00102":
                model = new ModelGCBJ00102Test();
                break;
            default:
                break;
        }
        return model;
    }

    public BasePokerModel getPokerModel(String mathModel) {
        BasePokerModel model = null;
        switch (mathModel) {
            case "6080630":
                model = new Model6080630Test();
                break;
            case "6060630":
                model = new Model6060630Test();
                break;
            default:
                break;
        }
        return model;
    }

    public BaseSlotModel getSlotsModel(String mathModel) {
        BaseSlotModel model = null;
        switch (mathModel) {
            case "8140802":
                model = new Model8140802Test();
                break;
            case "1260130":
                model = new Model1260130Test();
                break;
            case "1010802":
                model = new Model1010802Test();
                break;
            case "20260201":
                model = new Model20260201Test();
                break;
            case "20260103":
                model = new Model20260103Test();
                break;
            case "20260104":
                model = new Model20260104();
                break;
            case "20260507":
                model = new Model20260507Test();
                break;
            case "20260508":
                model = new Model20260508();
                break;
            case "20260520":
                model = new Model20260520Test();
                break;
            case "20260530":
                model = new Model20260530Test();
                break;
            case "20260531":
                model = new Model20260531Test();
                break;
            case "20260618":
                model = new Model20260618Test();
                break;
            case "20260625":
                model = new Model20260625Test();
                break;
            case "20260701":
                model = new Model20260701Test();
                break;
            case "20260804":
                model = new Model20260804Test();
                break;
            case "20260825":
                model = new Model20260825Test();
                break;
            case "20261109":
                model = new Model20261109Test();
                break;
            default:
                break;
        }
        return model;
    }

    public BaseBonus getSlotsBonusModel(String gameModel, String bonusAsset) {
        BaseBonus model = null;
        switch (gameModel) {
            case "1260130":
                model = new Model1260130BonusTest();
                break;
            case "20260201":
                if ("bonus1".equalsIgnoreCase(bonusAsset)) {
                    model = new Model20260201FSBonusTest();
                } else if ("bonus2".equalsIgnoreCase(bonusAsset)) {
                    model = new Model20260201BonusTest();
                }
                break;
            case "20260530":
                model = new Model20260530Bonus();
                break;
            case "20260625":
                model = new Model20260625BonusTest();
                break;
            case "20260825":
                model = new Model20260825BonusTest();
                break;
            default:
                break;
        }
        return model;
    }

    public PokerBonus getPokerBonusModel(String gameModel, String bonusAsset) {
        PokerBonus bonusModel = null;
        switch (gameModel) {
            case "6080630":
                bonusModel = new Model6080630BonusTest();
                break;
            case "6060630":
                bonusModel = new Model6060630BonusTest();
                break;
            default:
                break;
        }
        return bonusModel;
    }

    public BaseKenoModel getKenoModel(String mathModel) {
        BaseKenoModel model = null;
        switch (mathModel) {
            case "5070530":
                model = new Model5070530Test();
                break;
            case "20260715":
                model = new Model20260715Test();
                break;
            case "20260903":
                model = new Model20260903Test();
                break;
            case "20260923":
                model = new Model20260923Test();
                break;
            case "20261007":
                model = new Model20261007Test();
                break;
            case "20261021":
                model = new Model20261021Test();
                break;
            case "20261124":
                model = new Model20261124Test();
                break;
            case "20261208":
                model = new Model20261208Test();
                break;
            default:
                break;
        }
        return model;
    }

}
