package Task2;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import org.bson.Document;

public class MongoManager {

    MongoClient mongoClient;

    MongoDatabase database;

    MongoCollection<Document> inventoryCollection;

    MongoCollection<Document> eventCollection;

    MongoCollection<Document> alarmCollection;

    MongoCollection<Document> fsmCollection;



    public MongoManager() {

        mongoClient =
                MongoClients.create("mongodb://localhost:27017");

        database =
                mongoClient.getDatabase("syslog_monitor");

        inventoryCollection =
                database.getCollection("Inventory");

        eventCollection =
                database.getCollection("Event");

        alarmCollection =
                database.getCollection("Alarm");

        fsmCollection =
                database.getCollection("Fsm");
    }



    // ================= INVENTORY =================

    public void insertInventory(SyslogData data) {

        Document existing =
                inventoryCollection.find(
                        new Document("ip", data.getIp())
                ).first();

        if (existing == null) {

            Document inventory = new Document()
                    .append("id", 1)
                    .append("ip", data.getIp())
                    .append("vendor", "Juniper")
                    .append("model", "A7100")
                    .append("role", "Aggregation")
                    .append("type", "Interface");

            inventoryCollection.insertOne(inventory);

            System.out.println("Inventory Inserted");
        }
    }



    // ================= EVENT =================

    public void insertEvent(SyslogData data) {

        long count = eventCollection.countDocuments();

        Document event = new Document()
                .append("eventId", count + 1)
                .append("ip", data.getIp())
                .append("portName", data.getPortName())
                .append("eventType", data.getTrapType());

        eventCollection.insertOne(event);

        System.out.println("Event Inserted");
    }



    // ================= ALARM =================

    public void updateAlarm(SyslogData data) {

        Document existing =
                alarmCollection.find(
                        new Document("ip", data.getIp())
                                .append("portName", data.getPortName())
                ).first();

        if (data.getTrapType().contains("DOWN")) {

            if (existing == null) {

                Document alarm = new Document()
                        .append("alarmId", 1)
                        .append("ip", data.getIp())
                        .append("portName", data.getPortName())
                        .append("state", "OPEN");

                alarmCollection.insertOne(alarm);

                System.out.println("Alarm Opened");
            }

        } else {

            alarmCollection.updateOne(
                    new Document("ip", data.getIp())
                            .append("portName", data.getPortName()),

                    new Document(
                            "$set",
                            new Document("state", "CLEAR")
                    )
            );

            System.out.println("Alarm Cleared");
        }
    }



    // ================= FSM =================

    public void updateFSM(SyslogData data) {

        String state =
                data.getTrapType().contains("DOWN")
                        ? "DOWN"
                        : "UP";

        Document existing =
                fsmCollection.find(
                        new Document("ip", data.getIp())
                                .append("portName", data.getPortName())
                ).first();

        if (existing == null) {

            Document fsm = new Document()
                    .append("id", 1)
                    .append("ip", data.getIp())
                    .append("portName", data.getPortName())
                    .append("state", state);

            fsmCollection.insertOne(fsm);

        } else {

            fsmCollection.updateOne(
                    new Document("ip", data.getIp())
                            .append("portName", data.getPortName()),

                    new Document(
                            "$set",
                            new Document("state", state)
                    )
            );
        }

        System.out.println("FSM Updated");
    }
}