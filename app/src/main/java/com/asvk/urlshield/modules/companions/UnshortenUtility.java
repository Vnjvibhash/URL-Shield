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

import static com.asvk.urlshield.utilities.methods.JavaUtils.sUTF_8;

import com.asvk.urlshield.utilities.methods.HttpUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.Map;

/** Unshorten logic extracted from main class. */
public class UnshortenUtility {
    public record UnshortenResult(
            boolean success,
            String error,
            String finalUrl,
            int remainingCalls,
            int usageLimit) {
    }

    /**
     * Calls the unshorten api to unshorten [url]. Can be authenticated or
     * unauthenticated.
     */
    public static UnshortenResult unshort(String url, String token) throws IOException, JSONException {
        var response = new JSONObject(token.isEmpty()
                ? HttpUtils.readFromUrl("https://unshorten.me/json/" + URLEncoder.encode(url, sUTF_8))
                : HttpUtils.readFromUrl("https://unshorten.me/api/v2/unshorten?url=" + URLEncoder.encode(url, sUTF_8),
                        Map.of(
                                "Content-Type", "application/json",
                                "Authorization", "Token " + token)).second);

        var finalUrl = response.getString(token.isEmpty() ? "resolved_url" : "unshortened_url");
        var usageCount = Integer.parseInt(response.optString("usage_count", "0"));
        int usageLimit = 10;
        int remainingCalls = usageLimit - usageCount;
        var error = response.optString("error", response.toString());
        var success = response.getBoolean("success");

        try {
            remainingCalls = Integer.parseInt(response.optString("remaining_calls", ""));
            usageLimit = usageCount + remainingCalls;
        } catch (NumberFormatException ignore) {
        }

        return new UnshortenResult(
                success,
                error,
                finalUrl,
                remainingCalls,
                usageLimit);
    }
}
