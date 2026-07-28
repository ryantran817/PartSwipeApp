package com.partswipe.view;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.partswipe.R;
import com.partswipe.controller.PartController;

public class ProfileActivity extends Activity {

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_profile);
    NavBarHelper.wire(this);

    PartController controller = new PartController(this);
    com.partswipe.model.User user = controller.getUser();

    if (user != null) {
      ((android.widget.TextView) findViewById(R.id.username_label)).setText(user.getUsername());
      ((android.widget.TextView) findViewById(R.id.user_meta_label)).setText(user.getContactInfo());
    }

    // "Log out" returns to the fake phone start screen
    findViewById(R.id.logout_button).setOnClickListener(v -> {
      Intent intent = new Intent(this, AppHomeActivity.class);
      intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
      startActivity(intent);
    });

    findViewById(R.id.close_app_button).setOnClickListener(v -> finishAffinity());

    // makes the pfp circle
    android.widget.ImageView profileImage = findViewById(R.id.user_profile_image);
    profileImage.setClipToOutline(true);
    profileImage.setOutlineProvider(new android.view.ViewOutlineProvider() {
      @Override
      public void getOutline(android.view.View view, android.graphics.Outline outline) {
        outline.setOval(0, 0, view.getWidth(), view.getHeight());
      }
    });
  }
}
