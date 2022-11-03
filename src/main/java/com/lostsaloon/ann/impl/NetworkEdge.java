package com.lostsaloon.ann.impl;

import com.lostsaloon.ann.Edge;
import com.lostsaloon.ann.Node;
import java.util.Objects;

public class NetworkEdge implements Edge, Comparable<NetworkEdge> {
  private Node inputNode;
  private Node outputNode;
  private Double weight;

  public NetworkEdge(Node inputNode, Node outputNode, Double weight) {
    this.inputNode = inputNode;
    this.outputNode = outputNode;
    this.weight = weight;
  }

  @Override
  public synchronized void addWeight(double delta) {
    weight = Math.min(weight + delta, 100.0);
    weight = Math.max(-100.0, weight);
    //    weight = weight + delta;
  }

  @Override
  public Node getInputNode() {
    return inputNode;
  }

  public void setInputNode(Node inputNode) {
    this.inputNode = inputNode;
  }

  @Override
  public String getKey() {
    return getInputNode().getId() + ":" + getOutputNode().getId();
  }

  @Override
  public Node getOutputNode() {
    return outputNode;
  }

  public void setOutputNode(Node outputNode) {
    this.outputNode = outputNode;
  }

  @Override
  public Double getWeight() {
    return weight;
  }

  @Override
  public void setWeight(Double weight) {
    this.weight = weight;
  }

  @Override
  public int compareTo(NetworkEdge networkEdge) {
    if (equals(networkEdge)) {
      return 0;
    }
    if (inputNode.getLevel() < networkEdge.getInputNode()
                                          .getLevel()) {
      return -1;
    }
    return 1;
  }

  @Override
  public int hashCode() {
    return Objects.hash(getInputNode(), getOutputNode());
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof NetworkEdge)) {
      return false;
    }
    NetworkEdge that = (NetworkEdge) o;
    return Objects.equals(getInputNode(), that.getInputNode()) && Objects.equals(getOutputNode(), that.getOutputNode());
  }

  @Override
  public String toString() {
    return "\nNetworkEdge{\n " + "inputNode=" + inputNode + ",\n outputNode=" + outputNode + ",\n weight=" + weight + '}';
  }
}
