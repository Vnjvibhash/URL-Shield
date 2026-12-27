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

package com.asvk.urlshield.activities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.AndroidSettings;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.LocaleUtils;
import com.asvk.urlshield.utilities.methods.PackageUtils;

import java.util.Locale;

public class TestActivity extends Activity {

    private EditText url;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleUtils.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidSettings.setTheme(this, false);
        setContentView(R.layout.activity_test);
        setTitle(R.string.test);
        AndroidUtils.configureUp(this);

        url = findViewById(R.id.uri);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void checkURL(View view) {
        var input = url.getText().toString().trim();
        var lower = input.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            input = "https://" + input;
        }

        if (Patterns.WEB_URL.matcher(input).matches() || AndroidUtils.EVERY_URL_PATTERN.matcher(input).matches()) {
            PackageUtils.startActivity(
                    new Intent(Intent.ACTION_VIEW, Uri.parse(input)).setPackage(getPackageName()),
                    R.string.toast_noApp,
                    this
            );
        } else {
            url.setError(getString(R.string.error_invalid_url));
        }
    }

    public void openSample(View view) {
        PackageUtils.startActivity(
                new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.sample_url))).setPackage(getPackageName()),
                R.string.toast_noApp,
                this
        );
    }
}
