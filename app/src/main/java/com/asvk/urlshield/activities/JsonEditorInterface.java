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

package com.asvk.urlshield.activities;

import static com.asvk.urlshield.activities.JsonEditorActivity.EXTRA_CLASS;

import android.content.Context;
import android.content.Intent;

import org.json.JSONObject;

/**
 * If a class implements this, it will be able to show a JSON editor.
 * IMPORTANT! The class must also have a constructor with a single Activity
 * parameter.
 */
public interface JsonEditorInterface {

    /** Should return the currently saved json */
    JSONObject getJson();

    /** Should return the built-in json */
    JSONObject getBuiltInJson();

    /**
     * Should save a json. Return null if all ok, a message string to display if not
     */
    String saveJson(JSONObject data);

    /** The description string to show in the editor */
    String getEditorDescription();

    /** Displays a generic editor for json content. */
    default void showEditor(Context cntx) {
        cntx.startActivity(new Intent(cntx, JsonEditorActivity.class)
                .putExtra(EXTRA_CLASS, this.getClass().getName()));
    }
}
