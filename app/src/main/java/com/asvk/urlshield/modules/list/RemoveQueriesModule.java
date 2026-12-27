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

package com.asvk.urlshield.modules.list;

import static com.asvk.urlshield.utilities.methods.UrlUtils.decode;

import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.ModulesActivity;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.modules.DescriptionConfig;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.Inflater;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * This module removes queries "?foo=bar" from an url (deprecated in favor of UriPartsModule).
 */
public class RemoveQueriesModule extends AModuleData {

    @Override
    public String getId() {
        return "removeQueries";
    }

    @Override
    public int getName() {
        return R.string.mRemove_name;
    }

    @Override
    public boolean isEnabledByDefault() {
        return false;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new RemoveQueriesDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new DescriptionConfig(R.string.mRemove_desc);
    }
}

class RemoveQueriesDialog extends AModuleDialog {

    private TextView info;
    private Button remove;
    private LinearLayout box;

    public RemoveQueriesDialog(MainDialog dialog) {
        super(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.dialog_removequeries;
    }

    @Override
    public void onInitialize(View views) {
        info = views.findViewById(R.id.text);
        remove = views.findViewById(R.id.button);
        remove.setText(R.string.mRemove_all);
        box = views.findViewById(R.id.box);

        info.setOnClickListener(v -> {
            box.setVisibility(box.getVisibility() == View.GONE ? View.VISIBLE : View.GONE);
            updateMoreIndicator();
        });

        remove.setOnClickListener(v -> setUrl(new UrlParts(getUrl()).getUrlWithoutQueries()));
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        box.removeAllViews();
        UrlParts parts = new UrlParts(urlData.url);

        if (parts.queriesSize() == 0) {
            info.setText(R.string.mRemove_noQueries);
            remove.setEnabled(false);
            setVisibility(false);
        } else {
            info.setText(parts.queriesSize() == 1
                    ? getActivity().getString(R.string.mRemove_found1)
                    : getActivity().getString(R.string.mRemove_found, parts.queriesSize())
            );
            AndroidUtils.setAsClickable(info);
            remove.setEnabled(true);
            setVisibility(true);

            for (int i = 0; i < parts.queriesSize(); i++) {
                var button_text = Inflater.inflate(R.layout.button_text, box);

                var queryName = parts.getQueryName(i);
                var button = button_text.<Button>findViewById(R.id.button);
                button.setText(queryName.isEmpty()
                        ? getActivity().getString(R.string.mRemove_empty)
                        : getActivity().getString(R.string.mRemove_one, queryName)
                );
                var finalI = i;
                button.setOnClickListener(v -> setUrl(parts.getUrlWithoutQuery(finalI)));

                var queryValue = parts.getQueryValue(i);
                var text = button_text.<TextView>findViewById(R.id.text);
                text.setText(queryValue);
                AndroidUtils.setAsClickable(text);
                text.setOnClickListener(v -> setUrl(queryValue));
            }
        }

        updateMoreIndicator();
    }

    private void updateMoreIndicator() {
        info.setCompoundDrawablesRelativeWithIntrinsicBounds(
                box.getChildCount() == 0 ? 0
                        : box.getVisibility() == View.VISIBLE ? R.drawable.arrow_down
                        : R.drawable.arrow_right,
                0, 0, 0);
    }

    private static class UrlParts {
        private final String preQuery;
        private final List<String> queries = new ArrayList<>();
        private final String postQuery;

        public UrlParts(String url) {
            int iStart = url.indexOf("?");
            int iEnd = url.indexOf("#", iStart + 1);
            iEnd = iEnd == -1 ? url.length() : iEnd;

            preQuery = url.substring(0, iStart != -1 ? iStart : iEnd);
            if (iStart != -1) {
                queries.addAll(splitFix(url.substring(iStart + 1, iEnd), "&"));
            }
            postQuery = url.substring(iEnd);
        }

        public int queriesSize() {
            return queries.size();
        }

        public String getQueryName(int index) {
            return splitFix(queries.get(index), "=").get(0);
        }

        public String getQueryValue(int index) {
            var split = splitFix(queries.get(index), "=");
            if (split.size() <= 1) return "";
            return decode(split.get(1));
        }

        public String getUrlWithoutQuery(int index) {
            var sb = new StringBuilder();
            for (int i = 0; i < queries.size(); ++i)
                if (i != index)
                    sb.append(sb.length() == 0 ? "?" : "&").append(queries.get(i));
            sb.insert(0, preQuery);
            sb.append(postQuery);
            return sb.toString();
        }

        public String getUrlWithoutQueries() {
            return preQuery + postQuery;
        }
    }

    private static List<String> splitFix(String string, String regex) {
        String[] parts = (string + "#").split(regex);
        parts[parts.length - 1] = parts[parts.length - 1].substring(0, parts[parts.length - 1].length() - 1);
        return Arrays.asList(parts);
    }
}
