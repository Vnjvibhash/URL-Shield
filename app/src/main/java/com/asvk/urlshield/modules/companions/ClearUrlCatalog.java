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

package com.asvk.urlshield.modules.companions;

import static com.asvk.urlshield.utilities.methods.AndroidUtils.getStringWithPlaceholder;

import android.app.Activity;
import android.app.AlertDialog;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.JsonEditorInterface;
import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.generics.GenericPref.LongPref;
import com.asvk.urlshield.utilities.generics.GenericPref.StringPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.HttpUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.methods.StreamUtils;
import com.asvk.urlshield.utilities.wrappers.AssetFile;
import com.asvk.urlshield.utilities.wrappers.InternalFile;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Manages the local catalog with the ClearURLs rules */
public class ClearUrlCatalog implements JsonEditorInterface {

    private final InternalFile custom;
    private final AssetFile builtIn;
    private static final int AUTOUPDATE_PERIOD = 7 * 24 * 60 * 60 * 1000;

    private final StringPref catalogURL;
    private final StringPref hashURL;
    private final BoolPref autoUpdate;
    private final LongPref lastUpdate;
    private final LongPref lastCheck;
    private final BoolPref lastAuto;

    private final Activity cntx;

    public ClearUrlCatalog(Activity cntx) {
        this.cntx = cntx;
        custom = new InternalFile("clearUrlCatalog", cntx);
        builtIn = new AssetFile("data.minify.json", cntx);
        catalogURL = new StringPref("clearurl_catalogURL", "https://rules2.clearurls.xyz/data.minify.json", cntx);
        hashURL = new StringPref("clearurl_hashURL", "https://rules2.clearurls.xyz/rules.minify.hash", cntx);
        autoUpdate = new BoolPref("clearurl_autoUpdate", false, cntx);
        lastUpdate = new LongPref("clearurl_lastUpdate", /* data.minify.json-timestamp */1798344536000L/*
                                                                                                        * data.minify.
                                                                                                        * json-timestamp
                                                                                                        */, cntx);
        lastCheck = new LongPref("clearurl_lastCheck", -1L, cntx);
        lastAuto = new BoolPref("clearurl_lastAuto", false, cntx);

        updateIfNecessary();
    }

    /** Returns the catalog content */
    public JSONObject getCatalog() {
        String internal = custom.get();
        if (internal != null)
            return JavaUtils.toJson(internal);
        return getBuiltIn();
    }

    /** Returns the built-in catalog */
    public JSONObject getBuiltIn() {
        String builtInContent = this.builtIn.get();
        if (builtInContent != null)
            return JavaUtils.toJson(builtInContent);
        return JavaUtils.toJson("{\"providers\":{}}");
    }

