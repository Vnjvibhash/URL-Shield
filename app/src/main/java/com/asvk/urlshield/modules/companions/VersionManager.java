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

import android.app.Activity;
import android.content.Context;

import com.asvk.urlshield.BuildConfig;
import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.TutorialActivity;
import com.asvk.urlshield.modules.AutomationRules;
import com.asvk.urlshield.utilities.generics.GenericPref;
import com.asvk.urlshield.utilities.generics.GenericPref.StringPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/** Manages the app version, to notify of updates */
public class VersionManager {

    private final StringPref lastVersion;

    public static StringPref LASTVERSION_PREF(Context cntx) {
        return new StringPref("changelog_lastVersion", null, cntx);
    }

    /** Check if the version must be updated */
    public static void check(Activity cntx) {
        new VersionManager(cntx);
    }

    /** Returns true iff [version] is newer than the current one */
    public static boolean isVersionNewer(String version) {
        if (BuildConfig.VERSION_NAME.equals(version))
            return false;

        var versionSplit = split(version);
        if (versionSplit.isEmpty())
            return true;
        var currentSplit = split(BuildConfig.VERSION_NAME);

        for (var i = 0; i < Math.min(versionSplit.size(), currentSplit.size()); i++) {
            var versionPart = versionSplit.get(i);
            var currentPart = currentSplit.get(i);

            if (versionPart < currentPart)
                return false;
            if (versionPart > currentPart)
                return true;
        }

        return versionSplit.size() > currentSplit.size();
    }

    public VersionManager(Activity cntx) {
        lastVersion = LASTVERSION_PREF(cntx);
        if (lastVersion.get() == null) {
            if (TutorialActivity.DONE(cntx).get())
                lastVersion.set("<2.12");
            else
                markSeen();
        }

        var prefs = GenericPref.getPrefs(cntx);

        try {
            var regex = prefs.getString("statusCode_autoCheck", "");
            if (!regex.isEmpty()) {
                var automationRules = new AutomationRules(cntx);
                var catalog = automationRules.getCatalog();
                var name = cntx.getString(R.string.mStatus_check);
                if (!catalog.has(name)) {
                    catalog.put(name, new JSONObject()
                            .put("regex", regex)
                            .put("action", "checkStatus"));
                }
                automationRules.save(catalog);
                prefs.edit().remove("statusCode_autoCheck").apply();
            }
        } catch (Exception e) {
            AndroidUtils.assertError("Unable to migrate statusCode_autoCheck to automation", e);
        }
    }

    /** returns true iff the app was updated since last time it was used */
    public boolean wasUpdated() {
        return !BuildConfig.VERSION_NAME.equals(lastVersion.get());
    }

    /** Marks the current version as seen */
    public void markSeen() {
        lastVersion.set(BuildConfig.VERSION_NAME);
    }

    private static final Pattern INTEGER_PATTERN = Pattern.compile("\\d+");

    private static List<Integer> split(String version) {
        if (version == null)
            return Collections.emptyList();
        var matcher = INTEGER_PATTERN.matcher(version);
        var parts = new ArrayList<Integer>();
        while (matcher.find())
            parts.add(Integer.parseInt(matcher.group()));
        return parts;
    }
}
