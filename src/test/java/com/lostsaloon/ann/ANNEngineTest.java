package com.lostsaloon.ann;

import com.lostsaloon.ann.conf.NetworkConfiguration;
import com.lostsaloon.ann.impl.NeuralNetwork;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ANNEngineTest {

  private final int setCount = 2;
  private final int inputCount = 30;

  @BeforeEach
  void setUp() {
    NetworkConfiguration config = new NetworkConfiguration(inputCount);
  }

  @AfterEach
  void tearDown() {
  }

  @Test
  void trainNetwork() {
    ANNEngine annEngine = new ANNEngine();
    List<DataSet> dataSetList = new ArrayList<>();

    Random r = new Random();
    for (int i = 0; i < setCount; i++) {
      List<Double> input = new ArrayList<>();
      for (int j = 0; j < inputCount; j++) {
        input.add((double) r.nextInt(100) + 1);
      }
      double output = 0.0;
      for (int j = 0; j < inputCount; j++) {
        output += Math.sqrt(input.get(j));
        //        output += input.get(j);
      }

      DataSet dataSet = DataSet.builder()
                                     .setInputData(input)
                                     .setOutputData(Arrays.asList(output));
      dataSetList.add(dataSet);
    }
    System.out.println("Training network.... " + dataSetList);
    NeuralNetwork neuralNetwork = annEngine.trainNetwork(dataSetList, 0.01);

    dataSetList.forEach(dataSet -> {
      Double result = annEngine.testNetwork(neuralNetwork, dataSet);
      Double expected = dataSet.getOutputData()
                                     .get(0);
      double diff = (expected - result);
      double error = diff * diff / expected;
      System.out.println(dataSet);
      System.out.println("Result:" + result + "  Expected:" + dataSet.getOutputData()
                                                                     .get(0) + " Error:" + error);
    });
    System.out.println(neuralNetwork.getConfiguration()
                                    .toString());
  }
}
