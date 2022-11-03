package com.lostsaloon.ann;

import java.util.ArrayList;
import java.util.List;

public class DataSet {
  private String id;
  private Double priority = 0.0;
  private List<Double> inputData = new ArrayList<>();
  private List<Double> outputData = new ArrayList<>();

  private DataSet() {
  }

  public static DataSet builder() {
    return new DataSet();
  }

  public String getId() {
    return id;
  }

  public DataSet setId(String id) {
    this.id = id;
    return this;
  }

  public List<Double> getInputData() {
    return inputData;
  }

  public DataSet setInputData(List<Double> inputData) {
    this.inputData = inputData;
    return this;
  }

  public List<Double> getOutputData() {
    return outputData;
  }

  public DataSet setOutputData(List<Double> outputData) {
    this.outputData = outputData;
    return this;
  }

  public Double getPriority() {
    return priority;
  }

  public DataSet setPriority(Double priority) {
    this.priority = priority;
    return this;
  }

  @Override
  public String toString() {
    return "DataSet{" + "id='" + id + '\'' + ", priority=" + priority + ", inputData=" + inputData + ", outputData=" + outputData
        + '}';
  }
}
