package com.partswipe.view;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import com.partswipe.R;
import com.partswipe.controller.PartController;
import com.partswipe.model.Part;

import java.util.List;

public class SavedActivity extends Activity {

  private PartController controller;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_saved);
    NavBarHelper.wire(this);

    controller = new PartController(this);
    refreshList();
  }

  private void refreshList() {
    List<Part> saved = controller.getSavedParts();

    ListView list = findViewById(R.id.saved_list_view);
    View emptyView = findViewById(R.id.no_parts_view);

    if (saved.isEmpty()) {
      list.setVisibility(View.GONE);
      emptyView.setVisibility(View.VISIBLE);
      return;
    }

    list.setVisibility(View.VISIBLE);
    emptyView.setVisibility(View.GONE);

    list.setAdapter(new SavedPartsAdapter(this, saved, part -> {
      controller.setSaved(part, false);
      refreshList();
    }));
  }
}
