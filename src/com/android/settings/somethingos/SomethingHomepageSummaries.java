/*
 * SPDX-FileCopyrightText: 2026 The SomethingOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.somethingos;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;

import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.android.settings.R;
import com.android.settings.widget.HomepagePreference;

import java.util.Set;

/**
 * Live summaries on the main Settings page, as in NothingOS: the current network under
 * Network & internet, and the connected Bluetooth device (with its battery) under Connected
 * devices, or "Bluetooth, pairing" when none is connected. Every other row has no summary (see HomepagePreference). Updated when the page
 * is shown.
 */
public final class SomethingHomepageSummaries {

    private static final String TAG = "SomethingHomepage";

    private static final String KEY_NETWORK = "top_level_network";
    private static final String KEY_CONNECTED_DEVICES = "top_level_connected_devices";

    /** Matches NothingOS's "Device • 63%". */
    private static final String SEPARATOR = " • ";

    private SomethingHomepageSummaries() {}

    public static void update(PreferenceFragmentCompat fragment) {
        Context context = fragment.getContext();
        if (context == null) return;
        set(fragment, KEY_NETWORK, networkSummary(context));
        CharSequence device = connectedDeviceSummary(context);
        set(fragment, KEY_CONNECTED_DEVICES, device != null ? device
                : context.getText(R.string.connected_devices_dashboard_default_summary));
    }

    private static void set(PreferenceFragmentCompat fragment, String key, CharSequence summary) {
        Preference preference = fragment.findPreference(key);
        if (preference instanceof HomepagePreference) {
            ((HomepagePreference) preference).setSomethingSummary(summary);
        }
    }

    /** The connected Wi-Fi network's name, else the mobile carrier when on mobile data. */
    private static CharSequence networkSummary(Context context) {
        try {
            ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
            NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
            if (caps == null) return null;
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                WifiInfo info = context.getSystemService(WifiManager.class).getConnectionInfo();
                String ssid = info == null ? null : info.getSSID();
                if (ssid == null || WifiManager.UNKNOWN_SSID.equals(ssid)) return null;
                if (ssid.length() >= 2 && ssid.startsWith("\"") && ssid.endsWith("\"")) {
                    ssid = ssid.substring(1, ssid.length() - 1);
                }
                return ssid;
            }
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                String carrier = context.getSystemService(TelephonyManager.class)
                        .getNetworkOperatorName();
                return TextUtils.isEmpty(carrier) ? null : carrier;
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Couldn't read the current network", e);
        }
        return null;
    }

    /** The first connected Bluetooth device, with its battery level if known. */
    private static CharSequence connectedDeviceSummary(Context context) {
        try {
            BluetoothAdapter adapter =
                    context.getSystemService(BluetoothManager.class).getAdapter();
            if (adapter == null || !adapter.isEnabled()) return null;
            Set<BluetoothDevice> bonded = adapter.getBondedDevices();
            if (bonded == null) return null;
            for (BluetoothDevice device : bonded) {
                if (!device.isConnected()) continue;
                String name = device.getAlias();
                if (TextUtils.isEmpty(name)) name = device.getName();
                if (TextUtils.isEmpty(name)) continue;
                int battery = device.getBatteryLevel();
                return battery >= 0 ? name + SEPARATOR + battery + "%" : name;
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Couldn't read connected Bluetooth devices", e);
        }
        return null;
    }
}
