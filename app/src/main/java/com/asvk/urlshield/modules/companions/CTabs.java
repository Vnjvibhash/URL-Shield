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
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.generics.GenericPref.EnumerationPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;

/**
 * Manages Custom Tabs toggle and extras.
 */
public class CTabs {

    private static final String EXTRA = "android.support.customtabs.extra.SESSION";
    private static final String EXTRA_OPTOUT = "android.support.customtabs.extra.user_opt_out";

    public static EnumerationPref<OnOffConfig> PREF(Context cntx) {
        return new EnumerationPref<>("open_ctabs", OnOffConfig.AUTO, OnOffConfig.class, cntx);
    }

    private final EnumerationPref<OnOffConfig> pref;
    private boolean state = false;
    private ImageButton button;

    public CTabs(Context cntx) {
        pref = PREF(cntx);
    }

    /** Initialization from a given intent and a button to toggle */
    public void initFrom(Intent intent, ImageButton button) {
        this.button = button;
        state = switch (pref.get()) {
            case AUTO, HIDDEN -> intent.hasExtra(CTabs.EXTRA);
            case DEFAULT_ON, ALWAYS_ON -> true;
            case DEFAULT_OFF, ALWAYS_OFF -> false;
        };
        var visible = switch (pref.get()) {
            case AUTO, DEFAULT_ON, DEFAULT_OFF -> true;
            case HIDDEN, ALWAYS_ON, ALWAYS_OFF -> false;
        };

        if (visible) {
            AndroidUtils.longTapForDescription(button);
            button.setOnClickListener(v -> setState(!state));
            setState(state);
            button.setVisibility(View.VISIBLE);
        } else {
            button.setVisibility(View.GONE);
        }
    }

    /** Sets the cTabs state */
    public void setState(boolean state) {
        this.state = state;
        button.setImageResource(state ? R.drawable.ctabs_on : R.drawable.ctabs_off);
    }

    /** applies the setting to a given intent */
    public void apply(Intent intent) {
        if (state && !intent.hasExtra(CTabs.EXTRA)) {
            Bundle extras = new Bundle();
            extras.putBinder(CTabs.EXTRA, null);
            intent.putExtras(extras);
        }

        if (!state && intent.hasExtra(CTabs.EXTRA)) {
            intent.removeExtra(CTabs.EXTRA);
        }

        if (state && intent.hasExtra(EXTRA_OPTOUT)) {
            intent.removeExtra(EXTRA_OPTOUT);
        }
    }
}
