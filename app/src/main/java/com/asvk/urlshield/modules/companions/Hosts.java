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

import android.app.Activity;
import android.app.AlertDialog;
import android.util.Log;
import android.util.Pair;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.generics.JsonCatalog;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.HttpUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils.Function;
import com.asvk.urlshield.utilities.wrappers.InternalFile;
import com.asvk.urlshield.utilities.wrappers.ProgressDialog;

import org.json.JSONException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

/** Represents and manages the hosts data */
public class Hosts {

    private final HostsCatalog data;

    private static final char SEPARATOR = '\t';
    private static final int FILES = 128;
    public static final String PREFIX = "hosts_";

    private final HashMap<Integer, HashMap<String, Pair<String, String>>> buckets = new HashMap<>();
    private final Activity cntx;

    public Hosts(Activity cntx) {
        this.cntx = cntx;
        data = new HostsCatalog(cntx);
    }

    /** Builds the hosts database (asks first) */
    public void build(boolean showEditor, Runnable onFinished) {
        var builder = new AlertDialog.Builder(cntx)
                .setTitle(R.string.mHosts_buildTitle)
                .setMessage(R.string.mHosts_buildDesc)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok,
                        (dialog, which) -> ProgressDialog.run(cntx, R.string.mHosts_buildProgress, progress -> {
                            progress.setMessage(cntx.getString(R.string.mHosts_buildInit));
                            _build(progress, onFinished);
                        }));

        if (showEditor)
            builder
                    .setNeutralButton(R.string.json_editor, (dialog, which) -> data.showEditor());

        builder.show();
    }

    /** @see JsonCatalog#showEditor() */
    public void showEditor() {
        data.showEditor();
    }

    private void _build(ProgressDialog progress, Runnable onFinished) {
        var catalog = data.getCatalog();

        var fileNames = getFileNames();
        progress.setMessage(cntx.getString(R.string.mHosts_buildClear));
        progress.setMax(fileNames.size());
        for (var fileName : fileNames) {
            cntx.deleteFile(fileName);
            progress.increaseProgress();
        }

        Log.d("HOSTS", "Building mapping");
        progress.setMax(catalog.length());
        for (var label : JavaUtils.toList(catalog.keys())) {
            try {
                var entry = catalog.getJSONObject(label);
                if (!entry.optBoolean("enabled", true))
                    continue;
                var color = entry.optString("color", "-");
                var replace = entry.optBoolean("replace", true);
                if (entry.has("file")) {
                    var file = entry.optString("file");
                    progress.setMessage(cntx.getString(R.string.mHosts_buildDownload, label, file));
                    Log.d("HOSTS", "Downloading " + file);
                    HttpUtils.streamFromUrl(file, line -> {
                        var parts = line.replaceAll("#.*", "").trim().split("\\s+");
                        for (int i = 1; i < parts.length; i++) {
                            add(parts[i], Pair.create(label, color), replace);
                        }
                        if (parts.length == 1)
                            add(parts[0], Pair.create(label, color), replace);
                    });
                }
                if (entry.has("hosts")) {
                    var hosts = entry.getJSONArray("hosts");
                    for (int i = 0; i < hosts.length(); i++) {
                        add(hosts.getString(i), Pair.create(label, color), replace);
                    }
                }
            } catch (JSONException | IOException e) {
                AndroidUtils.assertError("Exception while trying to build database from entry", e);
            }
            progress.increaseProgress();
        }

        progress.setMessage(cntx.getString(R.string.mHosts_buildSave));
        progress.setMax(buckets.size());
        for (var bucket : buckets.entrySet()) {
            var builder = new StringBuilder();
            for (var entry : bucket.getValue().entrySet()) {
                builder.append(entry.getKey().replace(SEPARATOR, ' '))
                        .append(SEPARATOR)
                        .append(entry.getValue().first.replace(SEPARATOR, ' '))
                        .append(SEPARATOR)
                        .append(entry.getValue().second.replace(SEPARATOR, ' '))
                        .append("\n");
            }

            progress.increaseProgress();

            Log.d("HOSTS", "Creating entries " + bucket.getValue().size());
            new InternalFile(PREFIX + bucket.getKey(), cntx)
                    .set(builder.toString());
        }

        Log.d("HOSTS", "Built: " + size() + " entries");
        progress.dismiss();
        cntx.runOnUiThread(() -> {
            if (onFinished != null)
                onFinished.run();
        });
    }

    public boolean isUninitialized() {
        return buckets.isEmpty() && getFileNames().isEmpty();
    }

    public Pair<String, String> contains(String host) {
        var contains = containsExact(host);
        if (contains != null)
            return contains;
        if (!host.contains("."))
            return null;
        return contains(host.split("\\.", 2)[1]);
    }

    public Pair<String, String> containsExact(String host) {
        return getBucket(host, key -> {
            var values = new HashMap<String, Pair<String, String>>();
            new InternalFile(PREFIX + key, cntx).stream(line -> {
                var elements = line.split(String.valueOf(SEPARATOR), 3);
                if (elements.length == 3)
                    values.put(elements[0], Pair.create(elements[1], elements[2]));
            });
            return values;
        }).get(host);
    }

    private ArrayList<String> getFileNames() {
        var files = new ArrayList<String>();
        for (var fileName : cntx.fileList()) {
            if (fileName.startsWith(PREFIX))
                files.add(fileName);
        }
        return files;
    }

    public int size() {
        var s = 0;
        for (var value : buckets.values()) {
            s += value.size();
        }
        return s;
    }

    private void add(String host, Pair<String, String> data, boolean replace) {
        var bucket = getBucket(host, k -> new HashMap<>());
        if (replace || !bucket.containsKey(host))
            bucket.put(host, data);
    }

    private HashMap<String, Pair<String, String>> getBucket(String value,
            Function<Integer, HashMap<String, Pair<String, String>>> compute) {
        var hash = Math.floorMod(value.hashCode(), FILES);
        var bucket = buckets.get(hash);
        if (bucket == null) {
            bucket = compute.apply(hash);
            buckets.put(hash, bucket);
        }
        return bucket;
    }
}
