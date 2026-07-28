package com.partswipe.view;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.partswipe.R;

public class AppHomeActivity extends Activity {

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_app_home);

    findViewById(R.id.start_swiping_button).setOnClickListener(
        v -> startActivity(new Intent(this, SwipingActivity.class)));

    findViewById(R.id.close_app_button).setOnClickListener(
        v -> finishAffinity());
  }
}
