package com.partswipe.model;

public class Part {

  // variables
  private String id;
  private String name;
  private double price;
  private String vehicleType;
  private String condition;
  private String description;
  private String image;
  private String seller;
  private boolean isSaved;

  // empty constructor
  public Part() {

  }

  // constructor
  public Part(String id, String name, double price, String vehicleType, String condition, String description,
      String image, String seller) {
    this.id = id;
    this.name = name;
    setPrice(price);
    this.vehicleType = vehicleType;
    this.condition = condition;
    this.description = description;
    this.image = image;
    this.seller = seller;
  }

  // setters and getters
  public void setId(String id) {
    this.id = id;
  }

  public String getId() {
    return id;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public void setPrice(double price) {
    if (price < 0) {
      throw new IllegalArgumentException("The price can NOT be negative");
    }
    this.price = price;
  }

  public double getPrice() {
    return price;
  }

  public void setVehicleType(String vehicleType) {
    this.vehicleType = vehicleType;
  }

  public String getVehicleType() {
    return vehicleType;
  }

  public void setCondition(String condition) {
    this.condition = condition;
  }

  public String getCondition() {
    return condition;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public void setImage(String image) {
    this.image = image;
  }

  public String getImage() {
    return image;
  }

  public void setSeller(String seller) {
    this.seller = seller;
  }

  public String getSeller() {
    return seller;
  }

  public void setSaved(boolean isSaved) {
    this.isSaved = isSaved;
  }

  public boolean isSaved() {
    return isSaved;
  }

  // Check id if they match
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    Part other = (Part) obj;
    return id.equals(other.id);
  }

  // hash
  @Override
  public int hashCode() {
    return id.hashCode();
  }

  // ToString
  @Override
  public String toString() {
    return "ID: " + id + " Name: " + name + " Price: " + price +
        " Vehicle Type: " + vehicleType + " Condition: " + condition + " Description: " + description
        + " Image: " + image + " Seller: " + seller + " Saved: " + isSaved;
  }
}