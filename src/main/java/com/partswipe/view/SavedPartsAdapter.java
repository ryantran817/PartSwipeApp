package com.partswipe.view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.partswipe.R;
import com.partswipe.model.Part;

import java.util.List;
import java.util.Locale;

public class SavedPartsAdapter extends BaseAdapter {

  /** Callback so the Activity (not the adapter) handles unsave logic. */
  public interface OnUnsaveListener {
    void onUnsave(Part part);
  }

  private final Context context;
  private final List<Part> parts;
  private final OnUnsaveListener unsaveListener;

  public SavedPartsAdapter(Context context, List<Part> parts, OnUnsaveListener unsaveListener) {
    this.context = context;
    this.parts = parts;
    this.unsaveListener = unsaveListener;
  }

  @Override
  public int getCount() {
    return parts.size();
  }

  @Override
  public Part getItem(int position) {
    return parts.get(position);
  }

  @Override
  public long getItemId(int position) {
    return position;
  }

  @Override
  public View getView(int position, View convertView, ViewGroup parent) {
    View row = convertView;
    if (row == null) {
      row = LayoutInflater.from(context).inflate(R.layout.item_saved_part, parent, false);
    }

    Part part = getItem(position);

    TextView name = row.findViewById(R.id.saved_part_name);
    TextView price = row.findViewById(R.id.saved_part_price);
    TextView fitment = row.findViewById(R.id.saved_part_fitment);
    TextView unsave = row.findViewById(R.id.saved_part_unsave);

    name.setText(part.getName());
    price.setText(String.format(Locale.US, "$%.2f", part.getPrice()));
    fitment.setText(part.getVehicleType());
    unsave.setOnClickListener(v -> unsaveListener.onUnsave(part));

    return row;
  }
}
