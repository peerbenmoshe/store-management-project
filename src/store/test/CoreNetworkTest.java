package store.test;

import store.part_1_client.ClientConnection;
import store.common.Employee;
import store.common.Protocol;
import store.common.Role;
import store.common.StoreException;
import store.part_1_server.DataStore;
import store.part_1_server.Persistable;
import store.part_1_server.RequestRouter;
import store.part_1_server.Server;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * קובץ בדיקות אוטומטיות עבור חלק 1 (ליבה, שרת, לקוח ורשת).
 * בודק את הפרוטוקול, טעינת ושמירת קבצים, עבודה עם שני לקוחות במקביל,
 * שידור ממוקד לסניף (sendToBranch), שידור לכלל הרשת (sendToAll) וניקוי חיבורים בניתוק.
 */
public class CoreNetworkTest {

    public static void main(String[] args) throws Exception {
        System.out.println("Running Part 1 automated tests...\n");

        testProtocolSanitizeAndSplit();
        testDataStoreLifecycle();
        testServerTwoClientsAndPush();

        System.out.println("\nALL TESTS PASSED SUCCESSFULLY!");
    }

    // בודק ניקוי תווים אסורים ופיצול שדות בפרוטוקול
    private static void testProtocolSanitizeAndSplit() {
        String clean = Protocol.sanitize("Hello|world;test,ok\n");
        assertTrue(!clean.contains("|") && !clean.contains(";") && !clean.contains(","),
                "sanitize must remove | ; ,");

        String line = Protocol.build("SELL", "SKU-104", "2", "318765432");
        String[] parts = Protocol.split(line);
        assertTrue(parts.length == 4 && parts[0].equals("SELL") && parts[3].equals("318765432"),
                "split must separate fields accurately");
        assertTrue("CHAT_READY".equals(Protocol.CMD_CHAT_READY),
                "Protocol must define CMD_CHAT_READY");
        System.out.println("[PASS] Protocol sanitize, split and constants");
    }

    // בודק ש-DataStore מפעיל load ו-save על שירותים רשומים
    private static void testDataStoreLifecycle() {
        final boolean[] flags = {false, false}; // [0] = loaded, [1] = saved
        DataStore.getInstance().register(new Persistable() {
            @Override public void load() { flags[0] = true; }
            @Override public void save() { flags[1] = true; }
        });
        DataStore.getInstance().loadAll();
        DataStore.getInstance().saveAll();
        assertTrue(flags[0] && flags[1], "DataStore must call load() and save()");
        System.out.println("[PASS] DataStore loadAll and saveAll");
    }

    // בודק שרת אמיתי עם 2 לקוחות במקביל, PING, שגיאות, PUSH לסניף, PUSH לכולם וניתוק
    private static void testServerTwoClientsAndPush() throws Exception {
        // פקודת בדיקה זמנית שמשייכת לקוח לסניף מסוים
        RequestRouter.getInstance().register("TEST_SET_BRANCH", (client, fields) -> {
            int branchId = Integer.parseInt(fields[1]);
            Employee fake = new Employee("000000001", "Test User", "0500000000",
                    "12345", branchId, branchId * 100, Role.CASHIER);
            client.setEmployee(fake);
            return "branch=" + branchId;
        });
        RequestRouter.getInstance().register("TEST_GET_HOST", (client, fields) -> client.getRemoteHost());

        // פורט 0 אומר למערכת ההפעלה לבחור פורט פנוי לבדיקה
        Server server = new Server(0);
        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        // ממתינים רגע עד שהשרת פותח את ה-ServerSocket
        int port = -1;
        for (int i = 0; i < 50 && port <= 0; i++) {
            Thread.sleep(50);
            port = server.getLocalPort();
        }
        assertTrue(port > 0, "Server must open on a free port");

        ClientConnection client1 = ClientConnection.createTestInstance();
        ClientConnection client2 = ClientConnection.createTestInstance();

        ArrayBlockingQueue<String> push1 = new ArrayBlockingQueue<>(10);
        ArrayBlockingQueue<String> push2 = new ArrayBlockingQueue<>(10);

        client1.addPushListener(Protocol.PUSH_INFO, fields -> push1.offer(fields[2]));
        client2.addPushListener(Protocol.PUSH_INFO, fields -> push2.offer(fields[2]));

        client1.connect("localhost", port);
        client2.connect("localhost", port);

        // 1. בדיקת PING אצל שני הלקוחות
        assertTrue("pong".equals(client1.request(Protocol.CMD_PING)), "Client 1 PING -> pong");
        assertTrue("pong".equals(client2.request(Protocol.CMD_PING)), "Client 2 PING -> pong");
        String remoteHost = client1.request("TEST_GET_HOST");
        assertTrue(remoteHost != null && !remoteHost.isEmpty(), "getRemoteHost must return client IP");

        // 2. בדיקת תשובת שגיאה על פקודה לא קיימת
        boolean caughtError = false;
        try {
            client1.request("NO_SUCH_COMMAND");
        } catch (StoreException e) {
            caughtError = e.getMessage().contains("Unknown command");
        }
        assertTrue(caughtError, "Unknown command must throw StoreException");

        // 3. בדיקת שידור לפי סניף (sendToBranch)
        client1.request("TEST_SET_BRANCH|1");
        client2.request("TEST_SET_BRANCH|2");

        Server.sendToBranch(1, Protocol.build(Protocol.PUSH, Protocol.PUSH_INFO, "OnlyBranch1"));
        assertTrue("OnlyBranch1".equals(push1.poll(2, TimeUnit.SECONDS)),
                "Client 1 must receive PUSH for branch 1");
        assertTrue(push2.poll(300, TimeUnit.MILLISECONDS) == null,
                "Client 2 must NOT receive PUSH for branch 1");

        // 4. בדיקת שידור לכל הרשת (sendToAll)
        Server.sendToAll(Protocol.build(Protocol.PUSH, Protocol.PUSH_INFO, "HelloAll"));
        assertTrue("HelloAll".equals(push1.poll(2, TimeUnit.SECONDS)),
                "Client 1 must receive broadcast PUSH");
        assertTrue("HelloAll".equals(push2.poll(2, TimeUnit.SECONDS)),
                "Client 2 must receive broadcast PUSH");

        // 5. בדיקת ניקוי רשימת החיבורים לאחר ניתוק
        client1.disconnect();
        client2.disconnect();
        Thread.sleep(200);
        assertTrue(Server.getConnectionCount() == 0,
                "Connection count must be 0 after all clients disconnect");

        server.stop();
        System.out.println("[PASS] Server, 2 clients, PING, getRemoteHost, error handling, sendToBranch, sendToAll and disconnect");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("TEST FAILED: " + message);
        }
    }
}
