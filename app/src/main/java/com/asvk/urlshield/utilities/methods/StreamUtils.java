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

package com.asvk.urlshield.utilities.methods;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.asvk.urlshield.utilities.methods.JavaUtils.Consumer;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/** Generic utilities related to streams (urls, strings, bytes...) */
public interface StreamUtils {

    /**
     * Reads an input stream and returns its content as a string. The stream is
     * closed afterwards.
     */
    static String inputStream2String(InputStream is) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() != 0)
                    sb.append("\n");
                sb.append(line);
            }
            return sb.toString();
        }
    }

    /**
     * Reads an input stream and transfers its content to a file. The stream is NOT
     * closed.
     */
    static void inputStream2File(InputStream in, File file) throws IOException {
        try (var out = new FileOutputStream(file)) {
            inputStream2OutputStream(in, out);
        }
    }

    /**
     * Reads an input stream and transfers its content to an output stream. The
     * streams are NOT closed.
     */
    static void inputStream2OutputStream(InputStream in, OutputStream out) throws IOException {
        var buffer = new byte[10240];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
    }

    /** Reads an input stream and streams its lines. */
    static void consumeLines(InputStream is, Consumer<String> function) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                function.accept(line);
            }
        } catch (IOException e) {
            AndroidUtils.assertError("Unable to consume stream", e);
        }
    }

    /** Returns the SHA-256 hash of a string. */
    static String sha256(String string) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(string.getBytes(UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest)
                hex.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            AndroidUtils.assertError("this should never happen, all Androids must support sha-256", e);
            return "";
        }
    }
}
