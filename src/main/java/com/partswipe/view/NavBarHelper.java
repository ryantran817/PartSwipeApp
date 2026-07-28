package com.partswipe.view;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import com.partswipe.R;

public final class NavBarHelper {

  private NavBarHelper() {
  }

  public static void wire(final Activity activity) {
    View swipe = activity.findViewById(R.id.swipe_button);
    View saved = activity.findViewById(R.id.saved_button);
    View post = activity.findViewById(R.id.post_button);
    View profile = activity.findViewById(R.id.profile_button);

    if (swipe != null) {
      swipe.setOnClickListener(v -> go(activity, SwipingActivity.class));
    }
    if (saved != null) {
      saved.setOnClickListener(v -> go(activity, SavedActivity.class));
    }
    if (post != null) {
      post.setOnClickListener(v -> go(activity, PostActivity.class));
    }
    if (profile != null) {
      profile.setOnClickListener(v -> go(activity, ProfileActivity.class));
    }
  }

  private static void go(Activity from, Class<?> to) {
    if (from.getClass() == to) {
      return; // already on this screen
    }
    Intent intent = new Intent(from, to);
    // Keep the back stack shallow: switching tabs replaces the screen
    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    from.startActivity(intent);
    from.finish();
  }
}