    /**
     * Parses and returns the providers from the catalog
     */
    public static List<Pair<String, JSONObject>> getRules(Activity cntx) {
        try {
            List<Pair<String, JSONObject>> rules = new ArrayList<>();
            ClearUrlCatalog clearUrlCatalog = new ClearUrlCatalog(cntx);
            JSONObject json = clearUrlCatalog.getCatalog();

            for (String provider : JavaUtils.toList(json.keys())) {
                JSONObject providerData = json.getJSONObject(provider);
                for (String rule : JavaUtils.toList(providerData.keys())) {
                    rules.add(Pair.create(rule, providerData.getJSONObject(rule)));
                }
            }
            return rules;
        } catch (JSONException e) {
            AndroidUtils.assertError(e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private enum Result {
        UP_TO_DATE,
        UPDATED,
        ERROR
    }

    private Result setRules(JSONObject rules, boolean merge) {
        if (merge) {
            try {
                JSONObject merged = getCatalog();
                for (String key : JavaUtils.toList(rules.keys())) {
                    merged.put(key, rules.getJSONObject(key));
                }
                rules = merged;
            } catch (JSONException e) {
                AndroidUtils.assertError("Invalid JSON while trying to set rules", e);
                return Result.ERROR;
            }
        }
        String content = rules.toString();

        if (content.equals(getCatalog().toString())) {
            return Result.UP_TO_DATE;
        }

        if (content.equals(getBuiltIn().toString())) {
            clear();
            return Result.UPDATED;
        }

        return custom.set(content) ? Result.UPDATED : Result.ERROR;
    }

    /** Deletes the custom catalog, built-in one will be returned afterwards */
    public void clear() {
        custom.delete();
        lastUpdate.clear();
        lastCheck.clear();
        lastAuto.clear();
    }

    /** Show the rules editor dialog */
    public void showEditor() {
        showEditor(cntx);
    }

    @Override
    public JSONObject getJson() {
        return getCatalog();
    }

    @Override
    public JSONObject getBuiltInJson() {
        return getBuiltIn();
    }

    @Override
    public String saveJson(JSONObject data) {
        if (setRules(data, false) != Result.ERROR) {
            return null;
        } else {
            return cntx.getString(R.string.invalid);
        }
    }

    @Override
    public String getEditorDescription() {
        return getStringWithPlaceholder(cntx, R.string.mClear_editor, R.string.clearRules_url);
    }

    /** Show the updater dialog */
    public void showUpdater() {
        View views = cntx.getLayoutInflater().inflate(R.layout.config_clearurls_updater, null);

        catalogURL.attachToEditText(views.findViewById(R.id.catalog_URL));
        hashURL.attachToEditText(views.findViewById(R.id.hash_URL));
        autoUpdate.attachToSwitch(views.findViewById(R.id.autoUpdate));

        TextView txt_check = views.findViewById(R.id.last_check);
        TextView txt_update = views.findViewById(R.id.last_update);
        Runnable update = () -> {
            String checkText = AndroidUtils.formatMillis(lastCheck.get(), cntx)
                    + (lastAuto.get() ? " [" + cntx.getString(R.string.auto) + "]" : "");
            txt_check.setText(checkText);
            txt_update.setText(AndroidUtils.formatMillis(lastUpdate.get(), cntx));
        };
        update.run();

        AlertDialog dialog = new AlertDialog.Builder(cntx)
                .setView(views)
                .setPositiveButton(R.string.mClear_updateNow, null)
                .setNeutralButton(R.string.mClear_restore, null)
                .setCancelable(true)
                .show();

        AndroidUtils.setSoftInputResize(dialog, false);

        Button updateNow = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        updateNow.setOnClickListener(v -> {
            updateNow.setEnabled(false);
            new Thread(() -> {
                lastAuto.set(false);
                int toast = _updateCatalog();

                cntx.runOnUiThread(() -> {
                    updateNow.setEnabled(true);
                    update.run();
                    Toast.makeText(cntx, toast, Toast.LENGTH_SHORT).show();
                });
            }).start();
        });
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            catalogURL.clear();
            hashURL.clear();
            dialog.dismiss();
            showUpdater();
        });
    }

    private void updateIfNecessary() {
        if (autoUpdate.get() && lastUpdate.get() + AUTOUPDATE_PERIOD < System.currentTimeMillis()) {
            new Thread(() -> {
                lastAuto.set(true);
                int toast = _updateCatalog();
                Log.d("UPDATE", cntx.getString(toast));
            }).start();
        }
    }

    private int _updateCatalog() {
        long now = System.currentTimeMillis();
        lastCheck.set(now);

        String rawRules;
        try {
            rawRules = HttpUtils.readFromUrl(catalogURL.get());
        } catch (IOException e) {
            AndroidUtils.assertError("Unable to get remote catalog", e);
            return R.string.mClear_urlError;
        }

        if (!hashURL.get().trim().isEmpty()) {
            String hash;
            try {
                hash = HttpUtils.readFromUrl(hashURL.get()).trim();
            } catch (IOException e) {
                AndroidUtils.assertError("Unable to fetch remote hash", e);
                return R.string.mClear_hashError;
            }

            if (!StreamUtils.sha256(rawRules).equalsIgnoreCase(hash)) {
                return R.string.mClear_hashMismatch;
            }
        }

        JSONObject json;
        try {
            json = new JSONObject(rawRules);
        } catch (JSONException e) {
            AndroidUtils.assertError("Unable to parse remote JSON", e);
            return R.string.invalid;
        }

        return switch (setRules(json, true)) {
            case UPDATED -> {
                lastUpdate.set(now);
                yield R.string.mClear_updated;
            }
            case UP_TO_DATE -> R.string.mClear_upToDate;
            case ERROR -> R.string.invalid;
        };
    }
}
