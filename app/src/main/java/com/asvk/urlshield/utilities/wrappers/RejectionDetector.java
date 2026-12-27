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

import android.app.Activity;
import android.content.ComponentName;

import com.asvk.urlshield.utilities.generics.GenericPref.ListStringPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Saves the component and time of the last opened url.
 * If it is requested again in a short amount of time, that component is
 * considered to 'reject' the url and is hidden.
 */
public class RejectionDetector {

    private static final long TIMEFRAME = 5000;
    private final ListStringPref rejectLast; // [openedTimeMillis, component, url]
    private final Activity cntx;

    public RejectionDetector(Activity cntx) {
        rejectLast = new ListStringPref("reject_last", "\n", 3, Collections.emptyList(), cntx);
        this.cntx = cntx;
    }

    /** Marks a url as opened from a component (at this moment) */
    public void markAsOpen(String url, ComponentName component) {
        rejectLast.set(List.of(Long.toString(System.currentTimeMillis()), component.flattenToString(), url));
    }

    /**
     * Returns the last component that opened the url if it happened within
     * TIMEFRAME
     * with the same url and referrer app; null otherwise.
     */
    public ComponentName getPrevious(String url) {
        try {
            var data = rejectLast.get();
            if (data.size() < 3)
                return null;

            var componentName = ComponentName.unflattenFromString(data.get(1));
            if (componentName == null)
                return null;

            return System.currentTimeMillis() - Long.parseLong(data.get(0)) < TIMEFRAME
                    && Objects.equals(data.get(2), url)
                    && Objects.equals(AndroidUtils.getReferrer(cntx), componentName.getPackageName())
                            ? componentName
                            : null;
        } catch (Exception ignore) {
            return null;
        }
    }
}
