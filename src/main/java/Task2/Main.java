package Task2;

public class Main {

    public static void main(String[] args) {

        String downMessage =
                "<28>May 13 19:24:22 PUN-041-P01-AG01-J-A7100-NANDED-CITY-10.10.10.10 mib2d[10275]: SNMP_TRAP_LINK_DOWN: ifIndex 516, ifAdminStatus up(1), ifOperStatus down(2), ifName ae1";

        String upMessage =
                "<28>May 13 19:24:22 PUN-041-P01-AG01-J-A7100-NANDED-CITY-10.10.10.10 mib2d[10276]: SNMP_TRAP_LINK_UP: ifIndex 516, ifAdminStatus up(1), ifOperStatus UP(1), ifName ae1";



        MongoManager mongoManager =
                new MongoManager();



        // ================= DOWN MESSAGE =================

        SyslogData downData =
                RegexParser.parseLog(downMessage);

        mongoManager.insertInventory(downData);

        mongoManager.insertEvent(downData);

        mongoManager.updateAlarm(downData);

        mongoManager.updateFSM(downData);



        // ================= UP MESSAGE =================

        SyslogData upData =
                RegexParser.parseLog(upMessage);

        mongoManager.insertEvent(upData);

        mongoManager.updateAlarm(upData);

        mongoManager.updateFSM(upData);



        System.out.println("Syslog Processing Completed");
    }
}