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

package com.asvk.urlshield.url;

import com.asvk.urlshield.modules.AModuleDialog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Manages an url and extra data associated with it
 */
public class UrlData {

    // ------------------- url -------------------

    public final String url;

    public UrlData(String url) {
        this.url = url == null ? "" : url;
    }

    // ------------------- optional data -------------------

    /** The module that triggered this data (null if internal) */
    public AModuleDialog trigger;

    /**
     * If set, the module that triggers the update will be notified (all callbacks)
     */
    public boolean triggerOwn = true;

    public UrlData dontTriggerOwn() {
        triggerOwn = false;
        return this;
    }

    /** If set, the url will not be changed (future setUrl calls will be ignored) */
    public boolean disableUpdates = false;

    public UrlData disableUpdates() {
        disableUpdates = true;
        return this;
    }

    // ------------------- extra data -------------------

    private final LinkedHashMap<String, String> extraData = new LinkedHashMap<>(); // keeps order

    /**
     * saves a key-value data, will be kept with automatic updates (but not with
     * manual ones)
     */
    public UrlData putData(String key, String value) {
        extraData.put(key, value);
        return this;
    }

    /**
     * gets a key-value data, those set on this update or previous automatic ones
     */
    public String getData(String key) {
        return extraData.get(key);
    }

    /** Returns all entries with a given prefix, in insertion order */
    public List<String> getDataByPrefix(String prefix) {
        var entries = new ArrayList<String>();
        for (var entry : extraData.entrySet()) {
            if (entry.getKey().startsWith(prefix))
                entries.add(entry.getValue());
        }
        return entries;
    }

    /**
     * adds all data from the parameter into this object. Keeps insertion order
     * [...urlData.extraData,...this.extraData]
     */
    public void mergeData(UrlData urlData) {
        var thisExtraData = new LinkedHashMap<>(extraData);
        extraData.clear();
        extraData.putAll(urlData.extraData);
        extraData.putAll(thisExtraData);
    }

    @Override
    public String toString() {
        return "UrlData{" + "url='" + url + '\'' +
                ", trigger=" + trigger +
                ", triggerOwn=" + triggerOwn +
                ", disableUpdates=" + disableUpdates +
                ", extraData=" + extraData +
                '}';
    }
}
