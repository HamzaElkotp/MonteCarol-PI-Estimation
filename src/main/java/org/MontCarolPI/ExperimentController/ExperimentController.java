package org.MontCarolPI.ExperimentController;

import org.MontCarolPI.ExperimentConfig.ExperimentConfig;
import org.MontCarolPI.ExpermentEngines.Sequential.SeqEngineResult;
import org.MontCarolPI.ExpermentEngines.Sequential.SequentialEngine;

public class ExperimentController {
    private ExperimentConfig config;

    public ExperimentController(ExperimentConfig config){
        this.config = config;
        this.run();
    }
    private void run(){
        if(config.runType()==RunType.BENCHMARK){

        } else if (config.runType()==RunType.SEQUENTIAL){
            SequentialEngine SeqEng = new SequentialEngine(config.totalPoints());
            SeqEngineResult results = SeqEng.run();
        } else if (config.runType()==RunType.PARALLEL){

        }
    }
}
