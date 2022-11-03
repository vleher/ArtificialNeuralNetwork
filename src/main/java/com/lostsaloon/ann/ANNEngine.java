package com.lostsaloon.ann;

import com.lostsaloon.ann.conf.NetworkConfiguration;
import com.lostsaloon.ann.impl.NeuralNetwork;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ANNEngine {
  public static final double LEARN_RATE = 0.001;
  private final Logger logger = LogManager.getLogger();

  public NeuralNetwork trainNetwork(List<DataSet> dataSets, Double expectedError) {
    NetworkConfiguration configuration = new NetworkConfiguration(dataSets.get(0)
                                                                                .getInputData()
                                                                                .size());
    logger.debug("Datasets : {}", dataSets);
    NeuralNetwork bestNetwork = new NeuralNetwork(configuration);
    AtomicInteger networkCount = new AtomicInteger();
    AtomicInteger discardCount = new AtomicInteger();
    // test the given network
    NeuralNetwork currentNetwork = bestNetwork;
    Double bestError = testNetwork(currentNetwork, dataSets);

    while (bestError > expectedError && networkCount.get() < 10) {
      logger.debug("({}) {} Error : {}", networkCount.get(), currentNetwork.getId(), bestError);

      NetworkConfiguration networkConfiguration = bestNetwork.getConfiguration();
      logger.info("Training Network: {} {} (Seed:{}) with {} data sets", currentNetwork.getId(),
                  networkConfiguration.getNodeConfig(), networkConfiguration.getSeedFactor(), dataSets.size());
      Double currError = (double) (Integer.MAX_VALUE - 1);
      Double prevError;
      AtomicInteger loopCount = new AtomicInteger();
      while ((loopCount.get() < 10) && (currError > expectedError)) {
        Collections.shuffle(dataSets);
        for (DataSet ds : dataSets) {
          trainNetwork(currentNetwork, ds, expectedError);
        }
        Double err = testNetwork(currentNetwork, dataSets);
        Double diff = err - currError;
        prevError = currError;
        currError = err;
        logger.debug("({}) Training [{}]: Curr. Err:{} Prev. Err: {} Exp. Err:{} Diff w/ prev:{} ", loopCount.get(),
                     currentNetwork.getId(), currError, prevError, expectedError, String.format("%f", diff));
        if (currError < bestError) {
          logger.debug("({}) {} NEW Error : Curr:{} : Prev:{}", networkCount.get(), currentNetwork.getId(),
                       String.format("%f", currError), String.format("%f", bestError));
          bestNetwork = new NeuralNetwork(currentNetwork);
          bestError = currError;
        }
        if ((currError >= prevError) || currError.isInfinite() || currError.isNaN()) {
          loopCount.getAndIncrement();
        }
      }

      if (currError >= bestError) {
        logger.debug("({}) {} DISCARD({}) Error : Curr:{} : Prev:{}", networkCount.get(), currentNetwork.getId(),
                     discardCount.get(), String.format("%f", currError), String.format("%f", bestError));
        double seedFactor = ((networkCount.get() + 1) * 0.1);
        networkConfiguration.setSeedFactor(seedFactor);
        currentNetwork = new NeuralNetwork(networkConfiguration);
        discardCount.set(0);
        networkCount.getAndIncrement();
      }
    }
    logger.info("({}) Final Network Error: {} : {}", networkCount.get(), String.format("%f", bestError),
                bestNetwork.getConfiguration()
                           .getNodeConfig());
    return new NeuralNetwork(bestNetwork);
  }

  public double testNetwork(Network network, List<DataSet> dataSets) {
    return dataSets.stream()
                   .mapToDouble(dataSet -> {
                     Double result = testNetwork(network, dataSet);
                     Double expected = dataSet.getOutputData()
                                                    .get(0);
                     double diff = expected - result;
                     return Math.abs(diff);
                   })
                   .sorted()
                   .average()
                   .orElse(Integer.MAX_VALUE);
  }

  protected double trainNetwork(Network network, DataSet dataSet, Double errorThreshold) {
    double currentError = 1.0;
    double prevError = 1.0;
    Double prevValue = (double) Integer.MAX_VALUE;
    Double expectedValue = dataSet.getOutputData()
                                        .get(0);
    int count = 0;
    while ((currentError > errorThreshold) && count < 3) {
      // Compute edges
      runNetwork(network, dataSet);
      // calculate error
      Optional<Node> output = network.getOutputNode();
      Double currentValue = output.get()
                                        .getValue();

      currentError = Math.abs(expectedValue - currentValue);
      logger.debug("({}) [{}][{}] Error is {} : Exp:{} Act:{}", count, network.getId(), dataSet.getId(), currentError,
                   expectedValue, currentValue);

      adjustEdges(network, currentValue, prevValue, expectedValue);

      prevValue = currentValue;
      if ((currentError >= prevError) || Double.isInfinite(currentError)) {
        count++;
      }
      prevError = currentError;
      count++;
    }
    logger.debug("[{}] Trained:{} Expected:{} Actual:{} Error:{} Count:{}", dataSet.getId(), network.getId(), expectedValue,
                 prevValue, currentError, count);
    return currentError;
  }

  public Double testNetwork(Network network, DataSet dataSet) {
    runNetwork(network, dataSet);
    Double result = network.getOutputNode()
                                 .get()
                                 .getValue();
    Double expected = dataSet.getOutputData()
                                   .get(0);
    if (expected != 0.0) {
      double error = expected - result;
      logger.debug("Test Network [{}]: Expected: {}  Actual: {} Error:{}", dataSet.getId(), expected, result,
                   String.format("%f", error));
    }
    if (result.isInfinite()) {
      return Double.MAX_VALUE;
    }
    if (result.isNaN()) {
      return 0.0;
    }
    return result;
  }

  private Double runNetwork(Network network, DataSet inputSet) {
    network.getAllNodes()
           .values()
           .forEach(node -> node.setValue(0.0));

    network.addInputData(inputSet.getInputData());
    for (int i = 0; i < network.getTotalLevels() - 1; i++) {
      List<Edge> edgesWithInputLevel = network.getEdgesWithInputLevel(i);
      edgesWithInputLevel.parallelStream()
                         .forEach(edge -> {
                           Double weight = edge.getWeight();
                           double v = edge.getInputNode()
                                                .getValue() * weight;
                           edge.getOutputNode()
                               .addToValue(v);
                         });
    }
    Optional<Node> outputNode = network.getOutputNode();
    if (outputNode.isPresent()) {
      return outputNode.get()
                       .getValue();
    }
    return 0.0;
  }

  private void adjustEdges(Network network, Double currentValue, Double prevValue, Double expectedValue) {
    double diff = expectedValue - currentValue;
    double error = diff / expectedValue;
    int totalEdges = network.getAllEdges()
                                  .size();

    for (int i = network.getTotalLevels(); i >= 0; i--) {
      List<Edge> edgesWithInputLevel = network.getEdgesWithInputLevel(i);
      edgesWithInputLevel.forEach(edge -> {
        // output value
        Double outputValue = edge.getOutputNode()
                                       .getValue();
        Double inputValue = edge.getInputNode()
                                      .getValue();
        Double delta = LEARN_RATE * diff * outputValue / inputValue / totalEdges;
        if (delta.isNaN() || delta.isInfinite()) {
          delta = 0.0;
        }
        logger.debug("Err:{}  In:{} Out:{} Weight:{} delta:{}", error, inputValue, outputValue, edge.getWeight(), delta);
        logger.debug("[{}] Changing edge {} weight : {} => {} ({})", network.getId(), edge.getKey(), edge.getWeight(),
                     edge.getWeight() + delta, delta);
        edge.addWeight(delta);
      });
    }
  }
}
