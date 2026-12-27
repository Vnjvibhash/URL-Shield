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

package com.asvk.urlshield.utilities.wrappers;

import android.content.Context;
import android.net.Uri;

import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.StreamUtils;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;

/** Utility class to manage loading zips */
public class ZipReader implements Closeable {
    private final ZipFile zip;
    private File cacheFile;

    /** Opens a zip from a uri */
    public ZipReader(Uri uri, Context cntx) throws IOException {
        cacheFile = new File(cntx.getCacheDir(), "ZipReader");
        try {
            AndroidUtils.copyUri2File(uri, cacheFile, cntx);
            zip = new ZipFile(cacheFile);
        } catch (IOException e) {
            cacheFile.delete();
            cacheFile = null;
            throw e;
        }
    }

    /** Returns the content of file as string */
    public String getFileString(String name) throws IOException {
        var entry = zip.getEntry(name);
        return entry != null ? StreamUtils.inputStream2String(zip.getInputStream(entry)) : null;
    }

    /** Return the content of a file as stream */
    public void getFileStream(String name, OutputStream out) throws IOException {
        try (var in = zip.getInputStream(zip.getEntry(name))) {
            StreamUtils.inputStream2OutputStream(in, out);
        }
    }

    /** Returns the list of files from a particular folder */
    public List<String> fileNames(String folder) {
        var fileNames = new ArrayList<String>();
        var zipEntries = zip.entries();
        while (zipEntries.hasMoreElements()) {
            var name = zipEntries.nextElement().getName();
            if (name.startsWith(folder))
                fileNames.add(name);
        }
        return fileNames;
    }

    @Override
    public void close() throws IOException {
        if (zip != null)
            zip.close();
        if (cacheFile != null)
            cacheFile.delete();
    }
}
