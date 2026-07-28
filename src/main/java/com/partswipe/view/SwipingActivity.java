package com.partswipe.view;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import com.partswipe.R;
import com.partswipe.controller.PartController;
import com.partswipe.model.Part;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class SwipingActivity extends Activity {

  private PartController controller;
  private List<Part> parts;
  private int index = 0;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_swiping);
    NavBarHelper.wire(this);

    controller = new PartController(this);
    parts = controller.getUnsavedParts();

    findViewById(R.id.check_button).setOnClickListener(v -> {
      if (!parts.isEmpty()) {
        controller.setSaved(parts.get(index), true);
        parts.remove(index);
        if (!parts.isEmpty()) {
          index = index % parts.size();
        } else {
          index = 0;
        }
        showCurrentPart();
      }
    });

    findViewById(R.id.x_button).setOnClickListener(v -> {
      if (!parts.isEmpty()) {
        advance();
      }
    });

    showCurrentPart();
  }

  private void advance() {
    index = (index + 1) % parts.size(); // wrap back around at the end
    showCurrentPart();
  }

  private void showCurrentPart() {
    TextView name = findViewById(R.id.name_label);
    TextView price = findViewById(R.id.price_label);
    TextView fitment = findViewById(R.id.vehicle_fitment_label);
    TextView condition = findViewById(R.id.condition_label);
    TextView description = findViewById(R.id.description_label);
    ImageView image = findViewById(R.id.part_image_view);

    if (parts.isEmpty()) {
      name.setText("No parts available");
      price.setText("");
      fitment.setText("");
      condition.setText("");
      description.setText("Post a part to get things started!");
      return;
    }

    Part part = parts.get(index);
    name.setText(part.getName());
    price.setText(String.format(Locale.US, "$%.2f", part.getPrice()));
    fitment.setText(part.getVehicleType());
    condition.setText(part.getCondition());
    description.setText(part.getDescription());

    String path = part.getImage();
    android.graphics.Bitmap bitmap = null;
    if (path != null && new File(path).exists()) {
      // absolute path = photo uploaded through the Post page
      bitmap = BitmapFactory.decodeFile(path);
    } else if (path != null && !path.equals("TBD")) {
      // relative path = bundled seed image in assets/
      try (java.io.InputStream in = getAssets().open(path)) {
        bitmap = BitmapFactory.decodeStream(in);
      } catch (java.io.IOException ignored) {
      }
    }
    if (bitmap != null) {
      image.setImageBitmap(bitmap);
    } else {
      image.setImageResource(R.drawable.bg_box_darkgrey);
    }
  }
}
