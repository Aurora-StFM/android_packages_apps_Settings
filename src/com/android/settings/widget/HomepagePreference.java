/*
 * Copyright (C) 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.widget;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.AttributeSet;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.flags.Flags;
import com.android.settingslib.drawer.EntriesProvider;

/** A customized layout for homepage preference. */
public class HomepagePreference extends Preference implements
        HomepagePreferenceLayoutHelper.HomepagePreferenceLayout {

    private final HomepagePreferenceLayoutHelper mHelper;

    // SomethingOS: as in NothingOS, main page rows show a summary only for live
    // information (current network, connected device), set through
    // setSomethingSummary(); LineageOS's static summaries are hidden.
    private CharSequence mSomethingSummary;

    public HomepagePreference(Context context, AttributeSet attrs, int defStyleAttr,
            int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        mHelper = new HomepagePreferenceLayoutHelper(this);
    }

    public HomepagePreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mHelper = new HomepagePreferenceLayoutHelper(this);
    }

    public HomepagePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        mHelper = new HomepagePreferenceLayoutHelper(this);
    }

    public HomepagePreference(Context context) {
        super(context);
        mHelper = new HomepagePreferenceLayoutHelper(this);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        mHelper.onBindViewHolder(holder);
        // SomethingOS: rows without a summary are shorter (layout minimum: 72dp)
        if (TextUtils.isEmpty(mSomethingSummary)) {
            holder.itemView.setMinimumHeight(Math.round(
                    SOMETHINGOS_SINGLE_LINE_HEIGHT_DP
                            * getContext().getResources().getDisplayMetrics().density));
        }
    }

    // SomethingOS: height of a main page row without a summary, as in NothingOS
    private static final int SOMETHINGOS_SINGLE_LINE_HEIGHT_DP = 52;

    /** SomethingOS: the summary to show; null hides it. */
    public void setSomethingSummary(CharSequence summary) {
        if (!TextUtils.equals(mSomethingSummary, summary)) {
            mSomethingSummary = summary;
            notifyChanged();
        }
    }

    /** SomethingOS: only the summary set with setSomethingSummary() is shown. */
    @Override
    public CharSequence getSummary() {
        return mSomethingSummary;
    }

    @Override
    public HomepagePreferenceLayoutHelper getHelper() {
        return mHelper;
    }

    /**
     * Set the alert count to show for this Preference.
     */
    public void setAlert(int value) {
        if (Flags.homepageTileAlert()) {
            Bundle extras = getExtras();
            int alertValue = extras.getInt(EntriesProvider.EXTRA_ALERT_VALUE, 0);
            if (value != alertValue) {
                mHelper.setAlert(value);
                extras.putInt(EntriesProvider.EXTRA_ALERT_VALUE, value);
            }
        }
    }
}
