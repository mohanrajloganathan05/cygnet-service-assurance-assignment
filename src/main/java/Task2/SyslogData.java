package Task2;

public class SyslogData {

    private String ip;
    private String trapType;
    private String portName;

    public SyslogData(String ip, String trapType, String portName) {

        this.ip = ip;
        this.trapType = trapType;
        this.portName = portName;
    }

    public String getIp() {
        return ip;
    }

    public String getTrapType() {
        return trapType;
    }

    public String getPortName() {
        return portName;
    }
}