package it.sirena.tapo;

import android.app.Notification;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** Reads notifications (never dismisses them) and starts the siren on a Tapo one. */
public class TapoListener extends NotificationListenerService {
    @Override
    public void onListenerConnected() {
        // The system rebinds the listener after the process dies: restore a volume left raised.
        if (!Siren.isRinging()) Siren.stop(this);
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        // Never read other apps' notification content.
        if (!AlarmFilter.TAPO_PACKAGE.equals(sbn.getPackageName())) return;
        Notification n = sbn.getNotification();
        int flags = n.flags;
        String text = n.extras.getCharSequence(Notification.EXTRA_TITLE, "") + " "
                + n.extras.getCharSequence(Notification.EXTRA_TEXT, "");
        if (AlarmFilter.shouldRing(sbn.getPackageName(), text,
                (flags & Notification.FLAG_GROUP_SUMMARY) != 0,
                (flags & Notification.FLAG_ONGOING_EVENT) != 0,
                Siren.isRinging())) {
            Siren.start(this);
        }
    }
}
