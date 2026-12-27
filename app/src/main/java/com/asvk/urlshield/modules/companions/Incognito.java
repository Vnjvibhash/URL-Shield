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

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ImageButton;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.generics.GenericPref.EnumerationPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;

/** Manages the incognito feature */
public class Incognito {

    public static final String FIREFOX_EXTRA = "private_browsing_mode";
    public static final String CHROME_EXTRA = "androidx.browser.customtabs.extra.ENABLE_EPHEMERAL_BROWSING";

    public static EnumerationPref<OnOffConfig> PREF(Context cntx) {
        return new EnumerationPref<>("open_incognito", OnOffConfig.AUTO, OnOffConfig.class, cntx);
    }

    private final EnumerationPref<OnOffConfig> pref;
    private boolean state = false;
    private ImageButton button;

    public Incognito(Context cntx) {
        this.pref = PREF(cntx);
    }

    /** Initialization from a given intent and a button to toggle */
    public void initFrom(Intent intent, ImageButton button) {
        this.button = button;
        state = switch (pref.get()) {
            case DEFAULT_ON, ALWAYS_ON -> true;
            case DEFAULT_OFF, ALWAYS_OFF -> false;
            case HIDDEN, AUTO -> isIncognito(intent);
        };

        boolean visible = switch (pref.get()) {
            case ALWAYS_ON, ALWAYS_OFF, HIDDEN -> false;
            case DEFAULT_ON, DEFAULT_OFF, AUTO -> true;
        };
        if (visible) {
            button.setVisibility(View.VISIBLE);
            AndroidUtils.longTapForDescription(button);
            button.setOnClickListener(v1 -> setState(!state));
            setState(state);
        } else {
            button.setVisibility(View.GONE);
        }
    }

    /** Sets the incognito state */
    public void setState(boolean state) {
        this.state = state;
        button.setImageResource(state ? R.drawable.incognito : R.drawable.no_incognito);
    }

    /** applies the setting to a given intent */
    public void apply(Intent intent) {
        intent.putExtra(FIREFOX_EXTRA, state);
        intent.putExtra(CHROME_EXTRA, state);
    }

    private boolean isIncognito(Intent intent) {
        return intent.getBooleanExtra(FIREFOX_EXTRA, false)
                || intent.getBooleanExtra(CHROME_EXTRA, false);
    }
}
