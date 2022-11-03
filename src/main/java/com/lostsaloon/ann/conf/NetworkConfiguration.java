package com.lostsaloon.ann.conf;

import java.util.Arrays;
import java.util.List;

public class NetworkConfiguration {
  private final Integer noOfInputs;
  private final Integer noOfOutputs;
  private final Integer noOfHiddenLayers;
  private final Integer[] nodeConfig;
  private double seedFactor;

  public NetworkConfiguration(Integer noOfInputs) {
    this(noOfInputs, 1, (int) Math.ceil(noOfInputs / 10.0) + 1, 0.01);
    for (int i = 0; i < noOfHiddenLayers; i++) {
      setNodesInLayer(i + 1, (int) Math.max(3, noOfInputs * 1.4));
    }
  }

  public NetworkConfiguration(
      Integer noOfInputs, Integer noOfOutputs, Integer noOfHiddenLayers, double seedFactor) {
    this.noOfInputs = noOfInputs;
    this.noOfOutputs = noOfOutputs;
    this.noOfHiddenLayers = noOfHiddenLayers;
    nodeConfig = new Integer[noOfHiddenLayers + 2];
    nodeConfig[0] = noOfInputs;
    nodeConfig[nodeConfig.length - 1] = noOfOutputs;
    this.seedFactor = seedFactor;
  }

  public void setNodesInLayer(Integer layer, Integer noOfNodes) {
    nodeConfig[layer] = noOfNodes;
  }

  public Integer getNoOfHiddenLayers() {
    return noOfHiddenLayers;
  }

  public Integer getNoOfInputs() {
    return noOfInputs;
  }

  public Integer getNoOfOutputs() {
    return noOfOutputs;
  }

  public List<Integer> getNodeConfig() {
    return Arrays.asList(nodeConfig.clone());
  }

  public double getSeedFactor() {
    return seedFactor;
  }

  public void setSeedFactor(double seedFactor) {
    this.seedFactor = seedFactor;
  }

  @Override
  public String toString() {
    return "NetworkConfiguration{" + "noOfInputs=" + noOfInputs + ", noOfOutputs=" + noOfOutputs + ", noOfHiddenLayers="
        + noOfHiddenLayers + ", nodeConfig=" + Arrays.toString(nodeConfig) + '}';
  }
}
