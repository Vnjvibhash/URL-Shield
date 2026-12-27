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

import android.net.Uri;
import android.net.UrlQuerySanitizer;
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
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils.Supplier;
import com.asvk.urlshield.utilities.methods.UrlUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** This module shows all parts of the url decoded */
public class UriPartsModule extends AModuleData {

    @Override
    public String getId() {
        return "uriparts";
    }

    @Override
    public int getName() {
        return R.string.mParts_name;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new UriPartsDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new DescriptionConfig(R.string.mParts_desc);
    }
}

class UriPartsDialog extends AModuleDialog {

    private LinearLayout box;
    private final List<String> expandedGroups = new ArrayList<>();

    public UriPartsDialog(MainDialog dialog) {
        super(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.dialog_parts;
    }

    @Override
    public void onInitialize(View views) {
        box = views.findViewById(R.id.box);
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        box.removeAllViews();

        var uri = Uri.parse(urlData.url);
        var urlQuerySanitizer = new UrlQuerySanitizer();
        if (uri.getEncodedQuery() != null) {
            urlQuerySanitizer.setAllowUnregisteredParamaters(true);
            urlQuerySanitizer.setUnregisteredParameterValueSanitizer(v -> v);
            urlQuerySanitizer.parseQuery(uri.getEncodedQuery().replace("%", "%25"));
        }

        if (uri.getAuthority() != null || uri.getScheme() != null) {
            var domain = addGroup(R.string.mParts_domain, -1, null);
            addPart(R.string.mParts_scheme, uri.getScheme(), domain, null);
            addPart(R.string.mParts_userInfo, uri.getUserInfo(), domain, null);
            addPart(R.string.mParts_host, uri.getHost(), domain, null);
            addPart(R.string.mParts_port, uri.getPort() != -1 ? String.valueOf(uri.getPort()) : null, domain, null);
        }

        var pathSegments = uri.getPathSegments();
        if (!pathSegments.isEmpty()) {
            var paths = addGroup(R.string.mParts_paths, pathSegments.size(), uri.buildUpon().path(null));
            for (var i = 0; i < pathSegments.size(); i++) {
                int removeI = i;
                addPart("/", pathSegments.get(i), paths, () -> {
                    var builder = uri.buildUpon();
                    builder.path(null);
                    for (int newI = 0; newI < pathSegments.size(); newI++) {
                        if (newI != removeI)
                            builder.appendPath(pathSegments.get(newI));
                    }
                    return builder.build().toString();
                });
            }
        }

        var parameters = urlQuerySanitizer.getParameterList();
        if (!parameters.isEmpty()) {
            var queries = addGroup(R.string.mParts_parameters, parameters.size(), uri.buildUpon().query(null));
            for (var i = 0; i < parameters.size(); i++) {
                int removeI = i;
                addPart(UrlUtils.decode(parameters.get(i).mParameter), UrlUtils.decode(parameters.get(i).mValue),
                        queries, () -> {
                            var builder = uri.buildUpon();
                            builder.query(null);
                            for (var newI = 0; newI < parameters.size(); newI++) {
                                if (newI != removeI)
                                    builder.appendQueryParameter(UrlUtils.decode(parameters.get(newI).mParameter),
                                            UrlUtils.decode(parameters.get(newI).mValue));
                            }
                            return builder.build().toString();
                        });
            }
        }

        if (uri.getFragment() != null) {
            var fragment = addGroup(R.string.mParts_fragment, -1, uri.buildUpon().fragment(null));
            addPart("#", uri.getFragment(), fragment, null);
        }

        setVisibility(box.getChildCount() > 0);
    }

    private LinearLayout addGroup(int name, int size, Uri.Builder onDelete) {
        var title = Inflater.inflate(R.layout.uri_part, box);
        title.findViewById(R.id.key).setVisibility(View.GONE);

        var name_view = title.<TextView>findViewById(R.id.value);
        String label = size <= -1
                ? getActivity().getString(name)
                : String.format(Locale.ROOT, "%s (%d)", getActivity().getString(name), size);
        name_view.setText(label);
        AndroidUtils.setAsClickable(name_view);

        var delete_view = title.<Button>findViewById(R.id.delete);
        if (onDelete == null)
            delete_view.setVisibility(View.GONE);
        else
            delete_view.setOnClickListener(v -> setUrl(onDelete.build().toString()));

        var groupId = getActivity().getResources().getResourceEntryName(name);
        var group = Inflater.<LinearLayout>inflate(R.layout.dialog_parts, box);
        group.setVisibility(expandedGroups.contains(groupId) ? View.VISIBLE : View.GONE);
        AndroidUtils.toggleableListener(
                title,
                v -> JavaUtils.toggleContains(expandedGroups, groupId),
                v -> {
                    group.setVisibility(expandedGroups.contains(groupId) ? View.VISIBLE : View.GONE);
                    name_view.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            expandedGroups.contains(groupId) ? R.drawable.arrow_down : R.drawable.arrow_right, 0, 0, 0);
                });

        return group;
    }

    private void addPart(int name, String value, LinearLayout container, Supplier<String> onDelete) {
        addPart(getActivity().getString(name), value, container, onDelete);
    }

    private void addPart(String name, String value, LinearLayout container, Supplier<String> onDelete) {
        if (value == null)
            return;
        var part = Inflater.inflate(R.layout.uri_part, container);

        var key_view = part.<TextView>findViewById(R.id.key);
        key_view.setText(name.isEmpty() ? getActivity().getString(R.string.mParts_empty) : name);
        if (!name.isEmpty())
            key_view.setOnLongClickListener(longTapToCopy);

        var value_view = part.<TextView>findViewById(R.id.value);
        value_view.setText(value);
        AndroidUtils.setAsClickable(value_view);
        value_view.setOnClickListener(v -> setUrl(value));
        value_view.setOnLongClickListener(longTapToCopy);

        var delete_view = part.<Button>findViewById(R.id.delete);
        if (onDelete != null) {
            delete_view.setOnClickListener(v -> setUrl(onDelete.get()));
        } else {
            delete_view.setVisibility(View.GONE);
        }
    }

    private final View.OnLongClickListener longTapToCopy = v -> {
        AndroidUtils.copyToClipboard(getActivity(), R.string.mParts_copy, ((TextView) v).getText().toString());
        return true;
    };
}
