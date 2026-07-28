package com.partswipe.view;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.partswipe.R;
import com.partswipe.controller.PartController;

import java.io.File;

public class PostActivity extends Activity {

  private static final int PICK_IMAGE_REQUEST = 1;

  private PartController controller;
  private String savedImagePath; // null until user picks a photo

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_post);
    NavBarHelper.wire(this);

    controller = new PartController(this);

    findViewById(R.id.upload_photo_box).setOnClickListener(v -> {
      Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
      intent.setType("image/*");
      startActivityForResult(intent, PICK_IMAGE_REQUEST);
    });

    findViewById(R.id.post_part_button).setOnClickListener(v -> submitPart());
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
      Uri uri = data.getData();
      savedImagePath = controller.saveImage(uri);

      if (savedImagePath != null) {
        ImageView preview = findViewById(R.id.selected_photo_preview);
        preview.setImageURI(Uri.fromFile(new File(savedImagePath)));
        preview.setVisibility(View.VISIBLE);
      }
    }
  }

  private void submitPart() {
    EditText nameField = findViewById(R.id.part_name_field);
    EditText priceField = findViewById(R.id.price_field);
    EditText vehicleField = findViewById(R.id.vehicle_type_field);
    EditText conditionField = findViewById(R.id.condition_field);
    EditText descriptionField = findViewById(R.id.description_field);
    TextView errorLabel = findViewById(R.id.post_error_label);

    String name = nameField.getText().toString().trim();
    String priceText = priceField.getText().toString().trim();
    String vehicle = vehicleField.getText().toString().trim();
    String condition = conditionField.getText().toString().trim();
    String description = descriptionField.getText().toString().trim();

    if (name.isEmpty() || priceText.isEmpty() || vehicle.isEmpty()) {
      errorLabel.setText("Name, price, and vehicle type are required.");
      return;
    }

    double price;
    try {
      price = Double.parseDouble(priceText);
    } catch (NumberFormatException e) {
      errorLabel.setText("Price must be a number.");
      return;
    }

    try {
      controller.postPart(name, price, vehicle, condition, description, savedImagePath);
    } catch (IllegalArgumentException e) {
      // Part.setPrice() rejects negative prices
      errorLabel.setText(e.getMessage());
      return;
    }

    errorLabel.setText("Part posted!");
    nameField.setText("");
    priceField.setText("");
    vehicleField.setText("");
    conditionField.setText("");
    descriptionField.setText("");
    savedImagePath = null;
    findViewById(R.id.selected_photo_preview).setVisibility(View.GONE);
  }
}
