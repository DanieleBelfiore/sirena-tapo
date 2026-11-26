package it.sirena.tapo;

import java.util.Locale;

public final class AlarmFilter {
    public static final String TAPO_PACKAGE = "com.tplink.iot";

    private AlarmFilter() {}

    /** @param text title and body of the notification, joined (Tapo: "Allarme" / "Allarme Intrusione!!") */
    public static boolean shouldRing(String pkg, String text, boolean isGroupSummary, boolean isOngoing, boolean alreadyRinging) {
        // Ongoing = Tapo's own persistent notifications (live view, two-way audio), never an alarm.
        return !alreadyRinging && TAPO_PACKAGE.equals(pkg) && !isGroupSummary && !isOngoing
                && text != null && text.toLowerCase(Locale.ROOT).contains("intrusione");
    }
}
