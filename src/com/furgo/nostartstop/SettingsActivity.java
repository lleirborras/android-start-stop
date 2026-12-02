package com.furgo.nostartstop;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Every switch, in groups with the most used first: the automatic switch, the car, diagnostics, updates and beta.
 * The main screen closes its link while this is shown and reads the switches again when it comes back, so a switch
 * here only stores and logs.
 */
public class SettingsActivity extends Activity {
    /** Names a row to scroll to and flash, for a fix on the main screen. */
    static final String EXTRA_ROW = "row";
    static final String ROW_WITHOUT_ADB = "without_adb", ROW_BACKGROUND_START = "background_start";
    private static final int TEXT = Ui.TEXT;
    private static final int MUTED = Ui.MUTED;
    private static final int ACCENT = Ui.ACCENT;
    private static final int WARN = Ui.WARN;
    private static final long FLASH_MS = 600;
    private static final long REVERT_MS = 4000;

    private final Handler handler = new Handler();
    private float density;
    private boolean narrow;
    private String flashRow;   // the row a fix on the main screen asked for, until it has flashed
    private ScrollView shownScroll;

    /** Looks the row up when it runs: a rebuild of the screen in between replaces the views. */
    private final Runnable flashLater = new Runnable() {
        @Override
        public void run() {
            View row = flashRow != null ? rows.get(flashRow) : null;
            if (row == null || shownScroll == null) return;
            flashRow = null;
            flash(shownScroll, row);
        }
    };
    private final Map<String, View> rows = new HashMap<String, View>();
    private Toggle bootSwitch;
    private Toggle startSwitch;
    private Toggle captureSwitch;
    private View markRow, markLine;   // Mark actions and the rule above it: shown only while car data is recorded
    private Toggle autoUpdateSwitch;
    private Toggle betaSwitch;
    private Toggle telemetrySwitch;   // null when the build has no PostHog key
    private Toggle withoutAdbSwitch;
    private Toggle engineGuessSwitch;
    private AlertDialog startDialog;
    private TextView logSub;   // the diagnostics line in builds that can share diagnostics

    private View updateCard;
    private TextView updateView;
    private boolean updateBusy;
    private String updateLabel;      // what the update card shows, kept across a rebuild of the screen
    private int updateColor;
    private boolean updatePrimary;
    private Updater.Release available;   // non-null once a newer release was found

    private final Runnable revertUpdate = new Runnable() {
        @Override
        public void run() {
            showIdleUpdate();
        }
    };

    private final Runnable shareChanged = new Runnable() {
        @Override
        public void run() {
            renderLogSub();
        }
    };

    private final Runnable jobDone = new Runnable() {
        @Override
        public void run() {
            showStoredUpdate();
        }
    };

    private static final class Toggle {
        Ui.Switch track;
        TextView word;
        View row;        // read out as "<title>: on" or "off"
        String title;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density = getResources().getDisplayMetrics().density;
        narrow = getResources().getConfiguration().screenWidthDp < Ui.NARROW_DP;
        if (savedInstanceState == null) flashRow = getIntent().getStringExtra(EXTRA_ROW);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Back from the car setup or Android's notification access screen: the cards may have changed.
        setContentView(build());
        renderSwitches();
        UpdateJob.onResult = jobDone;
        showStoredUpdate();
        Telemetry.onChange = shareChanged;
        Telemetry.refresh(this);
        renderLogSub();
    }

    @Override
    protected void onPause() {
        if (UpdateJob.onResult == jobDone) UpdateJob.onResult = null;
        if (Telemetry.onChange == shareChanged) Telemetry.onChange = null;
        handler.removeCallbacks(shareChanged);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (startDialog != null) startDialog.dismiss();
        super.onDestroy();
    }

