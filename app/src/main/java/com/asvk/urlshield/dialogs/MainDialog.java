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

package com.asvk.urlshield.dialogs;

import static com.asvk.urlshield.activities.SettingsActivity.SYNC_PROCESSTEXT_PREF;
import static com.asvk.urlshield.activities.SettingsActivity.WIDTH_PREF;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.ArrayMap;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.asvk.urlshield.BuildConfig;
import com.asvk.urlshield.R;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.modules.AutomationRules;
import com.asvk.urlshield.modules.ModuleManager;
import com.asvk.urlshield.modules.companions.GravityPref;
import com.asvk.urlshield.modules.companions.VersionManager;
import com.asvk.urlshield.modules.list.DrawerModule;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.AndroidSettings;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.Animations;
import com.asvk.urlshield.utilities.methods.Inflater;
import com.asvk.urlshield.utilities.methods.JavaUtils.Consumer;
import com.asvk.urlshield.utilities.methods.LocaleUtils;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The main dialog, when opening a url */
public class MainDialog extends Activity {

    private static final int MAX_UPDATES = 100;

    private AutomationRules automationRules;

    private final Map<AModuleDialog, List<View>> modules = new HashMap<>();
    public final Map<String, String> globalData = new HashMap<>();
    private final Map<String, Consumer<JSONObject>> automations = new ArrayMap<>();
    private UrlData urlData = new UrlData("");
    private int updating = 0;

