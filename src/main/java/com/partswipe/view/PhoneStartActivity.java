package com.partswipe.view;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.partswipe.R;

public class PhoneStartActivity extends Activity {

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_phone_start);

    findViewById(R.id.app_icon).setOnClickListener(
        v -> startActivity(new Intent(this, AppHomeActivity.class)));
  }
}
