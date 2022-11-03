package com.lostsaloon.ann;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface Network {
  void addInputData(List<Double> inputData);

  public Map<String, Edge> getAllEdges();

  public Map<String, Node> getAllNodes();

  Edge getEdge(String key);

  public List<Edge> getEdgesWithInput(Node node);

  List<Edge> getEdgesWithInputLevel(int level);

  public List<Edge> getEdgesWithOutput(Node node);

  String getId();

    public List<Node> getNodesAtLevel(Integer level);

  Optional<Node> getOutputNode();

  int getTotalLevels();
}
