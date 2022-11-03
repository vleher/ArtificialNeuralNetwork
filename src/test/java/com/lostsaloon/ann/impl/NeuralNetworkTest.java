package com.lostsaloon.ann.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lostsaloon.ann.Node;
import com.lostsaloon.ann.conf.NetworkConfiguration;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NeuralNetworkTest {
  private final Logger logger = LogManager.getLogManager()
                                          .getLogger("Test");
  private NeuralNetwork network;

  @Test
  void addEdge() {
  }

  @Test
  void addNode() {
  }

  @Test
  void getAllEdges() {
    assertEquals(57, network.getAllEdges()
                            .size());
  }

  @Test
  void getAllNodes() {
    assertEquals(21, network.getAllNodes()
                            .size());
  }

  @Test
  void getEdgesWithInput() {
    Node node = network.getAllNodes()
                             .get("N:00000000:00000001");
    assertEquals(3, network.getEdgesWithInput(node)
                           .size());
    Node n2 = network.getAllNodes()
                           .get("N:00000001:00000001");
    assertEquals(5, network.getEdgesWithInput(n2)
                           .size());
  }

  @Test
  void getEdgesWithOutput() {
    Node node = network.getAllNodes()
                             .get("N:00000000:00000001");
    assertEquals(0, network.getEdgesWithOutput(node)
                           .size());
    Node n2 = network.getAllNodes()
                           .get("N:00000001:00000001");
    assertEquals(10, network.getEdgesWithOutput(n2)
                            .size());
  }

  @Test
  void getNodesAtLevel() {
    assertEquals(10, network.getNodesAtLevel(0)
                            .size());
    assertEquals(3, network.getNodesAtLevel(1)
                           .size());
    assertEquals(5, network.getNodesAtLevel(2)
                           .size());
    assertEquals(2, network.getNodesAtLevel(3)
                           .size());
    assertEquals(1, network.getNodesAtLevel(4)
                           .size());
  }

  @BeforeEach
  void setUp() {
    NetworkConfiguration config = new NetworkConfiguration(10, 1, 3, 1);
    config.setNodesInLayer(1, 3);
    config.setNodesInLayer(2, 5);
    config.setNodesInLayer(3, 2);
    network = new NeuralNetwork(config);
  }

  @AfterEach
  void tearDown() {
    System.out.println(network);
  }
}
