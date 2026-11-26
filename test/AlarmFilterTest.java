import it.sirena.tapo.AlarmFilter;

// Plain self-check, no framework: run with ./test.sh
public class AlarmFilterTest {
    static int failures = 0;

    static void check(String name, boolean expected, boolean actual) {
        if (expected != actual) {
            failures++;
            System.out.println("FAIL " + name + ": expected " + expected);
        } else {
            System.out.println("ok   " + name);
        }
    }

    public static void main(String[] args) {
        String tapo = AlarmFilter.TAPO_PACKAGE;
        String alarm = "Allarme Intrusione!!";
        check("Tapo intrusion rings", true, AlarmFilter.shouldRing(tapo, alarm, false, false, false));
        check("case does not matter", true, AlarmFilter.shouldRing(tapo, "ALLARME INTRUSIONE", false, false, false));
        check("other Tapo notification is ignored", false, AlarmFilter.shouldRing(tapo, "Batteria scarica", false, false, false));
        check("null text is ignored", false, AlarmFilter.shouldRing(tapo, null, false, false, false));
        check("other app is ignored", false, AlarmFilter.shouldRing("com.whatsapp", alarm, false, false, false));
        check("null package is ignored", false, AlarmFilter.shouldRing(null, alarm, false, false, false));
        check("group summary is ignored", false, AlarmFilter.shouldRing(tapo, alarm, true, false, false));
        check("ongoing (live view) is ignored", false, AlarmFilter.shouldRing(tapo, alarm, false, true, false));
        check("already ringing is ignored", false, AlarmFilter.shouldRing(tapo, alarm, false, false, true));
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag("tr"));
        check("Turkish locale still matches", true, AlarmFilter.shouldRing(tapo, "ALLARME INTRUSIONE", false, false, false));
        if (failures > 0) {
            System.out.println(failures + " failed");
            System.exit(1);
        }
        System.out.println("all passed");
    }
}
