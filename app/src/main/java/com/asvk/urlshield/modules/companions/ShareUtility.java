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

package com.asvk.urlshield.modules.companions;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;

import com.asvk.urlshield.R;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.PackageUtils;

/**
 * The share and copy functionality.
 */
public interface ShareUtility {
    static BoolPref CLOSESHARE_PREF(Context cntx) {
        return new BoolPref("open_closeshare", true, cntx);
    }

    static BoolPref CLOSECOPY_PREF(Context cntx) {
        return new BoolPref("open_closecopy", false, cntx);
    }

    static BoolPref MERGECOPY_PREF(Context cntx) {
        return new BoolPref("open_mergeCopy", false, cntx);
    }

    static void onInitializeConfig(View views, Activity activity) {
        CLOSESHARE_PREF(activity).attachToSwitch(views.findViewById(R.id.closeshare_pref));
        CLOSECOPY_PREF(activity).attachToSwitch(views.findViewById(R.id.closecopy_pref));
        MERGECOPY_PREF(activity).attachToSwitch(views.findViewById(R.id.mergeCopy_pref));
    }

    class Dialog {

        private final MainDialog mainDialog;
        private final BoolPref closeSharePref;
        private final BoolPref closeCopyPref;
        private final BoolPref mergeCopyPref;

        public Dialog(MainDialog mainDialog) {
            this.mainDialog = mainDialog;
            closeSharePref = ShareUtility.CLOSESHARE_PREF(mainDialog);
            closeCopyPref = ShareUtility.CLOSECOPY_PREF(mainDialog);
            mergeCopyPref = ShareUtility.MERGECOPY_PREF(mainDialog);
        }

        public void onInitialize(View views) {
            var btn_copy = views.findViewById(R.id.copyUrl);
            var btn_share = views.findViewById(R.id.share);
            btn_share.setOnClickListener(v -> shareUrl());
            if (mergeCopyPref.get()) {
                btn_copy.setVisibility(View.GONE);
                btn_share.setOnLongClickListener(v -> {
                    copyUrl();
                    return true;
                });
            } else {
                btn_copy.setOnClickListener(v -> copyUrl());
                AndroidUtils.longTapForDescription(btn_share);
                AndroidUtils.longTapForDescription(btn_copy);
            }
        }

        /** Shares the url as text */
        public void shareUrl() {
            var sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, mainDialog.getUrlData().url);
            sendIntent.setType("text/plain");

            var chooser = Intent.createChooser(sendIntent, mainDialog.getString(R.string.mOpen_share));
            PackageUtils.startActivity(chooser, R.string.mOpen_noapps, mainDialog);
            if (closeSharePref.get()) {
                mainDialog.finish();
            }
        }

        /** Copy the url */
        public void copyUrl() {
            AndroidUtils.copyToClipboard(mainDialog, R.string.mOpen_clipboard, mainDialog.getUrlData().url);
            if (closeCopyPref.get()) {
                mainDialog.finish();
            }
        }
    }
}