    private View build() {
        rows.clear();
        int side = dp(narrow ? 16 : 32);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(side, 0, side, dp(24));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = Ui.text(this, Tr.t("SETTINGS"), narrow ? 16 : 20, TEXT, Ui.medium());
        title.setLetterSpacing(0.12f);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = Ui.text(this, Tr.t("Close"), 16, TEXT, Ui.medium());
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(24), 0, dp(24), dp(Ui.shadowDp()));
        close.setBackgroundDrawable(Ui.neutral(this));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(-2, dp(48 + Ui.shadowDp())));
        page.addView(header, new LinearLayout.LayoutParams(-1, dp(64)));

        // Two columns of groups on a wide screen, one below Ui.NARROW_DP.
        LinearLayout first = new LinearLayout(this);
        first.setOrientation(LinearLayout.VERTICAL);
        LinearLayout second = first;
        if (!narrow) {
            LinearLayout columns = new LinearLayout(this);
            second = new LinearLayout(this);
            second.setOrientation(LinearLayout.VERTICAL);
            columns.addView(first, new LinearLayout.LayoutParams(0, -2, 1f));
            LinearLayout.LayoutParams secondLp = new LinearLayout.LayoutParams(0, -2, 1f);
            secondLp.leftMargin = dp(24);
            columns.addView(second, secondLp);
            page.addView(columns, new LinearLayout.LayoutParams(-1, -2));
        } else {
            page.addView(first, new LinearLayout.LayoutParams(-1, -2));
        }

        LinearLayout automatic = group(first, Tr.t("AUTOMATIC"));
        bootSwitch = addSetting(automatic, Tr.t("Switch off at engine start"), Tr.t("One switch each time the engine starts."),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleBoot();
                    }
                });
        startSwitch = addSetting(automatic, Tr.t("Background start"), StartListener.available(this)
                        ? Tr.t("Starts the app when the head unit powers on.") : Tr.t("Not allowed by this head unit."),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onStartTap();
                    }
                });
        rows.put(ROW_BACKGROUND_START, startSwitch.row);

        carCard(group(first, Tr.t("YOUR CAR")));
        languageRow(group(first, Tr.t("LANGUAGE")));

        LinearLayout data = group(second, Tr.t("DIAGNOSTICS"));
        if (Telemetry.configured()) {
            telemetrySwitch = addSetting(data, Tr.t("Share diagnostics"),
                    Tr.t("Sends this app's log to the developer."),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            toggleTelemetry();
                        }
                    });
        }
        logSub = linkRow(data, Tr.t("Show log"), Tr.t("What the app saw and did."), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, LogActivity.class));
            }
        });
        captureSwitch = addSetting(data, Tr.t("Record car data"),
                Tr.t("Logs raw car data. May include vehicle details."),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleCapture();
                    }
                });
        linkRow(data, Tr.t("Mark actions"), Tr.t("Mark what you do, to match it to the car data."),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(new Intent(SettingsActivity.this, MarkActivity.class));
                    }
                });
        markRow = data.getChildAt(data.getChildCount() - 1);
        markLine = data.getChildAt(data.getChildCount() - 2);

        LinearLayout updates = group(second, Tr.t("UPDATES"));
        updateView = actionRow(updates, Tr.t("Installed: {0}", versionLabel()), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onUpdateClick();
            }
        });
        autoUpdateSwitch = addSetting(updates, Tr.t("Check for updates automatically"),
                Tr.t("Once a day. Never installs by itself."),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleAutoUpdate();
                    }
                });
        betaSwitch = addSetting(updates, Tr.t("Beta program"),
                Tr.t("Offers test builds before release. Leaving does not go back: you stay on the beta until the "
                        + "next stable version."),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleBetaProgram();
                    }
                });

        LinearLayout beta = group(second, Tr.t("BETA"));
        withoutAdbSwitch = addSetting(beta, Tr.t("Beta: reach the car without adb"),
                Tr.t("Try it if the main screen says NOT CONNECTED."),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleWithoutAdb();
                    }
                });
        rows.put(ROW_WITHOUT_ADB, withoutAdbSwitch.row);
        if (CanBox.betaBuild(this)) engineGuessSwitch = addSetting(beta, Tr.t("Beta: guess the engine start"),
                Tr.t("Switch 15 s after ignition on when the head unit gives no engine speed."),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleEngineGuess();
                    }
                });

        if (updateLabel == null) showIdleUpdate();
        else drawUpdate();

        final ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundDrawable(Ui.page());
        scroll.addView(page, new FrameLayout.LayoutParams(-1, -2));
        // The window's real width decides: split screen does not always come with a new configuration.
        scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r > l && (r - l < dp(Ui.NARROW_DP)) != narrow) {
                    narrow = !narrow;
                    scroll.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing()) return;
                            setContentView(build());
                            renderSwitches();
                            renderLogSub();
                        }
                    });
                }
            }
        });
        shownScroll = scroll;
        if (flashRow != null) {
            // After the screen's opening transition, so the flash is seen.
            handler.removeCallbacks(flashLater);
            handler.postDelayed(flashLater, 350);
        }
        // Drops taps while another app's window covers this one.
        scroll.setFilterTouchesWhenObscured(true);
        return scroll;
    }

    /** Brings a row a fix asked for into view and outlines it in green for FLASH_MS. */
    private void flash(ScrollView scroll, final View row) {
        Rect r = new Rect();
        row.getDrawingRect(r);
        scroll.offsetDescendantRectToMyCoords(row, r);
        scroll.smoothScrollTo(0, Math.max(0, r.top - dp(48)));
        row.setBackgroundDrawable(Ui.shape(this, 0x1435D6A0, 12, 2, ACCENT));
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                row.setBackgroundDrawable(Ui.ghost(SettingsActivity.this, false));
            }
        }, FLASH_MS);
    }

    private String versionLabel() {
        String v = MainActivity.versionName(this);
        // Release builds are named like "0.3.0" or "0.21.0-beta.3"; local builds are "dev".
        return Version.label(v);
    }

    /** A small caps title and the card that holds the group's rows. */
    private LinearLayout group(LinearLayout column, String name) {
        TextView t = Ui.overline(this, name);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(column.getChildCount() == 0 ? 8 : 24);
        column.addView(t, lp);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(4), dp(4), dp(4), dp(4 + Ui.shadowDp()));
        card.setBackgroundDrawable(Ui.card(this));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.topMargin = dp(8);
        column.addView(card, cardLp);
        return card;
    }

    /** Adds a row to a group, with a rule above all but the first. */
    private void addRow(LinearLayout card, View row) {
        if (card.getChildCount() > 0) {
            LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(-1, 1);
            line.leftMargin = dp(16);
            line.rightMargin = dp(16);
            card.addView(Ui.line(this), line);
        }
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private void carCard(LinearLayout group) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));

        String detection = DeviceWatch.carDetection(this);
        String choice = Prefs.setupChoice(this);
        String confirmed = Prefs.setupDetection(this);
        boolean beta = CanBox.betaBuild(this);
        boolean ask = CarSetup.decide(detection, choice, confirmed, beta) == CarSetup.ASK;
        TextView reports = Ui.body(this, CarSetup.detectionLabel(detection), 16, Ui.REASON);
        reports.setLineSpacing(0, 1.15f);
        card.addView(reports, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(-1, -2);
        nameLp.topMargin = dp(12);
        String state;
        if (ask) {
            card.addView(Ui.text(this, Tr.t("Not confirmed"), 18, WARN, Ui.medium()), nameLp);
            String why = CarSetup.whyShown(detection, choice, confirmed, beta);
            state = why == null ? Tr.t("Nothing is sent to the car until you confirm.")
                    : Tr.t("Nothing is sent: {0}.", why);
        } else {
            card.addView(Ui.text(this, CarSetup.choiceTitle(choice), 18, TEXT, Ui.medium()), nameLp);
            LinearLayout row = new LinearLayout(this);
            for (String label : CarSetup.chips(detection, choice)) {
                if (label.startsWith("MATCHES")) addChip(row, label, ACCENT, 0x3335D6A0, 0);
                else if (label.equals("TESTED")) addChip(row, label, ACCENT, 0, ACCENT);
                else addChip(row, label, WARN, 0, WARN);
            }
            if (row.getChildCount() > 0) {
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
                rowLp.topMargin = dp(6);
                card.addView(row, rowLp);
            }
            state = CarSetup.mismatch(detection, choice) != null ? Tr.t("Confirmed, although the head unit reports another.")
                    : null;
        }
        if (state != null) {
            TextView v = Ui.body(this, state, 16, WARN);
            v.setLineSpacing(0, 1.15f);
            LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(-1, -2);
            vLp.topMargin = dp(4);
            card.addView(v, vLp);
        }

        TextView change = Ui.text(this, Tr.t("Change CAN box"), 18, TEXT, Ui.medium());
        change.setGravity(Gravity.CENTER);
        change.setPadding(0, 0, 0, dp(Ui.shadowDp()));
        change.setFilterTouchesWhenObscured(true);
        change.setBackgroundDrawable(ask ? Ui.primary(this) : Ui.neutral(this));
        change.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SettingsActivity.this, SetupActivity.class)
                        .putExtra(SetupActivity.EXTRA_CHANGE, true));
            }
        });
        LinearLayout.LayoutParams changeLp = new LinearLayout.LayoutParams(-1, dp(56 + Ui.shadowDp()));
        changeLp.topMargin = dp(14);
        card.addView(change, changeLp);
        addRow(group, card);
    }

    /** System default, then each language in its own name. A change rebuilds this screen and, on return, the main one. */
    private void languageRow(LinearLayout group) {
        final String[] codes = new String[Tr.CODES.length + 1];
        final String[] names = new String[codes.length];
        codes[0] = "";
        names[0] = Tr.t("System default");
        System.arraycopy(Tr.CODES, 0, codes, 1, Tr.CODES.length);
        System.arraycopy(Tr.NAMES, 0, names, 1, Tr.NAMES.length);
        int current = 0;
        for (int i = 1; i < codes.length; i++) {
            if (codes[i].equals(Prefs.language(this))) current = i;
        }
        final int selected = current;
        Spinner spinner = new Spinner(this, Spinner.MODE_DROPDOWN);
        spinner.setBackgroundDrawable(Ui.ghost(this, false));
        spinner.setPopupBackgroundDrawable(Ui.card(this));
        spinner.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return names.length;
            }

            @Override
            public Object getItem(int i) {
                return names[i];
            }

            @Override
            public long getItemId(int i) {
                return i;
            }

            @Override
            public View getView(int i, View convertView, ViewGroup parent) {
                LinearLayout row = new LinearLayout(SettingsActivity.this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(16), dp(10), dp(16), dp(10));
                row.setMinimumHeight(dp(64));
                LinearLayout label = new LinearLayout(SettingsActivity.this);
                label.setOrientation(LinearLayout.VERTICAL);
                label.addView(Ui.text(SettingsActivity.this, Tr.t("Language"), 18, TEXT, Ui.medium()));
                label.addView(Ui.body(SettingsActivity.this, names[i], 14, MUTED));
                row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
                LinearLayout.LayoutParams arrowLp = new LinearLayout.LayoutParams(-2, -2);
                arrowLp.leftMargin = dp(12);
                row.addView(Ui.text(SettingsActivity.this, "\u25BE", 22, TEXT, Ui.medium()), arrowLp);
                row.setContentDescription(Tr.t("Language: {0}", names[i]));
                return row;
            }

            @Override
            public View getDropDownView(int i, View convertView, ViewGroup parent) {
                TextView item = Ui.text(SettingsActivity.this, names[i], 18, i == selected ? ACCENT : TEXT,
                        Ui.medium());
                item.setGravity(Gravity.CENTER_VERTICAL);
                item.setPadding(dp(20), 0, dp(20), 0);
                item.setMinHeight(dp(48));
                return item;
            }
        });
        spinner.setSelection(selected, false);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Also called once for the selection set above.
                if (position != selected) setLanguage(codes[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        addRow(group, spinner);
    }

    private void setLanguage(String code) {
        Prefs.setLanguage(this, code);
        App.applyLanguage(this);
        log("language: " + (code.isEmpty() ? "system default (" + Tr.code() + ")" : code));
        recreate();
    }

    private void addChip(LinearLayout row, String label, int color, int fill, int edge) {
        String shown = Tr.t(label);
        TextView chip = Ui.text(this, shown, 12, color, Ui.medium());
        chip.setLetterSpacing(0.06f);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(dp(10), 0, dp(10), 0);
        chip.setBackgroundDrawable(Ui.chip(this, fill, edge));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(24));
        if (row.getChildCount() > 0) lp.leftMargin = dp(8);
        chip.setContentDescription(Tr.t("Tag: {0}", shown.toLowerCase(Locale.ROOT)));
        row.addView(chip, lp);
    }

    private void log(String line) {
        LogFile.append(this, line);
    }

    /** Explains the notification access the background start needs, then opens Android's screen for it. */
    private void onStartTap() {
        if (startDialog != null) startDialog.dismiss();
        startDialog = BackgroundStart.ask(this);
    }

    private void onUpdateClick() {
        if (updateBusy) return;
        if (!DeviceWatch.online(this)) {
            showUpdate(Tr.t("No internet"), WARN, false);
            handler.postDelayed(revertUpdate, REVERT_MS);
            return;
        }
        updateBusy = true;
        final Updater.Release found = available;
        handler.removeCallbacks(revertUpdate);
        showUpdate(found == null || found.apkUrl == null ? Tr.t("Checking…") : Tr.t("Downloading {0}…", Version.label(found.tag)), MUTED, false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (found == null || found.apkUrl == null) {
                        final boolean beta = Prefs.betaProgram(getApplicationContext());
                        final Updater.Release latest = Updater.latest(beta);
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                onLatest(latest, beta);
                            }
                        });
                    } else {
                        Updater.install(getApplicationContext(), found);
                        finishUpdate("download done, waiting for Android's install prompt", Tr.t("Waiting for Android…"), TEXT, true);
                    }
                } catch (final Throwable e) {
                    boolean offline = e instanceof UnknownHostException || e instanceof ConnectException
                            || e instanceof SocketTimeoutException;
                    finishUpdate("update failed: " + UpdateCheck.reason(e), offline ? Tr.t("No internet") : Tr.t("Update failed"), WARN, false);
                }
            }
        }).start();
    }

    private void onLatest(Updater.Release latest, boolean beta) {
        if (isDestroyed()) return;
        updateBusy = false;
        if (Prefs.betaProgram(this) != beta) {
            // The beta program was switched during the check: ask again for the channel now chosen.
            available = null;
            onUpdateClick();
            return;
        }
        String installed = MainActivity.versionName(this);
        UpdateJob.remember(this, latest.tag);
        if (UpdateCheck.offerable(latest.tag, installed, beta) != null) {
            boolean installNow = available != null && available.tag.equals(latest.tag);
            available = latest;
            log("update available: " + latest.tag);
            showIdleUpdate();
            if (installNow) onUpdateClick();
        } else {
            available = null;
            log("no update: latest release is " + latest.tag + ", installed is " + installed);
            showUpdate(Tr.t("Up to date"), TEXT, false);
            handler.postDelayed(revertUpdate, REVERT_MS);
        }
    }

    private void finishUpdate(final String logLine, final String label, final int color, final boolean done) {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (isDestroyed()) {
                    LogFile.append(getApplicationContext(), logLine);
                    return;
                }
                updateBusy = false;
                // After a failure the found release stays, so the card offers the install again.
                if (done) available = null;
                log(logLine);
                showUpdate(label, color, false);
                handler.postDelayed(revertUpdate, REVERT_MS);
            }
        });
    }

    /** Offers the release found by the background check, if it is still newer than the installed version. */
    private void showStoredUpdate() {
        if (updateBusy) return;
        String installed = MainActivity.versionName(this);
        if (available != null && !Version.isNewer(available.tag, installed)) available = null;
        String tag = UpdateCheck.offerable(Prefs.latestTag(this), installed, Prefs.betaProgram(this));
        if (tag == null) UpdateJob.cancelNotification(this);
        // Its APK URL is not stored: tapping Install fetches the release again.
        if (tag != null && (available == null || Version.isNewer(tag, available.tag))) {
            available = new Updater.Release(tag, null);
        }
        showIdleUpdate();
    }

    private void showIdleUpdate() {
        if (available != null) showUpdate(Tr.t("Install {0}", Version.label(available.tag)), TEXT, true);
        else showUpdate(Tr.t("Check for updates now"), TEXT, false);
    }

    private void showUpdate(String label, int color, boolean primary) {
        handler.removeCallbacks(revertUpdate);
        updateLabel = label;
        updateColor = color;
        updatePrimary = primary;
        drawUpdate();
    }

    private void drawUpdate() {
        updateView.setText(updateLabel);
        updateView.setTextColor(updateColor);
        updateCard.setBackgroundDrawable(updatePrimary ? Ui.primary(this) : Ui.ghost(this, false));
    }

    private void toggleBoot() {
        MainActivity.setAutomatic(this, !Prefs.applyAtBoot(this));
        renderSwitches();
    }

    private void toggleCapture() {
        boolean on = !Prefs.captureFrames(this);
        Prefs.setCaptureFrames(this, on);
        log(on ? "recording car data on" : "recording car data off");
        renderSwitches();
    }

    private void toggleBetaProgram() {
        boolean on = !Prefs.betaProgram(this);
        Prefs.setBetaProgram(this, on);
        String installed = MainActivity.versionName(this);
        if (on) log("beta program joined: checking for test builds");
        else if (Version.isBeta(installed)) {
            log("beta program left: stays on " + Version.label(installed) + " until a newer stable version");
        } else log("beta program left");
        renderSwitches();
        UpdateJob.schedule(this, true);
        if (updateBusy) return;
        // Checks at once, so the card shows what the chosen channel offers.
        UpdateJob.cancelNotification(this);
        available = null;
        onUpdateClick();
    }

    private void toggleAutoUpdate() {
        boolean on = !Prefs.autoUpdate(this);
        Prefs.setAutoUpdate(this, on);
        log(on ? "automatic update check on" : "automatic update check off");
        UpdateJob.schedule(this, true);
        renderSwitches();
    }

    private void toggleTelemetry() {
        boolean on = !Prefs.telemetry(this);
        Prefs.setTelemetry(this, on);
        if (on) {
            log("diagnostics sharing on");
        } else {
            log("diagnostics sharing off");
            Telemetry.clear(this);
        }
        UpdateJob.schedule(this, false);
        Telemetry.refresh(this);
        renderSwitches();
        renderLogSub();
    }

    private void renderLogSub() {
        if (!Telemetry.configured()) return;
        handler.removeCallbacks(shareChanged);
        ShareStatus st = ShareLine.now(this);
        logSub.setText(st.text);
        if (st.recheckMs >= 0 && Telemetry.onChange == shareChanged) handler.postDelayed(shareChanged, st.recheckMs);
    }

    private void toggleWithoutAdb() {
        boolean on = !Prefs.withoutAdb(this);
        Prefs.setWithoutAdb(this, on);
        if (!on) {
            log("beta: reach the car without adb off, from the next app start");
        } else {
            String failure = HiddenApi.exempt();
            log(failure == null ? "beta: reach the car without adb on"
                    : "beta: reach the car without adb failed: " + failure);
        }
        renderSwitches();
    }

    private void toggleEngineGuess() {
        boolean on = !Prefs.engineGuess(this);
        Prefs.setEngineGuess(this, on);
        log(on ? "beta: engine guess on" : "beta: engine guess off");
        renderSwitches();
    }

    private void renderSwitches() {
        renderSwitch(bootSwitch, Prefs.applyAtBoot(this));
        renderSwitch(startSwitch, StartListener.enabled(this));
        renderSwitch(captureSwitch, Prefs.captureFrames(this));
        int mark = Prefs.captureFrames(this) ? View.VISIBLE : View.GONE;
        markRow.setVisibility(mark);
        markLine.setVisibility(mark);
        renderSwitch(autoUpdateSwitch, Prefs.autoUpdate(this));
        renderSwitch(betaSwitch, Prefs.betaProgram(this));
        if (telemetrySwitch != null) renderSwitch(telemetrySwitch, Prefs.telemetry(this));
        renderSwitch(withoutAdbSwitch, Prefs.withoutAdb(this));
        if (engineGuessSwitch != null) renderSwitch(engineGuessSwitch, Prefs.engineGuess(this));
    }

    /** A tappable row with a title and a hint, without a switch. Returns the title, which the caller rewrites. */
    private TextView actionRow(LinearLayout group, String hint, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        updateCard = row;
        row.setOrientation(LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        row.setClickable(true);
        row.setMinimumHeight(dp(64));
        row.setOnClickListener(onClick);
        TextView title = Ui.text(this, "", 18, TEXT, Ui.medium());
        row.addView(title);
        row.addView(Ui.body(this, hint, 14, MUTED));
        addRow(group, row);
        return title;
    }

    /** A tappable row that opens another screen, with a chevron. Returns its sub-line. */
    private TextView linkRow(LinearLayout group, String title, String hint, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        row.setBackgroundDrawable(Ui.ghost(this, false));
        row.setClickable(true);
        row.setMinimumHeight(dp(64));
        row.setOnClickListener(onClick);
        LinearLayout label = new LinearLayout(this);
        label.setOrientation(LinearLayout.VERTICAL);
        label.addView(Ui.text(this, title, 18, TEXT, Ui.medium()));
        TextView sub = Ui.body(this, hint, 14, MUTED);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        label.addView(sub);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(-2, -2);
        chevronLp.leftMargin = dp(12);
        row.addView(Ui.text(this, "\u203A", 28, TEXT, Ui.medium()), chevronLp);
        addRow(group, row);
        return sub;
    }

    /** Adds a tappable row with a drawn switch to the group and returns the switch. */
    private Toggle addSetting(LinearLayout group, String title, String hint, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        row.setBackgroundDrawable(Ui.ghost(this, false));
        row.setClickable(true);
        row.setMinimumHeight(dp(64));
        row.setOnClickListener(onClick);
        LinearLayout label = new LinearLayout(this);
        label.setOrientation(LinearLayout.VERTICAL);
        label.addView(Ui.text(this, title, 18, TEXT, Ui.medium()));
        label.addView(Ui.body(this, hint, 14, MUTED));
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

        Toggle t = new Toggle();
        t.row = row;
        t.title = title;
        t.word = Ui.text(this, Tr.t("Off"), 16, MUTED, Ui.medium());
        t.word.setGravity(Gravity.RIGHT);
        t.word.setMinWidth(dp(32));
        LinearLayout.LayoutParams wordLp = new LinearLayout.LayoutParams(-2, -2);
        wordLp.leftMargin = dp(12);
        row.addView(t.word, wordLp);
        t.track = new Ui.Switch(this);
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(dp(52), dp(30));
        trackLp.leftMargin = dp(10);
        row.addView(t.track, trackLp);
        addRow(group, row);
        return t;
    }

    private void renderSwitch(Toggle t, boolean on) {
        t.word.setText(on ? Tr.t("On") : Tr.t("Off"));
        t.word.setTextColor(on ? TEXT : MUTED);
        t.row.setContentDescription(t.title + ": " + (on ? Tr.t("on") : Tr.t("off")));
        t.track.setOn(on, true);
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
