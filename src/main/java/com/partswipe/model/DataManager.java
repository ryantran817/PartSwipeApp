package com.partswipe.model;

import android.content.Context;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import android.net.Uri;

public class DataManager {

  private static final String CSV_FILENAME = "parts.csv";
  private static final String SEED_ASSET_PATH = "seed_data/parts.csv";
  private static final String CSV_HEADER = "id,name,price,vehicleType,condition,description,image,isSaved";

  private Context context;

  // constructor - needs Context to access internal storage (getFilesDir())
  // and assets (getAssets())
  public DataManager(Context context) {
    this.context = context;
  }

  // Checks if parts.csv already exists in internal storage.
  // If not (first launch), copy it from assets/seed_data/parts.csv
  // into internal storage using AssetManager.open() + a stream copy.
  public void initializeDataFile() {
    File file = new File(context.getFilesDir(), CSV_FILENAME);

    if (file.exists()) {
      return;
    }

    try (InputStream inputStream = context.getAssets().open(SEED_ASSET_PATH);
        FileOutputStream fos = context.openFileOutput(CSV_FILENAME, Context.MODE_PRIVATE)) {

      byte[] buffer = new byte[1024];
      int bytesRead;

      while ((bytesRead = inputStream.read(buffer)) != -1) {
        fos.write(buffer, 0, bytesRead);
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  // Reads parts.csv from internal storage line by line, skips the header,
  // converts each line into a Part via parsePart(), returns the full list.
  public List<Part> loadParts() {
    List<Part> parts = new ArrayList<>();
    File file = new File(context.getFilesDir(), CSV_FILENAME);

    try (BufferedReader reader = new BufferedReader(new InputStreamReader(
        context.openFileInput(CSV_FILENAME)))) {

      String line = reader.readLine(); // discard header
      while ((line = reader.readLine()) != null) {
        if (line.trim().isEmpty()) {
          continue;
        }
        Part part = parsePart(line);
        if (part != null) {
          parts.add(part);
        }
      }
    } catch (IOException e) {
      e.printStackTrace();
    }

    return parts;
  }

  // Takes ONE csv line (8 comma-separated fields) and builds a single Part.
  private Part parsePart(String csvLine) {
    String[] fields = csvLine.split(",", -1);

    if (fields.length < 8) {
      return null;
    }

    // stripQuotes() removes the surrounding quotes that quoted CSV fields keep
    String id = stripQuotes(fields[0]);
    String name = stripQuotes(fields[1]);
    double price = Double.parseDouble(stripQuotes(fields[2]).replace("$", "").trim());
    String vehicleType = stripQuotes(fields[3]);
    String condition = stripQuotes(fields[4]);
    String description = stripQuotes(fields[5]);
    String image = stripQuotes(fields[6]);
    boolean isSaved = Boolean.parseBoolean(stripQuotes(fields[7]));

    // seller isn't in this CSV layout (single-user app) - pass empty/placeholder
    String seller = "";

    Part part = new Part(id, name, price, vehicleType, condition, description, image, seller);
    part.setSaved(isSaved);
    return part;
  }

  // Removes surrounding double quotes from a CSV field, if present.
  private String stripQuotes(String field) {
    String trimmed = field.trim();
    if (trimmed.length() >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
      return trimmed.substring(1, trimmed.length() - 1);
    }
    return trimmed;
  }

  // Reverse of parsePart() - turns one Part back into a csv line string.
  private String partToCsvLine(Part part) {
    return part.getId() + ","
        + part.getName() + ","
        + "$" + part.getPrice() + ","
        + part.getVehicleType() + ","
        + part.getCondition() + ","
        + part.getDescription() + ","
        + part.getImage() + ","
        + part.isSaved();
  }

  // Rewrites the whole parts.csv file from the given list.
  public void saveParts(List<Part> parts) {
    try (FileOutputStream fos = context.openFileOutput(CSV_FILENAME, Context.MODE_PRIVATE);
        BufferedWriter writer = new BufferedWriter(new java.io.OutputStreamWriter(fos))) {

      writer.write(CSV_HEADER);
      writer.newLine();

      for (Part part : parts) {
        writer.write(partToCsvLine(part));
        writer.newLine();
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  // Convenience method: load current parts, add the new one, save the whole list
  // back.
  public void addPart(Part newPart) {
    List<Part> parts = loadParts();
    parts.add(newPart);
    saveParts(parts);
  }

  // Takes a URI (from an image picker/gallery intent) and copies the image
  // bytes into this app's internal storage, returning a stable local file
  // path that can be stored on a Part and persisted in the CSV.
  public String saveImage(Uri imageUri) {
    String filename = "img_" + System.currentTimeMillis() + ".jpg";

    try (InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
        FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE)) {

      if (inputStream == null) {
        return null;
      }

      byte[] buffer = new byte[1024];
      int bytesRead;

      while ((bytesRead = inputStream.read(buffer)) != -1) {
        fos.write(buffer, 0, bytesRead);
      }

    } catch (IOException e) {
      e.printStackTrace();
      return null;
    }

    return new File(context.getFilesDir(), filename).getAbsolutePath();
  }

  // Reads the single user from assets/seed_data/user.csv.
  // Uses split(",", 2) because contactInfo contains a comma inside quotes.
  public User loadUser() {
    try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(context.getAssets().open("seed_data/user.csv")))) {

      reader.readLine(); // discard header
      String line = reader.readLine();
      if (line == null || line.trim().isEmpty()) {
        return null;
      }

      String[] fields = line.split(",", 2);
      if (fields.length < 2) {
        return null;
      }
      return new User(stripQuotes(fields[0]), stripQuotes(fields[1]));
    } catch (IOException e) {
      e.printStackTrace();
      return null;
    }
  }
}