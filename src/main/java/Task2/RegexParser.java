package Task2;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegexParser {

    public static SyslogData parseLog(String log) {

        String regex =
                "(\\d+\\.\\d+\\.\\d+\\.\\d+).*?(SNMP_TRAP_LINK_DOWN|SNMP_TRAP_LINK_UP).*?ifName\\s+(\\w+)";

        Pattern pattern = Pattern.compile(regex);

        Matcher matcher = pattern.matcher(log);

        if (matcher.find()) {

            String ip = matcher.group(1);

            String trapType = matcher.group(2);

            String portName = matcher.group(3);

            return new SyslogData(ip, trapType, portName);
        }

        return null;
    }
}