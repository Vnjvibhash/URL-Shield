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

import static java.nio.charset.StandardCharsets.UTF_8;

import android.content.Context;
import android.net.Uri;

import com.asvk.urlshield.utilities.methods.StreamUtils;

import java.io.Closeable;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Utility class to manage creating zips */
public class ZipWriter implements Closeable {

    private final ZipOutputStream zip;

    /** Creates a zip from a uri */
    public ZipWriter(Uri uri, Context cntx) throws FileNotFoundException {
        zip = new ZipOutputStream(cntx.getContentResolver().openOutputStream(uri));
    }

    /** Sets the zip comment */
    public void setComment(String comment) {
        zip.setComment(comment);
    }

    /** Adds a string as a file */
    public void addStringFile(String name, String content) throws IOException {
        var entry = new ZipEntry(name);
        zip.putNextEntry(entry);
        zip.write(content.getBytes(UTF_8));
    }

    /** Adds the content of a stream as a file. The stream is NOT closed */
    public void addStreamFile(String name, InputStream stream) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        StreamUtils.inputStream2OutputStream(stream, zip);
    }

    @Override
    public void close() throws IOException {
        if (zip != null)
            zip.close();
    }
}
