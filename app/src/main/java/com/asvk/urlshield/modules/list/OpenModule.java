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

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.ModulesActivity;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.modules.AutomationRules;
import com.asvk.urlshield.modules.companions.CTabs;
import com.asvk.urlshield.modules.companions.Flags;
import com.asvk.urlshield.modules.companions.Incognito;
import com.asvk.urlshield.modules.companions.LastOpened;
import com.asvk.urlshield.modules.companions.ShareUtility;
import com.asvk.urlshield.modules.companions.Size;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.generics.GenericPref.EnumerationPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.methods.PackageUtils;
import com.asvk.urlshield.utilities.wrappers.IntentApp;
import com.asvk.urlshield.utilities.wrappers.RejectionDetector;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * This module contains open, browser-selector, ctabs, incognito, copy and share
 * buttons
 */
public class OpenModule extends AModuleData {

    public static BoolPref CLOSEOPEN_PREF(Context cntx) {
        return new BoolPref("open_closeopen", true, cntx);
    }

    public static BoolPref NOREFERRER_PREF(Context cntx) {
        return new BoolPref("open_noReferrer", false, cntx);
    }

    public static BoolPref REJECTED_PREF(Context cntx) {
        return new BoolPref("open_rejected", true, cntx);
    }

    public static EnumerationPref<Size> ICONSIZE_PREF(Context cntx) {
        return new EnumerationPref<>("open_iconsize", Size.NORMAL, Size.class, cntx);
    }

    @Override
    public String getId() {
        return "open";
    }

    @Override
    public int getName() {
        return R.string.mOpen_name;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new OpenDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new OpenConfig(cntx);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<AutomationRules.Automation<AModuleDialog>> getAutomations() {
        return (List<AutomationRules.Automation<AModuleDialog>>) (List<?>) OpenDialog.AUTOMATIONS;
    }
}

class OpenDialog extends AModuleDialog {

    static final List<AutomationRules.Automation<OpenDialog>> AUTOMATIONS = List.of(
            new AutomationRules.Automation<>("open", R.string.auto_open, (dialog, args) -> {
                var component = args.optString("component");
                var packageName = args.optString("package");
                if (component.isEmpty() && packageName.isEmpty())
                    dialog.openUrl(0);
                else
                    dialog.openUrl(
                            component.isEmpty() ? null : ComponentName.unflattenFromString(component),
                            packageName.isEmpty() ? null : packageName);
            }),
            new AutomationRules.Automation<>("share", R.string.auto_share, dialog -> dialog.shareUtility.shareUrl()),
            new AutomationRules.Automation<>("copy", R.string.auto_copy, dialog -> dialog.shareUtility.copyUrl()),
            new AutomationRules.Automation<>("ctabs", R.string.auto_ctabs, dialog -> dialog.cTabs.setState(true)),
            new AutomationRules.Automation<>("incognito", R.string.auto_incognito,
                    dialog -> dialog.incognito.setState(true)),
            new AutomationRules.Automation<>("close", R.string.auto_close, dialog -> dialog.getActivity().finish()));

    private final BoolPref closeOpenPref;
    private final BoolPref noReferrerPref;
    private final BoolPref rejectedPref;
    private final EnumerationPref<Size> iconSizePref;

    private final LastOpened lastOpened;
    private final CTabs cTabs;
    private final Incognito incognito;
    private final RejectionDetector rejectionDetector;
    private final ShareUtility.Dialog shareUtility;

    private List<IntentApp> intentApps;
    private int selectedIndex = 0;
    private Button btn_open;
    private ImageView browserIcon;
    private ImageButton btn_openWith;
    private View openParent;
    private Menu menu;
    private PopupMenu popup;

