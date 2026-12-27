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

package com.asvk.urlshield.utilities.methods;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.util.Log;

import com.asvk.urlshield.BuildConfig;
import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.generics.GenericPref.StringPref;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Utilities related to translations */
public interface LocaleUtils {

    String DEFAULT_LOCALE_TAG = "en";

    /** Returns a locale for the given tag (language[-country[-variant]]) */
    static Locale parseLocale(String locale) {
        if (locale == null || locale.isEmpty())
            return null;
        try {
            var parts = locale.split("-");
            var builder = new Locale.Builder().setLanguage(parts[0]);
            if (parts.length > 1 && !parts[1].isEmpty())
                builder.setRegion(parts[1]);
            if (parts.length > 2 && !parts[2].isEmpty())
                builder.setVariant(parts[2]);
            return builder.build();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Returns a configuration object for the given locale (splitting disabled in
     * app/build.gradle)
     */
    @SuppressLint("AppBundleLocaleChanges")
    static Configuration getConfig(Locale locale) {
        var config = new Configuration();
        config.setLocale(locale);
        return config;
    }

    /** The locale pref */
    static StringPref LOCALE_PREF(Context cntx) {
        return new StringPref("locale", "", cntx);
    }

    /**
     * Applies the configured locale to a base context (use from attachBaseContext).
     */
    @SuppressLint("AppBundleLocaleChanges")
    static Context applyLocale(Context base) {
        var locale = parseLocale(LOCALE_PREF(base).get());
        if (locale == null)
            return base;
        var config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(locale);
        return base.createConfigurationContext(config);
    }

    /** Container for a locale with a given name */
    class AvailableLocale {
        public final String tag;
        public final String name;

        public AvailableLocale(String tag, String name) {
            this.tag = tag;
            this.name = name;
        }

        public AvailableLocale(String name) {
            this.tag = "";
            this.name = name;
        }

        @Override
        public String toString() {
            return name + (tag.isEmpty() ? "" : " (" + tag + ")");
        }
    }

    /**
     * Returns the list of available/installed locales (plus a 'default' at the top)
     */
    static List<AvailableLocale> getLocales(Context cntx) {
        var available = new ArrayList<AvailableLocale>();

        var defaultLocaleName = getStringForLocale(R.string.locale, parseLocale(DEFAULT_LOCALE_TAG), cntx);
        available.add(new AvailableLocale(DEFAULT_LOCALE_TAG, defaultLocaleName));

        for (var tag : BuildConfig.LOCALES) {
            if (Objects.equals(tag, DEFAULT_LOCALE_TAG))
                continue;

            var locale = parseLocale(tag);
            var localeName = getStringForLocale(R.string.locale, locale, cntx);
            if (!Objects.equals(defaultLocaleName, localeName)) {
                available.add(new AvailableLocale(tag, localeName));
            } else {
                if (BuildConfig.DEBUG)
                    Log.d("LOCALE", "Locale " + tag + " is not present");
            }
        }
        Collections.sort(available, (a, b) -> a.toString().compareTo(b.toString()));
        available.add(0, new AvailableLocale(cntx.getString(R.string.deviceDefault)));
        return available;
    }

    /** returns a specific string in a specific locale */
    static String getStringForLocale(int id, Locale locale, Context cntx) {
        return cntx.createConfigurationContext(getConfig(locale)).getString(id);
    }
}
