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

import static com.asvk.urlshield.utilities.methods.AndroidUtils.getStringWithPlaceholder;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.TextView;

import com.asvk.urlshield.BuildConfig;
import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.AndroidSettings;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.Inflater;
import com.asvk.urlshield.utilities.methods.JavaUtils.Function;
import com.asvk.urlshield.utilities.methods.LocaleUtils;
import com.asvk.urlshield.utilities.methods.PackageUtils;

import java.util.List;

public class AboutActivity extends Activity {

    private static final List<Link> LINKS = List.of(
            new Link(R.string.link_changelog, "https://github.com/Vnjvibhash/URL-Shield/releases"),
            new Link(R.string.link_source, "https://github.com/Vnjvibhash/URL-Shield"),
            new Link(R.string.link_privacy,
                    "https://github.com/Vnjvibhash/URL-Shield/blob/main/docs/PRIVACY%20POLICY.md"));

    private record Link(Function<Context, String> label, String link) {
        private Link(int labelResource, String link) {
            this(cntx -> cntx.getString(labelResource), link);
        }

        public void setLabel(TextView textView) {
            textView.setText(label.apply(textView.getContext()));
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleUtils.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidSettings.setTheme(this, false);
        setContentView(R.layout.activity_about);
        setTitle(R.string.a_about);
        AndroidUtils.configureUp(this);

        setTitle(getTitle()
                + " (V" + BuildConfig.VERSION_NAME
                + (!"release".equals(BuildConfig.BUILD_TYPE) ? " - " + BuildConfig.BUILD_TYPE : "")
                + ")");

        this.<TextView>findViewById(R.id.txt_about).setText(
                getString(R.string.txt_about,
                        getString(R.string.contributors),
                        getString(R.string.all_translators)));

        this.<TextView>findViewById(R.id.tm_clearurls)
                .setText(getStringWithPlaceholder(this, R.string.mClear_tm, R.string.clearRules_url));
        this.<TextView>findViewById(R.id.tm_hosts)
                .setText(getStringWithPlaceholder(this, R.string.mHosts_tm, R.string.stevenBlack_url));

        ViewGroup v_links = findViewById(R.id.links);
        for (var link : LINKS) {
            var v_link = Inflater.<TextView>inflate(R.layout.about_link, v_links);
            link.setLabel(v_link);
            AndroidUtils.setAsClickable(v_link);
            v_link.setTag(link.link);
            v_link.setOnClickListener(v -> open((String) v.getTag()));
            v_link.setOnLongClickListener(v -> {
                share((String) v.getTag());
                return true;
            });
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void open(String url) {
        PackageUtils.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)), R.string.toast_noBrowser, this);
    }

    private void share(String url) {
        Intent share = new Intent(android.content.Intent.ACTION_SEND);
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, url);
        PackageUtils.startActivity(Intent.createChooser(share, getString(R.string.share)), R.string.toast_noApp, this);
    }
}
