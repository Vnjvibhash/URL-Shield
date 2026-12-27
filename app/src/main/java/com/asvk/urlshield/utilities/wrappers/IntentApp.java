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

package com.asvk.urlshield.utilities.wrappers;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.util.Pair;

import com.asvk.urlshield.modules.companions.Size;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Represents a way to open something (A wrapper of {@link ResolveInfo}) */
public class IntentApp {

    /**
     * Returns a list of packages that can open an intent, removing this app from
     * the list.
     */
    public static List<IntentApp> getOtherPackages(Intent baseIntent, Context cntx) {
        var resolveInfos = cntx.getPackageManager().queryIntentActivities(baseIntent, PackageManager.MATCH_ALL);

        var intentApps = new ArrayList<IntentApp>();
        for (var resolveInfo : resolveInfos) {
            if (!resolveInfo.activityInfo.packageName.equals(cntx.getPackageName())) {
                intentApps.add(new IntentApp(resolveInfo));
            }
        }
        return intentApps;
    }

    /* ------------------- wrapper ------------------- */

    private final ResolveInfo resolveInfo;
    private static final Map<ComponentName, CharSequence> labelsCache = new HashMap<>();
    private static final Map<Pair<ComponentName, Integer>, Drawable> iconsCache = new HashMap<>();

    private IntentApp(ResolveInfo resolveInfo) {
        this.resolveInfo = resolveInfo;
    }

    /** Returns the package only */
    public String getPackage() {
        return resolveInfo.activityInfo.packageName;
    }

    /** Returns the component (package + class) */
    public ComponentName getComponent() {
        return new ComponentName(resolveInfo.activityInfo.packageName, resolveInfo.activityInfo.name);
    }

    /** Returns the label, cached */
    public CharSequence getLabel(Context activity) {
        var component = getComponent();
        if (!labelsCache.containsKey(component)) {
            labelsCache.put(component, resolveInfo.loadLabel(activity.getPackageManager()));
        }
        return labelsCache.get(component);
    }

    /** Returns the drawable, cached */
    public Drawable getIcon(Context activity, Size size) {
        var dp = switch (size) {
            case NONE -> 0;
            case SMALL -> 10;
            case NORMAL -> 20;
            case BIG -> 30;
        };
        if (dp == 0)
            return null;

        var cacheKey = Pair.create(getComponent(), dp);
        if (!iconsCache.containsKey(cacheKey)) {
            var dim = Math.round(dp * activity.getResources().getDisplayMetrics().density);
            var icon = resolveInfo.loadIcon(activity.getPackageManager());
            icon.setBounds(0, 0, dim, dim);
            iconsCache.put(cacheKey, icon);
        }
        return iconsCache.get(cacheKey);
    }

    @Override
    public String toString() {
        return "IntentApp{" + resolveInfo + '}';
    }
}
