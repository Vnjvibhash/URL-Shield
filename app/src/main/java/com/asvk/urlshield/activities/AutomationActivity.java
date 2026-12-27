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

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AnticipateOvershootInterpolator;
import android.widget.TextView;

import com.asvk.urlshield.R;
import com.asvk.urlshield.modules.AutomationRules;
import com.asvk.urlshield.utilities.AndroidSettings;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.LocaleUtils;

/** The activity to explain and configure automations */
public class AutomationActivity extends Activity {

    private AutomationRules rules;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleUtils.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidSettings.setTheme(this, false);
        setContentView(R.layout.activity_automation);
        setTitle(R.string.a_automations);
        AndroidUtils.configureUp(this);

        rules = new AutomationRules(this);
        rules.automationsEnabledPref.attachToSwitch(findViewById(R.id.auto_enabled));
        rules.automationsShowErrorToast.attachToSwitch(findViewById(R.id.auto_error_toast));

        ((TextView) findViewById(R.id.user_content)).setText(getString(
                R.string.auto_userContent,
                "https://github.com/TrianguloY/URLCheck/wiki/Automations"
        ));

        findViewById(R.id.icon).setOnClickListener(icon -> {
            var anim = ValueAnimator.ofFloat(0, 360);
            anim.addUpdateListener(valueAnimator -> icon.setRotation((float) valueAnimator.getAnimatedValue()));
            anim.setInterpolator(new AnticipateOvershootInterpolator());
            anim.setDuration(1000);
            anim.start();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void openJsonEditor(View view) {
        rules.showEditor();
    }
}
