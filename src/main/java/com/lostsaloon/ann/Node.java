package com.lostsaloon.ann;

public interface Node {
  void addToValue(double v);

  String getId();

  public Integer getLevel();

  public Type getType();

  public Double getValue();

  void setValue(Double value);

  public enum Type {
    INPUT, OUTPUT, HIDDEN;
  }
}
