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

import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils.Consumer;
import com.asvk.urlshield.utilities.methods.StreamUtils;

import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Represents an internal file, can be modified
 */
public class InternalFile {
    private final String fileName;
    private final Context cntx;

    public InternalFile(String fileName, Context cntx) {
        this.fileName = fileName;
        this.cntx = cntx;
    }

    /** Returns the content, null if the file doesn't exist or can't be read */
    public String get() {
        try {
            return StreamUtils.inputStream2String(cntx.openFileInput(fileName));
        } catch (IOException ignored) {
            return null;
        }
    }

    /** Streams the lines */
    public void stream(Consumer<String> function) {
        try {
            StreamUtils.consumeLines(cntx.openFileInput(fileName), function);
        } catch (IOException ignored) {
            // do nothing
        }
    }

    /** Sets a new file content */
    public boolean set(String content) {
        if (content.equals(get())) {
            return true;
        }

        try (FileOutputStream fos = cntx.openFileOutput(fileName, Context.MODE_PRIVATE)) {
            fos.write(content.getBytes(UTF_8));
            return true;
        } catch (IOException e) {
            AndroidUtils.assertError("Unable to store file content", e);
            return false;
        }
    }

    /** Deletes the file */
    public void delete() {
        cntx.deleteFile(fileName);
    }
}
