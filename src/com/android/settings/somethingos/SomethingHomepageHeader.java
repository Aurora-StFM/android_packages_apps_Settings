/*
 * SPDX-FileCopyrightText: 2026 The SomethingOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.somethingos;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;

import com.android.internal.util.UserIcons;
import com.android.settings.R;

import java.util.Locale;

/**
 * The top of the main Settings page, as in NothingOS: a large title and a round profile
 * button. The button shows the device owner's picture, or their initial if none is set, and
 * opens the Users page. Layout: res-somethingos/layout/settings_homepage_container.xml.
 */
public final class SomethingHomepageHeader {

    private static final String TAG = "SomethingHomepage";

    private SomethingHomepageHeader() {}

    /** Fills in the title and profile button; call again when either may have changed. */
    public static void bind(Activity activity) {
        bindHeader(activity);
        bindTitle(activity);
        bindAvatar(activity);
    }

    /**
     * The header scrolls away above the search bar, so it needs its own room for the status
     * bar, and the same background as the search bar's container (which differs in the
     * two-pane layout on tablets).
     */
    private static void bindHeader(Activity activity) {
        View header = activity.findViewById(R.id.somethingos_homepage_header);
        View searchContainer = activity.findViewById(R.id.app_bar_container);
        if (header == null) return;
        if (searchContainer != null
                && searchContainer.getBackground() instanceof ColorDrawable) {
            header.setBackgroundColor(
                    ((ColorDrawable) searchContainer.getBackground()).getColor());
        }
        header.post(() -> {
            WindowInsets insets = header.getRootWindowInsets();
            if (insets == null) return;
            int top = insets.getInsets(WindowInsets.Type.statusBars()
                    | WindowInsets.Type.displayCutout()).top;
            header.setPadding(header.getPaddingLeft(), top, header.getPaddingRight(),
                    header.getPaddingBottom());
        });
    }

    private static void bindTitle(Activity activity) {
        TextView title = activity.findViewById(R.id.somethingos_homepage_title);
        if (title == null) return;
        title.setTypeface(SomethingTitles.typeface(activity));
        title.setText(SomethingTitles.format(activity, activity.getText(R.string.settings_label)));
    }

    /** Whether {@code picture} is the default one Settings assigns (UserSettings). */
    private static boolean isDefaultPicture(Activity activity, Bitmap picture) {
        try {
            Bitmap generated = UserIcons.convertToBitmapAtUserIconSize(activity.getResources(),
                    UserIcons.getDefaultUserIcon(activity.getResources(),
                            UserHandle.myUserId(), false));
            return generated != null && generated.sameAs(picture);
        } catch (RuntimeException e) {
            Log.w(TAG, "Couldn't compare with the default picture", e);
            return false;
        }
    }

    private static void bindAvatar(Activity activity) {
        View button = activity.findViewById(R.id.somethingos_homepage_avatar);
        ImageView image = activity.findViewById(R.id.somethingos_homepage_avatar_image);
        TextView letter = activity.findViewById(R.id.somethingos_homepage_avatar_letter);
        if (button == null || image == null || letter == null) return;

        UserManager userManager = activity.getSystemService(UserManager.class);
        Bitmap picture = null;
        String name = null;
        try {
            picture = userManager.getUserIcon();
            name = userManager.getUserName();
        } catch (RuntimeException e) {
            Log.w(TAG, "Couldn't read the user's picture or name", e);
        }

        // Settings stores a generated default picture for every user; show the
        // initial instead of it, as NothingOS does.
        if (picture != null && isDefaultPicture(activity, picture)) {
            picture = null;
        }

        if (picture != null) {
            RoundedBitmapDrawable round =
                    RoundedBitmapDrawableFactory.create(activity.getResources(), picture);
            round.setCircular(true);
            image.setImageDrawable(round);
            image.setVisibility(View.VISIBLE);
            letter.setVisibility(View.GONE);
        } else {
            image.setVisibility(View.GONE);
            letter.setVisibility(View.VISIBLE);
            letter.setTypeface(SomethingTitles.typeface(activity));
            letter.setText(TextUtils.isEmpty(name)
                    ? "" : name.substring(0, 1).toUpperCase(Locale.getDefault()));
        }

        button.setOnClickListener(v -> {
            try {
                activity.startActivity(new Intent(Settings.ACTION_USER_SETTINGS));
            } catch (ActivityNotFoundException e) {
                Log.w(TAG, "No Users page", e);
            }
        });
    }
}
