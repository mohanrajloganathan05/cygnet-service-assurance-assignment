package Task1;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import com.sun.management.OperatingSystemMXBean;

import org.bson.Document;

import org.snmp4j.*;
import org.snmp4j.event.ResponseEvent;
import org.snmp4j.mp.SnmpConstants;
import org.snmp4j.smi.*;
import org.snmp4j.transport.DefaultUdpTransportMapping;

import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;

public class SystemMetricsTracker {

    public static void main(String[] args) throws Exception {

        // ================= MONGODB CONNECTION =================

        MongoClient mongoClient =
                MongoClients.create("mongodb://localhost:27017");

        MongoDatabase database =
                mongoClient.getDatabase("network_monitor");

        MongoCollection<Document> cpuCollection =
                database.getCollection("cpu_utilization");

        MongoCollection<Document> memoryCollection =
                database.getCollection("memory_utilization");

        MongoCollection<Document> interfaceCollection =
                database.getCollection("interface_status");



        // ================= CPU UTILIZATION =================

        OperatingSystemMXBean osBean =
                (OperatingSystemMXBean)
                        ManagementFactory.getOperatingSystemMXBean();

        // Wait before reading CPU load
        Thread.sleep(1000);

        double cpuLoad = osBean.getSystemCpuLoad() * 100;

        // Prevent invalid negative values
        if (cpuLoad < 0) {
            cpuLoad = 0;
        }

        Document cpuDoc = new Document()
                .append("cpu_usage", cpuLoad)
                .append("timestamp", LocalDateTime.now().toString());

        cpuCollection.insertOne(cpuDoc);

        System.out.println("CPU Usage: " + cpuLoad);
        System.out.println("CPU Usage Stored Successfully");



        // ================= MEMORY UTILIZATION =================

        Runtime runtime = Runtime.getRuntime();

        long totalMemory =
                runtime.totalMemory() / (1024 * 1024);

        long freeMemory =
                runtime.freeMemory() / (1024 * 1024);

        long usedMemory =
                totalMemory - freeMemory;

        Document memoryDoc = new Document()
                .append("total_memory_mb", totalMemory)
                .append("used_memory_mb", usedMemory)
                .append("timestamp", LocalDateTime.now().toString());

        memoryCollection.insertOne(memoryDoc);

        System.out.println("Memory Usage Stored Successfully");



        // ================= SNMP INTERFACE STATUS =================

        TransportMapping transport =
                new DefaultUdpTransportMapping();

        Snmp snmp = new Snmp(transport);

        transport.listen();

        CommunityTarget target = new CommunityTarget();

        target.setCommunity(new OctetString("public"));

        target.setAddress(
                GenericAddress.parse("udp:127.0.0.1/161"));

        target.setRetries(2);

        target.setTimeout(1500);

        target.setVersion(SnmpConstants.version2c);

        PDU pdu = new PDU();

        pdu.add(
                new VariableBinding(
                        new OID("1.3.6.1.2.1.2.2.1.8")));

        pdu.setType(PDU.GETNEXT);

        ResponseEvent response =
                snmp.send(pdu, target);

        String status = "Unknown";

        if (response.getResponse() != null) {

            VariableBinding vb =
                    response.getResponse().get(0);

            int value =
                    vb.getVariable().toInt();

            if (value == 1) {
                status = "UP";
            }
            else if (value == 2) {
                status = "DOWN";
            }
        }

        Document interfaceDoc = new Document()
                .append("interface_status", status)
                .append("timestamp", LocalDateTime.now().toString());

        interfaceCollection.insertOne(interfaceDoc);

        System.out.println("Interface Status: " + status);
        System.out.println("Interface Status Stored Successfully");



        // ================= CLOSE CONNECTIONS =================

        snmp.close();

        mongoClient.close();

        System.out.println("All Data Stored Successfully");
    }
}