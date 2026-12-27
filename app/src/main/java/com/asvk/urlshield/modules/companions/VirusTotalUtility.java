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

import static android.util.Base64.NO_PADDING;
import static android.util.Base64.NO_WRAP;
import static android.util.Base64.URL_SAFE;

import android.content.Context;
import android.util.Base64;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.wrappers.Connection;

import org.json.JSONException;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/** Class that manages the VirusTotal v3 API connection */
public class VirusTotalUtility {

    private static final String URLS_ENDPOINT = "https://www.virustotal.com/api/v3/urls";
    private static final String USERS_ENDPOINT = "https://www.virustotal.com/api/v3/users";
    public static final String HEADER_KEY = "x-apikey";

    /** Returns the username whose owner is the provided key */
    public static String getUser(String key) {
        var result = Connection.to(USERS_ENDPOINT + "/" + key)
                .addHeader(HEADER_KEY, key)
                .acceptJson()
                .connect()
                .getResultAsJson();
        if (result == null)
            return null;
        try {
            return result.getJSONObject("data").getString("id");
        } catch (JSONException e) {
            AndroidUtils.assertError("Unable to parse virustotal user response", e);
            return null;
        }
    }

    public static class InternalResponse {
        public String error;
        public int detectionsPositive;
        public int detectionsTotal;
        public String date;
        public String scanUrl;
        public String info;
        public String debugData;
    }

    /** Returns the analysis of an url, or null if the analysis is in progress */
    public static InternalResponse scanUrl(String urlToScan, String key, Context cntx) {
        var encodedUrl = Base64.encodeToString(urlToScan.getBytes(), NO_PADDING | NO_WRAP | URL_SAFE);
        var connection = Connection.to(URLS_ENDPOINT + "/" + encodedUrl)
                .addHeader(HEADER_KEY, key)
                .acceptJson()
                .connect();

        if (connection.getStatusCode() == 404) {
            return analyzeUrl(urlToScan, key, cntx);
        }

        var result = new InternalResponse();
        var response = connection.getResultAsJson();
        if (response == null || connection.getStatusCode() != 200) {
            result.error = cntx.getString(R.string.mVT_error);
            return result;
        }

        try {
            result.debugData = response.toString(2);
            result.scanUrl = "https://www.virustotal.com/gui/url/" + encodedUrl;

            var attributes = response.getJSONObject("data").getJSONObject("attributes");

            if (!attributes.has("last_analysis_date")) {
                return null;
            }

            var stats = attributes.getJSONObject("last_analysis_stats");
            result.detectionsPositive = stats.optInt("malicious", 0)
                    + stats.optInt("suspicious", 0);
            result.detectionsTotal = stats.optInt("undetected", 0)
                    + stats.optInt("harmless", 0);
            result.date = DateFormat.getInstance().format(new Date(attributes.getLong("last_analysis_date") * 1000));

            var info = new StringBuilder();
            info.append(cntx.getString(R.string.mVt_title)).append(" ").append(attributes.optString("title"))
                    .append("\n");
            info.append(cntx.getString(R.string.mVt_finalUrl)).append(" ")
                    .append(attributes.optString("last_final_url")).append("\n");
            info.append(cntx.getString(R.string.mVt_reputation)).append(" ").append(attributes.optString("reputation"))
                    .append("\n");

            var votes = attributes.optJSONObject("total_votes");
            if (votes != null) {
                info.append(cntx.getString(R.string.mVt_votes)).append(" +").append(votes.optInt("harmless"))
                        .append(" / -").append(votes.optInt("malicious")).append("\n");
            }

            var categories = attributes.optJSONObject("categories");
            if (categories != null && categories.length() > 0) {
                info.append(cntx.getString(R.string.mVt_categories)).append("\n");
                for (var engine : JavaUtils.toList(categories.keys())) {
                    var category = categories.getString(engine);
                    info.append(" - ").append(category).append(" (").append(engine).append(")\n");
                }
            }

            var results = attributes.getJSONObject("last_analysis_results");
            var none = true;
            if (results.length() > 0) {
                info.append(cntx.getString(R.string.mVt_detections));
                for (var k : JavaUtils.toList(results.keys())) {
                    var engine = results.getJSONObject(k);
                    if (List.of("malicious", "suspicious").contains(engine.getString("category"))) {
                        info.append("\n - ").append(engine.getString("result")).append(" (")
                                .append(engine.getString("engine_name")).append(")");
                        none = false;
                    }
                }
            }
            if (none)
                info.append(" ").append(cntx.getString(R.string.none));

            result.info = info.toString();
            result.error = null;
        } catch (JSONException e) {
            AndroidUtils.assertError("Can't parse VirusTotal response", e);
            result.error = cntx.getString(R.string.mVT_error);
        }

        return result;
    }

    private static InternalResponse analyzeUrl(String urlToScan, String key, Context cntx) {
        var code = Connection.to(URLS_ENDPOINT)
                .addHeader(HEADER_KEY, key)
                .acceptJson()
                .postFormUrlEncoded(Map.of("url", urlToScan))
                .getStatusCode();

        if (code != 200) {
            var result = new InternalResponse();
            result.error = cntx.getString(R.string.mVT_error);
            return result;
        }

        return null;
    }
}
