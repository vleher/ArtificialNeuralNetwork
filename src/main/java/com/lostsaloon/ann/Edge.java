package com.lostsaloon.ann;

public interface Edge {
  void addWeight(double weight);

  public Node getInputNode();

  String getKey();

  public Node getOutputNode();

  public Double getWeight();

  void setWeight(Double weight);
}