    public OpenDialog(MainDialog dialog) {
        super(dialog);
        lastOpened = new LastOpened(dialog);
        cTabs = new CTabs(dialog);
        incognito = new Incognito(dialog);
        rejectionDetector = new RejectionDetector(dialog);
        shareUtility = new ShareUtility.Dialog(dialog);
        closeOpenPref = OpenModule.CLOSEOPEN_PREF(dialog);
        noReferrerPref = OpenModule.NOREFERRER_PREF(dialog);
        rejectedPref = OpenModule.REJECTED_PREF(dialog);
        iconSizePref = OpenModule.ICONSIZE_PREF(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.dialog_open;
    }

    @Override
    public void onInitialize(View views) {
        var intent = getActivity().getIntent();

        cTabs.initFrom(intent, views.findViewById(R.id.ctabs));
        incognito.initFrom(intent, views.findViewById(R.id.mode_incognito));

        openParent = views.findViewById(R.id.open_parent);
        browserIcon = views.findViewById(R.id.browser_icon);
        btn_open = views.findViewById(R.id.open);
        btn_open.setOnClickListener(v -> openUrl(selectedIndex));

        btn_openWith = views.findViewById(R.id.open_with);
        btn_openWith.setOnClickListener(v -> showList());
        AndroidUtils.longTapForDescription(btn_openWith);

        popup = new PopupMenu(getActivity(), btn_open);
        popup.setOnMenuItemClickListener(item -> {
            selectApp(item.getItemId());
            return true;
        });
        menu = popup.getMenu();

        shareUtility.onInitialize(views);
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        updateSpinner(urlData.url);
    }

    /** Populates the spinner with the apps that can open it, in preference order */
    private void updateSpinner(String url) {
        selectedIndex = 0;
        intentApps = IntentApp.getOtherPackages(new Intent(Intent.ACTION_VIEW, Uri.parse(url)), getActivity());

        if (noReferrerPref.get()) {
            var referrer = AndroidUtils.getReferrer(getActivity());
            JavaUtils.removeIf(intentApps, ri -> Objects.equals(ri.getPackage(), referrer));
        }

        if (rejectedPref.get() && Intent.ACTION_VIEW.equals(getActivity().getIntent().getAction())) {
            var rejected = rejectionDetector.getPrevious(url);
            JavaUtils.removeIf(intentApps, ri -> Objects.equals(ri.getComponent(), rejected));
        }

        if (intentApps.isEmpty()) {
            btn_open.setText(R.string.mOpen_noapps);
            btn_open.setCompoundDrawables(null, null, null, null);
            browserIcon.setImageResource(R.drawable.default_browser);
            AndroidUtils.setEnabled(openParent, false);
            btn_open.setEnabled(false);
            btn_openWith.setVisibility(View.GONE);
            return;
        }

        lastOpened.sort(intentApps, getUrl());

        AndroidUtils.setEnabled(openParent, true);
        btn_open.setEnabled(true);
        selectApp(0);

        menu.clear();
        if (intentApps.size() == 1) {
            btn_openWith.setVisibility(View.GONE);
        } else {
            btn_openWith.setVisibility(View.VISIBLE);
            for (int i = 0; i < intentApps.size(); i++) {
                var label = intentApps.get(i).getLabel(getActivity());
                menu.add(Menu.NONE, i, i, label);
            }
        }
    }

    private void selectApp(int index) {
        if (intentApps == null || index < 0 || index >= intentApps.size())
            return;
        selectedIndex = index;
        var app = intentApps.get(index);
        var label = getActivity().getString(R.string.mOpen_with, app.getLabel(getActivity()));
        btn_open.setText(label);
        btn_open.setCompoundDrawables(app.getIcon(getActivity(), iconSizePref.get()), null, null, null);
        selectBrowserIcon(app);
    }

    private void selectBrowserIcon(IntentApp app) {
        var pkg = app.getPackage().toLowerCase(Locale.ROOT);
        var label = app.getLabel(getActivity()).toString().toLowerCase(Locale.ROOT);

        if (pkg.startsWith("com.android.chrome") || pkg.startsWith("com.chrome.") || label.contains("chrome")) {
            browserIcon.setImageResource(R.drawable.chrome);
        } else if (pkg.startsWith("com.microsoft.emmx") || pkg.startsWith("com.microsoft.bing")
                || label.contains("edge") || label.contains("bing")) {
            browserIcon.setImageResource(R.drawable.ms_edge);
        } else if (pkg.startsWith("com.opera.") || label.contains("opera")) {
            browserIcon.setImageResource(R.drawable.opera);
        } else if (pkg.startsWith("org.mozilla.") || label.contains("firefox")) {
            browserIcon.setImageResource(R.drawable.firefox);
        } else {
            var icon = app.getIcon(getActivity(), Size.BIG);
            if (icon != null) {
                browserIcon.setImageDrawable(icon);
            } else {
                browserIcon.setImageResource(R.drawable.default_browser);
            }
        }
    }

    private void openUrl(int index) {
        if (intentApps == null || index < 0 || index >= intentApps.size())
            return;
        var chosenComponent = intentApps.get(index).getComponent();

        lastOpened.prefer(chosenComponent, intentApps, getUrl());
        openUrl(chosenComponent, null);
    }

    private void openUrl(ComponentName component, String packageName) {
        var intent = new Intent(getActivity().getIntent());
        if (Intent.ACTION_VIEW.equals(intent.getAction())) {
            intent.setData(Uri.parse(getUrl()));
        } else {
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getUrl()));
        }
        intent.setComponent(component);
        intent.setPackage(packageName);

        cTabs.apply(intent);
        incognito.apply(intent);
        Flags.applyGlobalFlags(intent, this);

        if (component != null)
            rejectionDetector.markAsOpen(getUrl(), component);

        PackageUtils.startActivity(intent, R.string.toast_noApp, getActivity());

        if (closeOpenPref.get()) {
            this.getActivity().finish();
        }
    }

    private void showList() {
        popup.show();
    }
}

class OpenConfig extends AModuleConfig {

    public OpenConfig(ModulesActivity activity) {
        super(activity);
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_open;
    }

    @Override
    public void onInitialize(View views) {
        CTabs.PREF(getActivity()).attachToSpinner(views.findViewById(R.id.ctabs_pref), null);
        Incognito.PREF(getActivity()).attachToSpinner(views.findViewById(R.id.incognito_pref), null);
        OpenModule.CLOSEOPEN_PREF(getActivity()).attachToSwitch(views.findViewById(R.id.closeopen_pref));
        OpenModule.NOREFERRER_PREF(getActivity()).attachToSwitch(views.findViewById(R.id.noReferrer));
        OpenModule.REJECTED_PREF(getActivity()).attachToSwitch(views.findViewById(R.id.rejected));
        LastOpened.PERDOMAIN_PREF(getActivity()).attachToSwitch(views.findViewById(R.id.perDomain));
        OpenModule.ICONSIZE_PREF(getActivity()).attachToSpinner(views.findViewById(R.id.iconsize_pref), null);

        ShareUtility.onInitializeConfig(views, getActivity());
    }
}
