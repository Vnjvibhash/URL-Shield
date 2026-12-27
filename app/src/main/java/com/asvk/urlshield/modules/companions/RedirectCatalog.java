/*
 *
 *   Created by VnjVibhash on 2/21/24, 10:32 AM
 *   Copyright Ⓒ 2024. All rights reserved Ⓒ 2024 http://vivekajee.in/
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

import android.app.Activity;
import android.content.Context;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.generics.JsonCatalog;

import org.json.JSONException;
import org.json.JSONObject;

public class RedirectCatalog extends JsonCatalog {

    public RedirectCatalog(Activity cntx) {
        super(cntx, "redirect", R.string.mRedir_json);
    }

    @Override
    public JSONObject buildBuiltIn(Context cntx) throws JSONException {
        return new JSONObject()
                .put("x ➔ twitter", new JSONObject()
                        .put("from", "x.com")
                        .put("to", "twitter.com")
                        .put("auto", false)
                )
                .put("old reddit", new JSONObject()
                        .put("from", "www.reddit.com")
                        .put("to", "old.reddit.com")
                        .put("auto", false)
                );
    }
}
