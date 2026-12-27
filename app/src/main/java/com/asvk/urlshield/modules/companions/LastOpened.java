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

import android.content.ComponentName;
import android.content.Context;

import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.generics.GenericPref.IntPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.wrappers.IntentApp;

import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Manages a list of last opened apps, for priority purposes */
public class LastOpened {

    public static BoolPref PERDOMAIN_PREF(Context cntx) {
        return new BoolPref("lastOpen_perDomain", false, cntx);
    }

    private static final int MAX = 3;
    private static final String PREFIX = "opened %s %s";
    private final BoolPref perDomainPref;
    private final Context cntx;

    public LastOpened(Context cntx) {
        this.cntx = cntx;
        perDomainPref = PERDOMAIN_PREF(cntx);
    }

    /** Sorts an existing list of [intentApps] with the preferred order */
    public void sort(List<IntentApp> intentApps, String url) {
        Collections.sort(intentApps,
                (from, another) -> comparePrefer(from.getComponent(), another.getComponent(), url));
    }

    /** Marks the [prefer] component as preferred over [others]. */
    public void prefer(ComponentName prefer, List<IntentApp> others, String url) {
        for (var other : others) {
            prefer(prefer, other.getComponent(), 1, url);
        }
    }

    private void prefer(ComponentName prefer, ComponentName other, int amount, String url) {
        if (prefer.equals(other))
            return;

        if (prefer.compareTo(other) > 0) {
            prefer(other, prefer, -amount, url);
            return;
        }

        IntPref pref = getPref(prefer, other, url);
        pref.set(JavaUtils.clamp(-MAX, pref.get() - amount, MAX));
    }

    private int comparePrefer(ComponentName from, ComponentName another, String url) {
        if (from.compareTo(another) > 0) {
            return -comparePrefer(another, from, url);
        }
        return getPref(from, another, url).get();
    }

    private IntPref getPref(ComponentName left, ComponentName right, String url) {
        String prefName = String.format(Locale.ROOT, PREFIX, left.flattenToShortString(), right.flattenToShortString());
        if (perDomainPref.get()) {
            prefName = getDomain(url) + " " + prefName;
        }
        return new IntPref(prefName, 0, cntx);
    }

    private String getDomain(String url) {
        try {
            var domainParts = Arrays.asList(new URL(url).getHost().split("\\."));
            return String.join(".", domainParts.size() <= 1 ? domainParts
                    : domainParts.subList(domainParts.size() - 2, domainParts.size()));
        } catch (Exception e) {
            AndroidUtils.assertError("Unable to parse domain", e);
            return "";
        }
    }
}
