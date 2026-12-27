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

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.asvk.urlshield.R;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.ModuleManager;
import com.asvk.urlshield.utilities.AndroidSettings;
import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.generics.GenericPref.ListStringPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.Animations;
import com.asvk.urlshield.utilities.methods.Inflater;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.methods.LocaleUtils;
import com.asvk.urlshield.utilities.methods.PackageUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** An activity that shows the list of modules that can be enabled/disabled */
public class ModulesActivity extends Activity {

    private LinearLayout list;
    private final Map<AModuleConfig, Switch> switches = new HashMap<>();
    private ListStringPref order;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleUtils.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidSettings.setTheme(this, false);
        setContentView(R.layout.activity_modules);
        setTitle(R.string.a_modules);
        AndroidUtils.configureUp(this);

        list = findViewById(R.id.list);
        order = ModuleManager.ORDER_PREF(this);

        for (AModuleData module : ModuleManager.getModules(true, this)) {
            initModule(module);
        }

        updateMovableButtons();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.activity_modules, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.menu_automations) {
            PackageUtils.startActivity(new Intent(this, AutomationActivity.class), R.string.toast_noApp, this);
            return true;
        } else if (id == R.id.menu_reset) {
            resetOrder();
            return true;
        } else if (id == R.id.menu_decorations) {
            toggleAllDecorations();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void initModule(AModuleData module) {
        final AModuleConfig config = module.getConfig(this);

        View parent = Inflater.inflate(R.layout.config_module, list);
        parent.setTag(module.getId());
        Animations.enableAnimationsRecursively(parent);

        Switch toggleEnable = parent.findViewById(R.id.enable);
        AndroidUtils.longTapForDescription(toggleEnable);
        final BoolPref enabled_pref = ModuleManager.getEnabledPrefOfModule(module, this);
        toggleEnable.setChecked(enabled_pref.get());
        toggleEnable.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                var resId = config.cannotEnableErrorId();
                if (resId != -1) {
                    Toast.makeText(ModulesActivity.this, getString(R.string.toast_cantEnable, getString(resId)),
                            Toast.LENGTH_LONG).show();
                    buttonView.setChecked(false);
                    return;
                }
            }
            enabled_pref.set(isChecked);
        });
        switches.put(config, toggleEnable);

        var move_up = parent.findViewById(R.id.move_up);
        move_up.setOnClickListener(v -> moveModule(parent, -1));
        AndroidUtils.longTapForDescription(move_up);
        var move_down = parent.findViewById(R.id.move_down);
        move_down.setOnClickListener(v -> moveModule(parent, 1));
        AndroidUtils.longTapForDescription(move_down);

        final TextView title = parent.findViewById(R.id.label);
        title.setText(getString(R.string.dd, getString(module.getName())));
        AndroidUtils.setAsClickable(title);

        var decorationsPref = ModuleManager.getDecorationsPrefOfModule(module, this);
        var toggleDecorations = parent.<ImageView>findViewById(R.id.decorations);
        AndroidUtils.toggleableListener(
                toggleDecorations,
                v -> decorationsPref.toggle(),
                v -> v.setImageResource(decorationsPref.get() ? R.drawable.t : R.drawable.t_slash));
        AndroidUtils.longTapForDescription(toggleDecorations);

        var child = Inflater.inflate(config.getLayoutId(), parent.findViewById(R.id.box));
        config.onInitialize(child);

        var description = parent.findViewById(R.id.details);
        description.setVisibility(View.GONE);
        AndroidUtils.toggleableListener(
                title,
                v -> description.setVisibility(description.getVisibility() == View.GONE ? View.VISIBLE : View.GONE),
                v -> title.setCompoundDrawablesRelativeWithIntrinsicBounds(
                        description.getVisibility() != View.GONE ? R.drawable.arrow_down : R.drawable.arrow_right, 0, 0,
                        0));
    }

    private void moveModule(View moduleView, int delta) {
        int position = list.indexOfChild(moduleView);
        if (position == -1)
            return;
        int newPosition = JavaUtils.clamp(0, position + delta, list.getChildCount() - 1);
        if (newPosition == position)
            return;

        list.removeView(moduleView);
        list.addView(moduleView, newPosition);
        updateMovableButtons();

        List<String> modules = new ArrayList<>();
        for (int i = list.getChildCount() - 1; i >= 0; i--) {
            modules.add(list.getChildAt(i).getTag().toString());
        }
        order.set(modules);
    }

    public void disableModule(AModuleConfig module) {
        final Switch vswitch = switches.get(module);
        if (vswitch != null)
            vswitch.setChecked(false);
    }

    private void updateMovableButtons() {
        var listSize = list.getChildCount();
        for (int i = 0; i < listSize; i++) {
            View child = list.getChildAt(i);
            View up = child.findViewById(R.id.move_up);
            up.setEnabled(i > 0);
            up.setAlpha(i > 0 ? 1 : 0.5f);
            View down = child.findViewById(R.id.move_down);
            down.setEnabled(i < listSize - 1);
            down.setAlpha(i < listSize - 1 ? 1 : 0.5f);
        }
    }

    private void resetOrder() {
        order.clear();

        List<View> views = new ArrayList<>();
        for (int i = 0; i < list.getChildCount(); i++) {
            views.add(list.getChildAt(i));
        }
        list.removeAllViews();

        List<String> modules = ModuleManager.getOrderedModulesId(this);
        Collections.sort(views,
                (a, b) -> modules.indexOf(a.getTag().toString()) - modules.indexOf(b.getTag().toString()));

        for (View view : views) {
            list.addView(view);
        }
        updateMovableButtons();
    }

    private void toggleAllDecorations() {
        for (int i = 0; i < list.getChildCount(); i++) {
            list.getChildAt(i).findViewById(R.id.decorations).performClick();
        }
    }
}
