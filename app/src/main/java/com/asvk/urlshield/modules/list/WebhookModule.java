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

import android.app.AlertDialog;
import android.content.Context;
import android.text.Editable;
import android.util.Pair;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.ModulesActivity;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.modules.AutomationRules;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.generics.GenericPref.StringPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.wrappers.Connection;
import com.asvk.urlshield.utilities.wrappers.DefaultTextWatcher;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * This module sends the current url to a custom webhook.
 */
public class WebhookModule extends AModuleData {

    public static final String URL_PREF = "webhook_url";

    public static StringPref WEBHOOK_URL_PREF(Context cntx) {
        return new StringPref(URL_PREF, "", cntx);
    }

    public static StringPref WEBHOOK_BODY_PREF(Context cntx) {
        return new StringPref("webhook_body", WebhookConfig.DEFAULT, cntx);
    }

    @Override
    public String getId() {
        return "webhook";
    }

    @Override
    public int getName() {
        return R.string.mWebhook_name;
    }

    @Override
    public boolean isEnabledByDefault() {
        return false;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new WebhookDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new WebhookConfig(cntx);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<AutomationRules.Automation<AModuleDialog>> getAutomations() {
        return (List<AutomationRules.Automation<AModuleDialog>>) (List<?>) WebhookDialog.AUTOMATIONS;
    }
}

class WebhookDialog extends AModuleDialog {

    private static final Executor executor = Executors.newSingleThreadExecutor();

    private final StringPref webhookUrl;
    private final StringPref webhookBody;
    private TextView statusText;
    private Button statusButton;

    static final List<AutomationRules.Automation<WebhookDialog>> AUTOMATIONS = List.of(
            new AutomationRules.Automation<>(
                    "webhook",
                    R.string.mWebhook_send,
                    WebhookDialog::sendToWebhook
            )
    );

    public WebhookDialog(MainDialog dialog) {
        super(dialog);
        webhookUrl = WebhookModule.WEBHOOK_URL_PREF(dialog);
        webhookBody = WebhookModule.WEBHOOK_BODY_PREF(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.button_text;
    }

    @Override
    public void onInitialize(View views) {
        statusText = views.findViewById(R.id.text);
        statusButton = views.findViewById(R.id.button);

        statusButton.setText(R.string.mWebhook_send);
        statusButton.setOnClickListener(v -> sendToWebhook());
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        statusText.setText("");
        AndroidUtils.clearRoundedColor(statusText);
    }

    private void sendToWebhook() {
        statusText.setText(R.string.mWebhook_sending);
        statusButton.setEnabled(false);

        executor.execute(() -> {
            var sent = send(webhookUrl.get(), getUrl(), AndroidUtils.getReferrer(getActivity()), webhookBody.get());

            getActivity().runOnUiThread(() -> {
                statusText.setText(sent ? R.string.mWebhook_success : R.string.mWebhook_error);
                if (!sent) {
                    AndroidUtils.setRoundedColor(R.color.bad, statusText);
                }
                statusButton.setEnabled(true);
            });
        });
    }

    /** Performs the send action */
    static boolean send(String webhook, String url, String referrer, String body) {
        var json = body
                .replace("$URL$", url)
                .replace("$TIMESTAMP$", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(new Date()))
                .replace("$REFERRER$", referrer == null ? "" : referrer);

        var responseCode = Connection.to(webhook)
                .postJSONString(json)
                .getStatusCode();
        return responseCode >= 200 && responseCode < 300;
    }
}

class WebhookConfig extends AModuleConfig {

    public static final String DEFAULT = """
            {
              "url": "$URL$",
              "timestamp": "$TIMESTAMP$",
              "referrer": "$REFERRER$"
            }""";

    private static final List<Pair<String, String>> TEMPLATES = List.of(
            Pair.create("custom", DEFAULT),
            Pair.create("Discord", """
                    {
                      "embeds": [
                        {
                          "title": "$URL$",
                          "fields": [
                            {
                              "name": "referrer",
                              "value": "$REFERRER$"
                            }
                          ],
                          "footer": {
                            "text": "$TIMESTAMP$"
                          }
                        }
                      ]
                    }"""),
            Pair.create("Slack", """
                    {
                      "blocks": [
                        {
                          "type": "section",
                          "text": {
                            "type": "mrkdwn",
                            "text": "$URL$"
                          }
                        },
                        {
                          "type": "context",
                          "elements": [
                            {
                              "type": "plain_text",
                              "text": "Referrer: $REFERRER$\\n$TIMESTAMP$"
                            }
                          ]
                        }
                      ]
                    }"""),
            Pair.create("Teams", """
                    {
                     "type": "message",
                     "attachments": [
                      {
                       "contentType": "application/vnd.microsoft.card.adaptive",
                       "content": {
                        "type": "AdaptiveCard",
                        "version": "1.4",
                        "body": [
                         {
                          "type": "TextBlock",
                          "text": "[$URL$]($URL$)\\n\\n- Referrer: $REFERRER$\\n\\n_$TIMESTAMP$_",
                          "wrap": true
                         }
                        ]
                       }
                      }
                     ]
                    }""")
    );

    private final StringPref webhookUrl;
    private final StringPref webhookBody;

    public WebhookConfig(ModulesActivity activity) {
        super(activity);
        webhookUrl = WebhookModule.WEBHOOK_URL_PREF(activity);
        webhookBody = WebhookModule.WEBHOOK_BODY_PREF(activity);
    }

    @Override
    public int cannotEnableErrorId() {
        return webhookUrl.get().isEmpty() || webhookBody.get().isEmpty() ? R.string.mWebhook_missing_config : -1;
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_webhook;
    }

    @Override
    public void onInitialize(View views) {
        var url = views.<EditText>findViewById(R.id.webhook_url);
        var body = views.<EditText>findViewById(R.id.webhook_body);
        var test = views.findViewById(R.id.webhook_test);

        webhookUrl.attachToEditText(url);
        webhookBody.attachToEditText(body);

        var nonEmpty = new DefaultTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 0) {
                    disable();
                    test.setEnabled(false);
                } else {
                    test.setEnabled(true);
                }
            }
        };
        url.addTextChangedListener(nonEmpty);
        body.addTextChangedListener(nonEmpty);

        test.setEnabled(cannotEnableErrorId() == -1);

        views.findViewById(R.id.webhook_templates).setOnClickListener(v ->
                new AlertDialog.Builder(v.getContext())
                        .setTitle(R.string.mWebhook_templates)
                        .setItems(JavaUtils.mapEach(TEMPLATES, e -> e.first).toArray(new String[0]), (dialog, which) ->
                                body.setText(TEMPLATES.get(which).second))
                        .show());

        test.setOnClickListener(v -> {
            test.setEnabled(false);
            new Thread(() -> {
                var ok = WebhookDialog.send(webhookUrl.get(), webhookUrl.get(), getActivity().getPackageName(), webhookBody.get());
                getActivity().runOnUiThread(() -> {
                    test.setEnabled(true);
                    Toast.makeText(v.getContext(), ok ? R.string.mWebhook_success : R.string.mWebhook_error, Toast.LENGTH_SHORT).show();
                });
            }).start();
        });
    }
}
