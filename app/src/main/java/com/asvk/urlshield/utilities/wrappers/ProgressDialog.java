/*
 *
 *   Created by VnjVibhash on 2/21/24, 10:32 AM
 *   Copyright Ⓒ 2024. All rights reserved Ⓒ 2024 http://vivekajee.in/
 *   Last modified: 2026-12-27
 *
 *   Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 *   except in compliance with the License. You may obtain a copy of the License at
 *   http://www.apache.org/licenses/LICENSE-2.0 Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 *   either express or implied. See the License for the specific language governing permissions and
 *   limitations under the License.
 */

package com.asvk.urlshield.utilities.wrappers;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.asvk.urlshield.utilities.methods.JavaUtils.Consumer;

/**
 * A wrapper around a horizontal progress {@link AlertDialog} with background-thread helpers.
 */
public class ProgressDialog {

    /**
     * Usage:
     * <pre>
     *     ProgressDialog.run(cntx, R.string.text, progress -> {
     *         // do things
     *     });
     * </pre>
     */
    public static void run(Activity context, int title, Consumer<ProgressDialog> consumer) {
        new ProgressDialog(context, title, consumer);
    }

    private final Activity cntx;
    private final TextView messageView;
    private final ProgressBar progressBar;
    private final AlertDialog dialog;
    private int currentProgress = 0;

    /** Constructs and shows the dialog */
    private ProgressDialog(Activity context, int title, Consumer<ProgressDialog> consumer) {
        cntx = context;

        int pad = Math.round(16 * context.getResources().getDisplayMetrics().density);
        var container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(pad * 3 / 2, pad, pad * 3 / 2, pad / 2);

        messageView = new TextView(context);
        messageView.setPadding(0, 0, 0, pad / 2);
        container.addView(messageView);

        progressBar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setIndeterminate(false);
        progressBar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        container.addView(progressBar);

        dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(container)
                .setCancelable(false)
                .create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();

        new Thread(() -> {
            try {
                consumer.accept(this);
            } finally {
                dismiss();
            }
        }).start();
    }

    /** progress++ */
    public void increaseProgress() {
        cntx.runOnUiThread(() -> {
            currentProgress++;
            progressBar.setProgress(currentProgress);
        });
    }

    /** sets max value and resets to 0 */
    public void setMax(int max) {
        cntx.runOnUiThread(() -> {
            currentProgress = 0;
            progressBar.setMax(max);
            progressBar.setProgress(0);
        });
    }

    /** Changes the message from any thread */
    public void setMessage(CharSequence message) {
        cntx.runOnUiThread(() -> messageView.setText(message));
    }

    /** Dismisses the dialog safely on the UI thread */
    public void dismiss() {
        cntx.runOnUiThread(() -> {
            if (!cntx.isFinishing() && !cntx.isDestroyed() && dialog.isShowing()) {
                dialog.dismiss();
            }
        });
    }
}
