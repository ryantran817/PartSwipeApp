package com.partswipe.model;

public class User {
  // var
  private String username;
  private String contactInfo;

  // Constructor
  public User(String username, String contactInfo) {
    this.username = username;
    this.contactInfo = contactInfo;
  }

  // Getters and Setters
  public String getUsername() {
    return username;
  }

  public void setContactInfo(String contactInfo) {
    this.contactInfo = contactInfo;
  }

  public String getContactInfo() {
    return contactInfo;
  }

}