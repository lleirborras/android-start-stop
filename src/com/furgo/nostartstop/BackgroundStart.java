package com.furgo.nostartstop;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.widget.Toast;

/** Background start, from Settings and from the first start: explains the access it needs, then opens Android's screen. */
final class BackgroundStart {
    private BackgroundStart() {
    }

    /** Returns the dialog, which the caller dismisses when it is destroyed, or null when the head unit cannot do it. */
    static AlertDialog ask(final Activity a) {
        if (!StartListener.available(a)) {
            Toast.makeText(a, Tr.t("This head unit does not allow a background start."), Toast.LENGTH_LONG).show();
            return null;
        }
        boolean on = StartListener.enabled(a);
        AlertDialog dialog = new AlertDialog.Builder(a)
                .setTitle(on ? Tr.t("Background start is on") : Tr.t("Start with the head unit?"))
                .setMessage(Tr.t("Android can start this app in the background when the head unit powers on or wakes, "
                        + "so Switch off at engine start also works when another app was on screen.") + "\n\n"
                        + Tr.t("It uses Android's notification access, because Android starts apps that have it. "
                        + "This app does not read any notification.") + "\n\n"
                        + (on ? Tr.t("To turn it off, switch off No Start-Stop on the next screen.")
                        : Tr.t("On the next screen, switch on No Start-Stop.")))
                .setNegativeButton(Tr.t("Cancel"), null)
                .setPositiveButton(Tr.t("Open settings"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            a.startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
                            LogFile.append(a, "background start: opened notification access settings");
                        } catch (RuntimeException e) {
                            LogFile.append(a, "background start: no notification access settings: " + e);
                            Toast.makeText(a, Tr.t("This head unit has no notification access screen."),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .show();
        // An overlay from another app must not be able to answer it.
        dialog.getWindow().getDecorView().setFilterTouchesWhenObscured(true);
        return dialog;
    }
}
