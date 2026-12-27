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

package com.asvk.urlshield.modules.list;

import static android.graphics.Typeface.BOLD;
import static android.graphics.Typeface.ITALIC;
import static android.graphics.Typeface.MONOSPACE;
import static android.text.InputType.TYPE_TEXT_VARIATION_URI;
import static android.view.KeyEvent.ACTION_DOWN;
import static android.view.KeyEvent.KEYCODE_ENTER;
import static android.view.inputmethod.EditorInfo.IME_ACTION_DONE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.ModulesActivity;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;

/** This module shows the current url and allows manual editing */
public class TextInputModule extends AModuleData {

    public static BoolPref MONOSPACE_PREF(Context cntx) {
        return new BoolPref("text_monospace", true, cntx);
    }

    @Override
    public String getId() {
        return "text";
    }

    @Override
    public int getName() {
        return R.string.mInput_name;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new TextInputDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new TextInputConfig(cntx);
    }
}

class TextInputDialog extends AModuleDialog {

    private TextView txt_url;
    private BoolPref monospacePref;

    public TextInputDialog(MainDialog dialog) {
        super(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.dialog_text;
    }

    @Override
    public void onInitialize(View views) {
        monospacePref = TextInputModule.MONOSPACE_PREF(getActivity());

        txt_url = views.findViewById(R.id.url);
        if (monospacePref.get()) {
            txt_url.setTypeface(MONOSPACE);
        }

        AndroidUtils.setOnClickWithPositionListener(txt_url,
                cursor -> showEditor(txt_url.getOffsetForPosition(cursor.first, cursor.second)));

        txt_url.setOnLongClickListener(v -> {
            showEditor(-1);
            return true;
        });
    }

    public void showEditor(int position) {
        var editText = new EditText(getActivity());
        editText.setText(getUrl());
        editText.setImeOptions(IME_ACTION_DONE);
        editText.setInputType(TYPE_TEXT_VARIATION_URI);
        editText.setSingleLine(false);
        if (monospacePref.get())
            editText.setTypeface(MONOSPACE);
        if (position >= 0 && position <= editText.length())
            editText.setSelection(position);
        else
            editText.setSelection(0, editText.length());
        editText.requestFocus();

        DialogInterface.OnClickListener accept = (d,
                w) -> setUrl(new UrlData(editText.getText().toString()).disableUpdates());
        var dialog = new AlertDialog.Builder(getActivity())
                .setView(editText)
                .setPositiveButton(android.R.string.ok, accept)
                .setNegativeButton(android.R.string.cancel, null)
                .setCancelable(true)
                .create();

        AndroidUtils.setSoftInputResize(dialog, true);

        editText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == IME_ACTION_DONE
                    || (event != null && event.getAction() == ACTION_DOWN && event.getKeyCode() == KEYCODE_ENTER)) {
                accept.onClick(null, 0);
                dialog.dismiss();
                return true;
            }
            return false;
        });

        dialog.show();
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        txt_url.setText(getSpannableUriText(urlData.url));
    }

    private CharSequence getSpannableUriText(String rawUri) {
        var str = new SpannableStringBuilder(rawUri);

        try {
            var start = rawUri.indexOf("://");
            if (start != -1) {
                start += 3;
                var end = rawUri.indexOf("/", start);
                if (end == -1)
                    end = rawUri.length();

                var userinfo = rawUri.indexOf("@", start);
                if (userinfo != -1 && userinfo < end)
                    start = userinfo + 1;

                var port = rawUri.lastIndexOf(":", end);
                if (port != -1 && port > start)
                    end = port;

                str.setSpan(new StyleSpan(BOLD), start, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
        } catch (Exception e) {
            AndroidUtils.assertError("Unable to set host as bold", e);
        }

        try {
            var start = rawUri.indexOf("?");
            if (start == -1)
                start = rawUri.indexOf("#");
            if (start != -1) {
                str.setSpan(new StyleSpan(ITALIC), start, rawUri.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
        } catch (Exception e) {
            AndroidUtils.assertError("Unable to set query+fragment as italic", e);
        }

        return str;
    }
}

class TextInputConfig extends AModuleConfig {

    public TextInputConfig(ModulesActivity cntx) {
        super(cntx);
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_text;
    }

    @Override
    public void onInitialize(View views) {
        TextInputModule.MONOSPACE_PREF(getActivity()).attachToSwitch(views.findViewById(R.id.chk_monospace));
    }
}
