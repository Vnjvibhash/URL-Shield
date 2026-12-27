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

package com.asvk.urlshield.activities;

import static android.util.TypedValue.COMPLEX_UNIT_SP;
import static android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.AndroidSettings;
import com.asvk.urlshield.utilities.generics.GenericPref.FloatPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.LocaleUtils;

import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.Objects;

/** Activity for editing a json */
public class JsonEditorActivity extends Activity {

    public static FloatPref EDITOR_SIZE(float defaultValue, Context cntx) {
        return new FloatPref("jsonPref_size", defaultValue, cntx);
    }

    public static final String EXTRA_CLASS = "data";
    private static final int INDENT_SPACES = 2;

    private JsonEditorInterface provider;
    private TextView editor;
    private ViewGroup info;
    private FloatPref editorSizePref;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleUtils.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidSettings.setTheme(this, false);
        setContentView(R.layout.activity_json_editor);
        setTitle(R.string.json_editor);
        AndroidUtils.configureUp(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(PRIORITY_DEFAULT, this::handleBack);
        }

        try {
            var className = getIntent().getStringExtra(EXTRA_CLASS);
            provider = Class.forName(Objects.requireNonNull(className))
                    .asSubclass(JsonEditorInterface.class)
                    .getConstructor(Activity.class)
                    .newInstance(this);
        } catch (Exception e) {
            AndroidUtils.assertError("Unable to instantiate the JsonEditorInterface", e);
            Toast.makeText(this, R.string.invalid, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        info = findViewById(R.id.info);
        AndroidUtils.limitHeight(info);
        this.<TextView>findViewById(R.id.description).setText(provider.getEditorDescription());

        editor = findViewById(R.id.data);
        editor.setText(noFailToString(provider.getJson()));

        editorSizePref = EDITOR_SIZE(getEditorTextSizeSp(), this);
        editor.setTextSize(COMPLEX_UNIT_SP, editorSizePref.get());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.activity_json_editor, menu);
        AndroidUtils.fixMenuIconColor(menu.findItem(R.id.menu_format), this);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            handleBack();
        } else if (id == R.id.menu_format) {
            format();
        } else if (id == R.id.menu_save) {
            save();
        } else if (id == R.id.menu_discard) {
            discard();
        } else if (id == R.id.menu_reset) {
            reset();
        } else if (id == R.id.menu_show_info) {
            item.setChecked(!item.isChecked());
            info.setVisibility(item.isChecked() ? View.VISIBLE : View.GONE);
        } else if (id == R.id.menu_bigger) {
            changeFontSize(2);
        } else if (id == R.id.menu_smaller) {
            changeFontSize(-2);
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    @SuppressWarnings("deprecation")
    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        handleBack();
    }

    private void handleBack() {
        JSONObject currentData;
        try {
            currentData = fixJsonObjectConstructor(editor.getText().toString());
        } catch (JSONException e) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.invalid)
                    .setMessage(R.string.json_ignore)
                    .setPositiveButton(R.string.json_discard_close, (dialog, which) -> finish())
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            return;
        }

        if (Objects.equals(noFailToString(currentData), noFailToString(provider.getJson()))) {
            finish();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.save)
                .setMessage(R.string.json_save)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    var result = provider.saveJson(currentData);
                    if (result == null) {
                        finish();
                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle(R.string.invalid)
                                .setMessage(getString(R.string.json_save_error, result))
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    }
                })
                .setNeutralButton(R.string.discard, (dialog, which) -> finish())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void format() {
        try {
            editor.setText(fixJsonObjectConstructor(editor.getText().toString()).toString(INDENT_SPACES));
        } catch (JSONException e) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.invalid)
                    .setMessage(R.string.json_format_error)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        }
    }

    private void discard() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.discard)
                .setMessage(R.string.json_discard)
                .setPositiveButton(R.string.discard,
                        (dialog, which) -> editor.setText(noFailToString(provider.getJson())))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void reset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset)
                .setMessage(R.string.json_reset)
                .setPositiveButton(R.string.reset,
                        (dialog, which) -> editor.setText(noFailToString(provider.getBuiltInJson())))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void save() {
        String result;
        try {
            result = provider.saveJson(fixJsonObjectConstructor(editor.getText().toString()));
        } catch (JSONException e) {
            result = getString(R.string.json_format_error);
        }

        if (result != null) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.invalid)
                    .setMessage(getString(R.string.json_save_error, result))
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        }
    }

    private void changeFontSize(int delta) {
        var newSize = getEditorTextSizeSp() + delta;
        editor.setTextSize(newSize);
        editorSizePref.set(newSize);
    }

    private float getEditorTextSizeSp() {
        var metrics = getResources().getDisplayMetrics();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return TypedValue.deriveDimension(COMPLEX_UNIT_SP, editor.getTextSize(), metrics);
        }
        var fontScale = getResources().getConfiguration().fontScale;
        return editor.getTextSize() / (metrics.density * fontScale);
    }

    private static String noFailToString(JSONObject content) {
        try {
            return content.toString(INDENT_SPACES);
        } catch (JSONException e) {
            return content.toString();
        }
    }

    private static JSONObject fixJsonObjectConstructor(String content) throws JSONException {
        var tokener = new JSONTokener(content);
        var object = new JSONObject(tokener);
        if (tokener.nextClean() != '\0')
            throw new JSONException("The input contains elements after the object");
        return object;
    }
}
