/*
 *
 *   Created by VnjVibhash on 2/21/24, 10:32 AM
 *   Copyright Ⓒ 2024. All rights reserved Ⓒ 2024 http://vivekajee.com/
 *   Last modified: 2026-12-27
 *
 *   Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 *   except in compliance with the License. You may obtain a copy of the License at
 *   http://www.apache.org/licenses/LICENS... Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 *    either express or implied. See the License for the specific language governing permissions and
 *    limitations under the License.
 * /
 */

package com.asvk.urlshield.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.service.quicksettings.TileService;
import android.view.Window;
import android.widget.Toast;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.AndroidSettings;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.PackageUtils;

import java.util.Collections;
import java.util.Set;

/**
 * This activity opens (on this app) a link detected on the clipboard text. If
 * multiple asks.
 */
public class ShortcutsActivity extends Activity {

    private AlertDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Intent.ACTION_CREATE_SHORTCUT.equals(getIntent().getAction())) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                var shortcutManager = getSystemService(ShortcutManager.class);
                if (shortcutManager != null) {
                    var shortcut = new ShortcutInfo.Builder(this, "checkClipboard")
                            .setShortLabel(getString(R.string.shortcut_checkClipboard))
                            .setIcon(Icon.createWithResource(this, R.mipmap.clipboard_launcher))
                            .setIntent(new Intent(this, getClass()).setAction(Intent.ACTION_VIEW))
                            .build();
                    new Thread(() -> {
                        var result = shortcutManager.createShortcutResultIntent(shortcut);
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                setResult(RESULT_OK, result);
                                finish();
                            }
                        });
                    }).start();
                    return;
                }
            } else {
                setLegacyShortcutResult();
            }
            finish();
            return;
        }

        AndroidSettings.setTheme(this, true);
        getWindow().requestFeature(Window.FEATURE_NO_TITLE);

        waitForFocus(0);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        if (dialog != null)
            dialog.dismiss();
        waitForFocus(0);
    }

    private void waitForFocus(int retry) {
        if (!hasWindowFocus() && retry < 50)
            getWindow().getDecorView().postDelayed(() -> waitForFocus(retry + 1), 100);
        else
            run();
    }

    private void run() {
        var links = getLinksFromClipboard();
        switch (links.size()) {
            case 0:
                Toast.makeText(this, R.string.noLinks, Toast.LENGTH_SHORT).show();
                finish();
                break;
            case 1:
                open(links.iterator().next());
                finish();
                break;
            default:
                var links_array = links.toArray(new String[0]);
                dialog = new AlertDialog.Builder(this)
                        .setItems(links_array, (dialog, which) -> {
                            open(links_array[which]);
                            dialog.cancel();
                        })
                        .setOnCancelListener(o -> this.finish())
                        .show();
        }
    }

    @SuppressWarnings("deprecation")
    private void setLegacyShortcutResult() {
        setResult(RESULT_OK, new Intent()
                .putExtra(Intent.EXTRA_SHORTCUT_INTENT, new Intent(this, getClass()).setAction(Intent.ACTION_VIEW))
                .putExtra(Intent.EXTRA_SHORTCUT_NAME, getString(R.string.shortcut_checkClipboard))
                .putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE,
                        Intent.ShortcutIconResource.fromContext(this, R.mipmap.clipboard_launcher)));
    }

    private void open(String link) {
        PackageUtils.startActivity(
                new Intent()
                        .setAction(Intent.ACTION_SEND)
                        .putExtra(Intent.EXTRA_TEXT, link)
                        .setType("text/plain")
                        .setPackage(getPackageName()),
                R.string.toast_noApp,
                this);
    }

    private Set<String> getLinksFromClipboard() {
        var clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null)
            return Collections.emptySet();

        var primaryClip = clipboard.getPrimaryClip();
        if (primaryClip == null || primaryClip.getItemCount() < 1)
            return Collections.emptySet();

        return AndroidUtils.getLinksFromText(primaryClip.getItemAt(0).coerceToText(this));
    }

    /** The Quick Settings tile, just a shortcut to the activity above */
    public static class ShortcutsTile extends TileService {

        @SuppressLint("StartActivityAndCollapseDeprecated")
        @Override
        public void onClick() {
            super.onClick();
            var intent = new Intent(this, ShortcutsActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startActivityAndCollapse(PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_IMMUTABLE));
            } else {
                startLegacyActivityAndCollapse(intent);
            }
        }

        @SuppressWarnings("deprecation")
        @SuppressLint("StartActivityAndCollapseDeprecated")
        private void startLegacyActivityAndCollapse(Intent intent) {
            startActivityAndCollapse(intent);
        }
    }
}
