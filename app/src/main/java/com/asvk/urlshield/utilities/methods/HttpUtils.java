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

package com.asvk.urlshield.utilities.methods;

import static java.util.Collections.emptyMap;

import android.util.Pair;

import com.asvk.urlshield.utilities.methods.JavaUtils.Consumer;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

/** HttpUtils class contains methods related to URL requests. */
public class HttpUtils {
    public static final int CONNECT_TIMEOUT = 5000;

    /** GETs an URL and returns the content as a string. */
    public static String readFromUrl(String url) throws IOException {
        return readFromUrl(url, emptyMap()).second;
    }

    /** GETs an URL and returns the response code and content as a string. */
    public static Pair<Integer, String> readFromUrl(String url, Map<String, String> headers) throws IOException {
        var conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(CONNECT_TIMEOUT);
        for (var header : headers.entrySet()) {
            conn.setRequestProperty(header.getKey(), header.getValue());
        }

        return Pair.create(conn.getResponseCode(), StreamUtils.inputStream2String(
                conn.getResponseCode() >= 200 && conn.getResponseCode() < 300
                        ? conn.getInputStream()
                        : conn.getErrorStream()
        ));
    }

    /** GETs an URL and streams its lines. */
    public static void streamFromUrl(String url, Consumer<String> consumer) throws IOException {
        var connection = new URL(url).openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT);
        StreamUtils.consumeLines(connection.getInputStream(), consumer);
    }
}