    /** Something wants to set a new url. */
    public void onNewUrl(UrlData newUrlData) {
        if (updating != 0) {
            AndroidUtils.assertError("Don't call onNewUrl while updating, use the onModifyUrl 'setNewUrl' callback");
            return;
        }
        urlData = newUrlData;

        main_loop: while (true) {
            updating++;

            for (var module : modules.keySet()) {
                if (!urlData.triggerOwn && module == urlData.trigger)
                    continue;
                try {
                    module.onPrepareUrl(urlData);
                } catch (Exception e) {
                    AndroidUtils.assertError("Exception in onPrepareUrl for module " + module.getClass().getName(), e);
                }
            }

            for (var module : modules.keySet()) {
                if (!urlData.triggerOwn && module == urlData.trigger)
                    continue;
                try {
                    var modifiedUrlData = new UrlData[] { null };
                    module.onModifyUrl(urlData, newUrl -> {
                        if (!urlData.disableUpdates && updating < MAX_UPDATES) {
                            modifiedUrlData[0] = newUrl;
                            return true;
                        } else {
                            return false;
                        }
                    });
                    if (modifiedUrlData[0] != null) {
                        modifiedUrlData[0].mergeData(urlData);
                        urlData = modifiedUrlData[0];
                        continue main_loop;
                    }
                } catch (Exception e) {
                    AndroidUtils.assertError("Exception in onModifyUrl for module " + module.getClass().getName(), e);
                }
            }

            for (var module : modules.keySet()) {
                if (!urlData.triggerOwn && module == urlData.trigger)
                    continue;
                try {
                    module.onDisplayUrl(urlData);
                } catch (Exception e) {
                    AndroidUtils.assertError("Exception in onDisplayUrl for module " + module.getClass().getName(), e);
                }
            }

            for (var module : modules.keySet()) {
                if (!urlData.triggerOwn && module == urlData.trigger)
                    continue;
                try {
                    module.onFinishUrl();
                } catch (Exception e) {
                    AndroidUtils.assertError("Exception in onFinishUrl for module " + module.getClass().getName(), e);
                }
            }

            if (automationRules.automationsEnabledPref.get()) {
                for (var matchedAutomation : automationRules.check(urlData, this)) {
                    for (var automationKey : matchedAutomation.actions()) {
                        var action = automations.get(automationKey);
                        if (action == null) {
                            if (automationRules.automationsShowErrorToast.get()) {
                                Toast.makeText(this, getString(R.string.auto_notFound, automationKey),
                                        Toast.LENGTH_LONG).show();
                            }
                        } else {
                            try {
                                action.accept(matchedAutomation.args());
                            } catch (Exception e) {
                                AndroidUtils.assertError("Exception while running automation " + automationKey, e);
                            }
                        }
                    }
                    if (matchedAutomation.stop()) {
                        break;
                    }
                }
            }

            break;
        }

        if (SYNC_PROCESSTEXT_PREF(this).get()
                && !getIntent().getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)) {
            setResult(RESULT_OK, new Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, urlData.url));
        }

        updating = 0;
    }

    /** Returns the current url data. Please don't modify it */
    public UrlData getUrlData() {
        return urlData;
    }

    /** Changes a module visibility */
    public void setModuleVisibility(AModuleDialog module, boolean visible) {
        var views = modules.get(module);
        if (views == null) {
            AndroidUtils.assertError("Module " + module + " is not found in the list.");
            return;
        }
        for (var view : views) {
            view.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private LinearLayout ll_main;
    private LinearLayout ll_drawer;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleUtils.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidSettings.setTheme(this, true);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_main);
        setFinishOnTouchOutside(true);

        VersionManager.check(this);

        ll_main = findViewById(R.id.main);
        ll_drawer = findViewById(R.id.drawer);
        ll_drawer.setVisibility(View.GONE);

        AndroidUtils.setActivityWidth(WIDTH_PREF(this).get(), this);
        AndroidUtils.setActivityGravity(
                GravityPref.VERTICAL_PREF(this).get().getConstant()
                        | GravityPref.HORIZONTAL_PREF(this).get().getConstant(),
                this);

        automationRules = new AutomationRules(this);

        var links = getOpenUrl();
        switch (links.size()) {
            case 0:
                Toast.makeText(this, R.string.invalid, Toast.LENGTH_SHORT).show();
                finish();
                break;
            case 1:
                initializeModules();
                onNewUrl(new UrlData(links.iterator().next()));
                break;
            default:
                var links_array = links.toArray(new String[0]);
                new AlertDialog.Builder(this)
                        .setItems(links_array, (dialog, which) -> {
                            initializeModules();
                            onNewUrl(new UrlData(links_array[which]));
                            dialog.dismiss();
                        })
                        .setOnCancelListener(o -> finish())
                        .show();
        }
    }

    private void initializeModules() {
        modules.clear();
        ll_main.removeAllViews();
        ll_drawer.removeAllViews();
        var placeOnDrawer = false;

        var middleModules = ModuleManager.getModules(false, this);
        for (var module : middleModules) {
            initializeModule(module, placeOnDrawer);
            if (module instanceof DrawerModule)
                placeOnDrawer = true;
        }

        if (ll_main.getChildCount() == 0) {
            ll_main.addView(egg());
        }

        Animations.enableAnimationsRecursively(this);
    }

    private void initializeModule(AModuleData moduleData, boolean drawer) {
        try {
            AModuleDialog module = moduleData.getDialog(this);
            int layoutId = module.getLayoutId();

            View child = null;

            var views = new ArrayList<View>();
            var ll = drawer ? ll_drawer : ll_main;
            if (layoutId >= 0) {
                if (ll_main.getChildCount() != 0)
                    views.add(addSeparator(ll));

                ViewGroup parent;
                if (ModuleManager.getDecorationsPrefOfModule(moduleData, this).get()) {
                    var block = Inflater.inflate(R.layout.dialog_module, ll);
                    var title = block.<TextView>findViewById(R.id.title);
                    title.setText(getString(R.string.dd, getString(moduleData.getName())));
                    parent = block.findViewById(R.id.mod);
                } else {
                    parent = ll;
                }

                child = Inflater.inflate(layoutId, parent);
                views.add(child);
            }

            if (ModuleManager.getDecorationsPrefOfModule(moduleData, this).get()) {
                views.clear();
            }

            modules.put(module, views);
            module.onInitialize(child);
            if (automationRules.automationsEnabledPref.get()) {
                for (var automation : moduleData.getAutomations()) {
                    if (BuildConfig.DEBUG && automations.containsKey(automation.key())) {
                        AndroidUtils.assertError("There is already an automation with key " + automation.key() + "!");
                    }
                    automations.put(automation.key(), args -> automation.action().accept(module, args));
                }
            }
        } catch (Exception e) {
            AndroidUtils.assertError("Exception in initializeModule for module " + moduleData.getId(), e);
        }
    }

    private View addSeparator(LinearLayout ll) {
        return Inflater.inflate(R.layout.separator, ll);
    }

    private Set<String> getOpenUrl() {
        var intent = getIntent();
        if (intent == null)
            return Collections.emptySet();

        var action = intent.getAction();
        if (Intent.ACTION_SEND.equals(action)) {
            var sharedText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (sharedText == null)
                return Collections.emptySet();
            var links = AndroidUtils.getLinksFromText(sharedText);
            if (links.isEmpty())
                links.add(sharedText.toString().trim());
            return links;
        } else if (Intent.ACTION_PROCESS_TEXT.equals(action)) {
            var text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
            return text == null ? Collections.emptySet() : Set.of(text.toString());
        } else {
            var uri = intent.getData();
            if (uri == null)
                return Collections.emptySet();
            return Collections.singleton(uri.toString());
        }
    }

    public boolean isDrawerVisible() {
        return ll_drawer.getVisibility() != View.GONE;
    }

    public void setDrawerVisibility(boolean visible) {
        ll_drawer.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public boolean anyDrawerChildVisible() {
        int childCount = ll_drawer.getChildCount();
        for (int i = 0; i < childCount; i++) {
            if (ll_drawer.getChildAt(i).getVisibility() == View.VISIBLE) {
                return true;
            }
        }
        return false;
    }

    private View egg() {
        var frame = new FrameLayout(this);

        var contentA = new ImageView(this);
        contentA.setImageResource(R.mipmap.ic_launcher);
        frame.addView(contentA);
        var a1 = ObjectAnimator.ofFloat(contentA, "rotation", 0, 360);
        a1.setDuration((long) (4000 + Math.random() * 2000));
        a1.setInterpolator(null);
        a1.setRepeatCount(ValueAnimator.INFINITE);
        a1.start();
        var a2 = ObjectAnimator.ofFloat(contentA, "alpha", 1, 0);
        a2.setDuration((long) (4000 + Math.random() * 2000));
        a2.setInterpolator(null);
        a2.setRepeatCount(ValueAnimator.INFINITE);
        a2.setRepeatMode(ValueAnimator.REVERSE);
        a2.start();

        var contentB = new ImageView(this);
        contentB.setImageResource(R.drawable.logo);
        frame.addView(contentB);
        var b1 = ObjectAnimator.ofFloat(contentB, "rotation", 360, 0);
        b1.setDuration((long) (4000 + Math.random() * 2000));
        b1.setInterpolator(null);
        b1.setRepeatCount(ValueAnimator.INFINITE);
        b1.start();
        var b2 = ObjectAnimator.ofFloat(contentB, "alpha", 0, 1);
        b2.setDuration(a2.getDuration());
        b2.setInterpolator(null);
        b2.setRepeatCount(ValueAnimator.INFINITE);
        b2.setRepeatMode(ValueAnimator.REVERSE);
        b2.start();

        return frame;
    }
}
