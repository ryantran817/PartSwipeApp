package com.partswipe.controller;

import android.content.Context;

import com.partswipe.model.DataManager;
import com.partswipe.model.Part;

import java.util.ArrayList;
import java.util.List;

/**
 * Sits between the View (Activities) and the Model (DataManager/Part).
 * Views never touch the filesystem or DataManager directly - they call
 * methods here, and this class delegates persistence to DataManager.
 */
public class PartController {

  private final DataManager dataManager;

  public PartController(Context context) {
    this.dataManager = new DataManager(context);
    // Ensure the seed CSV is copied into internal storage on first launch.
    this.dataManager.initializeDataFile();
  }

  /** All parts currently stored. */
  public List<Part> getAllParts() {
    return dataManager.loadParts();
  }

  /** Only the parts the user has saved (isSaved == true). */
  public List<Part> getSavedParts() {
    List<Part> saved = new ArrayList<>();
    for (Part part : dataManager.loadParts()) {
      if (part.isSaved()) {
        saved.add(part);
      }
    }
    return saved;
  }

  /**
   * Marks a part saved/unsaved and persists the change.
   * Finds the matching Part by id (via equals()), copies the new
   * saved state onto it, and rewrites the CSV.
   */
  public void setSaved(Part target, boolean saved) {
    List<Part> parts = dataManager.loadParts();
    for (Part part : parts) {
      if (part.equals(target)) {
        part.setSaved(saved);
        break; // ids are unique, no need to keep looking
      }
    }
    dataManager.saveParts(parts);
  }

  /** Creates a new listing with an auto-generated id and persists it. */
  public void postPart(String name, double price, String vehicleType, String condition, String description,
      String imagePath) {
    String id = generateNextId();
    Part part = new Part(id, name, price, vehicleType, condition,
        description, imagePath == null ? "TBD" : imagePath, "");
    dataManager.addPart(part);
  }

  /** Copies a picked image into internal storage; returns its path (or null). */
  public String saveImage(android.net.Uri uri) {
    return dataManager.saveImage(uri);
  }

  /** Next id = (highest existing numeric id) + 1. */
  private String generateNextId() {
    int max = 0;
    for (Part part : dataManager.loadParts()) {
      try {
        int idNum = Integer.parseInt(part.getId().trim());
        if (idNum > max) {
          max = idNum;
        }
      } catch (NumberFormatException ignored) {
        // non-numeric id in the file; skip it
      }
    }
    return String.valueOf(max + 1);
  }

  /** Only the parts NOT yet saved - the swipe deck. */
  public List<Part> getUnsavedParts() {
    List<Part> unsaved = new ArrayList<>();
    for (Part part : dataManager.loadParts()) {
      if (!part.isSaved()) {
        unsaved.add(part);
      }
    }
    return unsaved;
  }

  /** The app's single user, from the seed CSV. */
  public com.partswipe.model.User getUser() {
    return dataManager.loadUser();
  }
}
