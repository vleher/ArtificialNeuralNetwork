package com.lostsaloon.ann.impl;

import com.lostsaloon.ann.Node;
import java.util.Objects;

public class NetworkNode implements Node, Comparable<NetworkNode> {
  private final String id;
  private Type type;
  private Integer level;
  private Double value = (double) 0;

  public NetworkNode(String id, Integer level) {
    this.id = id;
    this.level = level;
  }

  @Override
  public synchronized void addToValue(double v) {
    value += v;
  }

  @Override
  public String getId() {
    return id;
  }

  @Override
  public Integer getLevel() {
    return level;
  }

  @Override
  public Type getType() {
    return type;
  }

  public void setType(Type type) {
    this.type = type;
  }

  @Override
  public Double getValue() {
    return value;
  }

  public void setValue(Double value) {
    this.value = value;
  }

  public void setLevel(Integer level) {
    this.level = level;
  }

  @Override
  public int compareTo(NetworkNode o) {
    if (equals(o)) {
      return 0;
    }
    if (o != null) {
      return id.compareTo(o.id);
    }
    return -1;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, getLevel());
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof NetworkNode)) {
      return false;
    }
    NetworkNode that = (NetworkNode) o;
    return id.equals(that.id) && getLevel().equals(that.getLevel());
  }

  @Override
  public String toString() {
    return "NetworkNode{" + "id='" + id + '\'' + ", type=" + type + ", level=" + level + ", value=" + value + '}';
  }
}
