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

package com.asvk.urlshield.utilities;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.util.Log;

import com.asvk.urlshield.R;
import com.asvk.urlshield.fragments.ResultCodeInjector;
import com.asvk.urlshield.utilities.generics.GenericPref.EnumerationPref;

public interface AndroidSettings {

    /* ------------------- day/light theme ------------------- */

    /** The theme setting */
    enum Theme implements Enums.IdEnum, Enums.StringEnum {
        DEFAULT(0, R.string.deviceDefault),
        DARK(1, R.string.spin_darkTheme),
        LIGHT(2, R.string.spin_lightTheme),
        ;

        private final int id;
        private final int string;

        Theme(int id, int string) {
            this.id = id;
            this.string = string;
        }

        @Override
        public int getId() {
            return id;
        }

        @Override
        public int getStringResource() {
            return string;
        }
    }

    /** The theme pref */
    static EnumerationPref<Theme> THEME_PREF(Context cntx) {
        return new EnumerationPref<>("dayNight", Theme.DEFAULT, Theme.class, cntx);
    }

    /** Sets the theme (light/dark mode) to an activity */
    static void setTheme(Context activity, boolean dialog) {
        activity.setTheme(switch (THEME_PREF(activity).get()) {
            case DEFAULT -> {
                if (!dialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    yield R.style.ActivityThemeDayNight;
                }

                // explicit light mode (uiMode=NIGHT_NO) or dark mode/device default
                if ((activity.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_NO)
                    yield dialog ? R.style.DialogThemeLight : R.style.ActivityThemeLight;
                else
                    yield dialog ? R.style.DialogThemeDark : R.style.ActivityThemeDark;
            }
            case DARK -> dialog ? R.style.DialogThemeDark : R.style.ActivityThemeDark;
            case LIGHT -> dialog ? R.style.DialogThemeLight : R.style.ActivityThemeLight;
        });
    }

    /* ------------------- reloading ------------------- */

    String RELOAD_EXTRA = "reloaded";
    int RELOAD_RESULT_CODE = Activity.RESULT_FIRST_USER;

    /** destroys and recreates the activity (to apply changes) and marks it */
    static void reload(Activity cntx) {
        Log.d("SETTINGS", "reloading");
        cntx.getIntent().putExtra(RELOAD_EXTRA, true); // keep data
        cntx.recreate();
    }

    /**
     * Returns true if the activity was reloaded (with
     * {@link AndroidSettings#reload}) and clears the flag
     */
    static boolean wasReloaded(Activity cntx) {
        var intent = cntx.getIntent();
        var reloaded = intent.getBooleanExtra(RELOAD_EXTRA, false);
        intent.removeExtra(RELOAD_EXTRA);
        return reloaded;
    }

    /**
     * Registers an activity result to reload if the launched activity is marked as
     * reloading using {@link AndroidSettings#markForReloading(Activity)}
     */
    static int registerForReloading(ResultCodeInjector resultCodeInjector, Activity cntx) {
        return resultCodeInjector.registerActivityResult((resultCode, data) -> {
            if (resultCode == RELOAD_RESULT_CODE) {
                AndroidSettings.reload(cntx);
            }
        });
    }

    /**
     * Makes the activity that launched this one to reload, if registered with
     * {@link AndroidSettings#registerForReloading(ResultCodeInjector, Activity)}
     */
    static void markForReloading(Activity cntx) {
        cntx.setResult(RELOAD_RESULT_CODE);
    }
}
