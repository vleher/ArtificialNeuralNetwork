package com.lostsaloon.ann.impl;

import com.lostsaloon.ann.Edge;
import com.lostsaloon.ann.Network;
import com.lostsaloon.ann.Node;
import com.lostsaloon.ann.conf.NetworkConfiguration;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NeuralNetwork implements Network {
  private final Logger logger = LogManager.getLogger();

  private final String id;
  private final Map<String, Edge> edges = new HashMap<>();
  private final Map<String, Node> nodes = new HashMap<>();
  private final NetworkConfiguration configuration;

  public NeuralNetwork(NetworkConfiguration configuration) {
    id = "Network-" + RandomStringUtils.randomAlphabetic(4);
    this.configuration = configuration;
    createNetwork();
  }

  private void createNetwork() {
    List<Integer> nodeConfig = configuration.getNodeConfig();
    for (int i = 0; i < configuration.getNoOfHiddenLayers() + 2; i++) {
      for (int j = 0; j < nodeConfig.get(i); j++) {
        addNode(new NetworkNode("N:" + prepend(i) + ":" + prepend(j), i));
      }
    }

    Random r = new Random();
    nodes.values()
         .forEach(node -> {
           nodes.values()
                .forEach(node1 -> {
                  if (node1.getLevel() - node.getLevel() == 1) {
                    Edge edge = new NetworkEdge(node, node1, r.nextDouble() * configuration.getSeedFactor());
                    addEdge(edge);
                  }
                });
         });
  }

  public void addNode(Node node) {
    if (node == null) {
      return;
    }
    nodes.put(node.getId(), node);
  }

  private String prepend(int value) {
    return String.format("%03d", value);
  }

  public void addEdge(Edge edge) {
    if (edge == null) {
      return;
    }

    edges.put(edge.getKey(), edge);
  }

  public NeuralNetwork(NeuralNetwork network) {
    id = "Network-" + RandomStringUtils.randomAlphabetic(4);
    configuration = network.configuration;
    createNetwork();
    getAllEdges().forEach((s, edge) -> {
      Edge otherEdge = network.getEdge(s);
      edge.setWeight(otherEdge.getWeight());
    });
  }

  @Override
  public void addInputData(List<Double> inputData) {
    List<Node> inputs = getNodesAtLevel(0);
    for (int j = 0; j < inputs.size(); j++) {
      inputs.get(j)
            .setValue(inputData.get(j));
    }
  }

  @Override
  public Map<String, Edge> getAllEdges() {
    return edges;
  }

  @Override
  public Map<String, Node> getAllNodes() {
    return nodes;
  }

  @Override
  public Edge getEdge(String key) {
    return edges.get(key);
  }

  @Override
  public List<Edge> getEdgesWithInput(Node node) {
    if (node == null) {
      return Collections.emptyList();
    }
    return edges.values()
                .parallelStream()
                .filter(edge -> node.equals(edge.getInputNode()))
                .collect(Collectors.toList());
  }

  @Override
  public List<Edge> getEdgesWithInputLevel(int level) {
    return edges.values()
                .parallelStream()
                .filter(edge -> edge.getInputNode()
                                    .getLevel() == level)
                .collect(Collectors.toList());
  }

  @Override
  public List<Edge> getEdgesWithOutput(Node node) {
    if (node == null) {
      Collections.emptyList();
    }
    return edges.values()
                .parallelStream()
                .filter(edge -> node.equals(edge.getOutputNode()))
                .collect(Collectors.toList());
  }

  @Override
  public String getId() {
    return id;
  }

  @Override
  public List<Node> getNodesAtLevel(Integer level) {
    if (level == null) {
      return Collections.emptyList();
    }
    return nodes.values()
                .parallelStream()
                .filter(node -> Objects.equals(node.getLevel(), level))
                .sorted(Comparator.comparing(Node::getId))
                .collect(Collectors.toList());
  }

  @Override
  public Optional<Node> getOutputNode() {
    return nodes.values()
                .parallelStream()
                .filter(node -> node.getLevel()
                                    .equals(getTotalLevels() - 1))
                .findAny();
  }

  @Override
  public int getTotalLevels() {
    return configuration.getNoOfHiddenLayers() + 2;
  }

  public NetworkConfiguration getConfiguration() {
    return configuration;
  }

  @Override
  public String toString() {
    return "NeuralNetwork{\n" + "edges=" + edges + ", \nnodes=" + nodes + ",\n configuration=" + configuration + '}';
  }
}
