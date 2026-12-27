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

package com.asvk.urlshield.utilities.generics;

import android.app.Activity;
import android.content.Context;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.JsonEditorInterface;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.wrappers.InternalFile;

import org.json.JSONException;
import org.json.JSONObject;

/** Represents a generic catalog */
public abstract class JsonCatalog implements JsonEditorInterface {

    private final Activity cntx;
    private final InternalFile custom;
    private final String editorDescription;

    public JsonCatalog(Activity cntx, String fileName, int editorDescription) {
        this(cntx, fileName, cntx.getString(editorDescription));
    }

    public JsonCatalog(Activity cntx, String fileName, String editorDescription) {
        this.cntx = cntx;
        this.editorDescription = editorDescription;
        custom = new InternalFile(fileName, cntx);
    }

    /** Returns the current catalog */
    public JSONObject getCatalog() {
        try {
            String content = custom.get();
            if (content != null)
                return new JSONObject(content);
        } catch (JSONException ignored) {
        }

        return getBuiltIn();
    }

    /** Gets the builtin catalog */
    public JSONObject getBuiltIn() {
        try {
            return buildBuiltIn(cntx);
        } catch (JSONException e) {
            AndroidUtils.assertError("Unable to get builtIn catalog", e);
            return new JSONObject();
        }
    }

    /** Builds the builtIn catalog */
    public abstract JSONObject buildBuiltIn(Context cntx) throws JSONException;

    /** Saves a json as new catalog */
    public boolean save(JSONObject content) {
        if (content.toString().equals(getBuiltIn().toString())) {
            custom.delete();
            return true;
        }
        return custom.set(content.toString());
    }

    @Override
    public JSONObject getJson() {
        return getCatalog();
    }

    @Override
    public JSONObject getBuiltInJson() {
        return getBuiltIn();
    }

    @Override
    public String saveJson(JSONObject data) {
        return save(data) ? null : cntx.getString(R.string.invalid);
    }

    @Override
    public String getEditorDescription() {
        return editorDescription;
    }

    /** Displays a generic editor for json content. */
    public void showEditor() {
        showEditor(cntx);
    }
}
