package store.part_6_chat;

import store.common.Employee;
import store.common.InvalidInputException;
import store.common.Role;
import store.part_1_server.ClientHandler;

/** Tests ChatMediator without the network. Each check prints OK or FAIL. */
public class ChatMediatorTest {
    private static ChatMediator mediator = ChatMediator.getInstance();

    public static void main(String[] args) {
        System.out.println("=== 1. States: online, ready, offline ===");
        Employee dana = new Employee("1000", "Dana Danini", "0501234567", "11", 1, 101, Role.SELLER);
        ClientHandler danaHandler = handlerFor(dana);
        check("before login", mediator.getStateName(101), "NONE");
        mediator.userOnline(dana);
        check("after userOnline", mediator.getStateName(101), "OFFLINE");
        mediator.chatReady(danaHandler, 9101);
        check("after CHAT_READY", mediator.getStateName(101), "FREE");
        mediator.chatReady(danaHandler, 9101);
        check("second CHAT_READY changes nothing", mediator.getStateName(101), "FREE");
        mediator.userOffline(dana);
        mediator.chatReady(danaHandler, 9101);
        check("CHAT_READY after logout does not bring her back", mediator.getStateName(101), "NONE");
        mediator.chatReady(new ClientHandler(null), 9101);
        System.out.println("OK   CHAT_READY with no employee did not crash");

        System.out.println("\n=== 2. Matching: Dana (branch 1) asks branch 2 ===");
        Employee avi = new Employee("1001", "Avi Avivi", "0529876543", "10", 2, 201, Role.SELLER);
        ClientHandler aviHandler = login(avi, 9201);
        login(dana, danaHandler, 9101);
        check("reply to Dana", request(danaHandler, 2), "CONNECTED|1|localhost|9201|Avi Avivi|2");
        check("Dana", mediator.getStateName(101), "IN_CHAT");
        check("Avi", mediator.getStateName(201), "IN_CHAT");
        check("Dana asks again", request(danaHandler, 2), "ERROR: You are already in a chat.");

        System.out.println("\n=== 3. Queue and D8: Free User (branch 1) asks empty branches ===");
        Employee free = new Employee("1002", "Free User", "0541111112", "13", 1, 102, Role.SELLER);
        ClientHandler freeHandler = login(free, 9102);
        check("asks branch 3", request(freeHandler, 3), "QUEUED");
        check("queue of branch 3", "" + mediator.getQueueSize(3), "1");
        check("asks branch 3 again", request(freeHandler, 3),
                "ERROR: You are already waiting for a chat with branch 3");
        check("asks branch 4 (replaces)", request(freeHandler, 4), "QUEUED");
        check("queue of branch 3", "" + mediator.getQueueSize(3), "0");
        check("queue of branch 4", "" + mediator.getQueueSize(4), "1");

        System.out.println("\n=== 4. D3: Bon (branch 4) asks branch 1; Dana is busy, Free User is picked ===");
        Employee bon = new Employee("1003", "Bon Bonito", "0542222223", "14", 4, 401, Role.SELLER);
        ClientHandler bonHandler = login(bon, 9401);
        check("reply to Bon", request(bonHandler, 1), "CONNECTED|2|localhost|9102|Free User|1");
        System.out.println("     (above: Free User gets INFO about branch 4, then CHAT_START)");
        check("Free User", mediator.getStateName(102), "IN_CHAT");
        check("queue of branch 4", "" + mediator.getQueueSize(4), "0");

        System.out.println("\n=== 5. Logout leaves the queue ===");
        Employee gil = new Employee("1004", "Gil Gilad", "0543333334", "15", 3, 301, Role.SELLER);
        ClientHandler gilHandler = login(gil, 9301);
        check("Gil asks branch 5", request(gilHandler, 5), "QUEUED");
        check("queue of branch 5", "" + mediator.getQueueSize(5), "1");
        mediator.userOffline(gil);
        check("queue of branch 5 after logout", "" + mediator.getQueueSize(5), "0");
        check("Gil", mediator.getStateName(301), "NONE");

        System.out.println("\n=== 6. Callback ===");
        Employee hana = new Employee("1005", "Hana Hanani", "0544444445", "16", 1, 103, Role.SELLER);
        ClientHandler hanaHandler = login(hana, 9103);
        check("Hana asks branch 6", request(hanaHandler, 6), "QUEUED");
        Employee ido = new Employee("1006", "Ido Idoni", "0545555556", "17", 6, 601, Role.SELLER);
        ClientHandler idoHandler = login(ido, 9601);
        login(ido, 9601);
        System.out.println("     (above: Ido gets CALLBACK about Hana, Hana gets INFO)");
        check("branch 6 queue size", "" + mediator.getQueueSize(6), "0");
        check("Hana (a callback opens no chat)", mediator.getStateName(103), "FREE");
        check("Ido", mediator.getStateName(601), "FREE");

        System.out.println("\n=== 7. Leave chat, remove from chat, end session ===");
        check("Hana requests branch 2", request(hanaHandler, 2), "QUEUED");
        check("Dana leaves chat", leave(danaHandler, 1), "left");
        check("Dana state", mediator.getStateName(danaHandler.getEmployee().getEmployeeNumber()), "FREE");
        check("Avi state", mediator.getStateName(aviHandler.getEmployee().getEmployeeNumber()), "FREE");
        check("Dana leaves chat again", leave(danaHandler, 1), "left");
        mediator.userOffline(bon);
        check("Free User state", mediator.getStateName(freeHandler.getEmployee().getEmployeeNumber()), "FREE");

        System.out.println("\n=== 8. Callback chat ===");
        check("Hana call backs Ido", callback(hanaHandler, idoHandler.getEmployee().getEmployeeNumber()), "CONNECTED|3|localhost|9601|Ido Idoni|6");
        check("Hana state", mediator.getStateName(hanaHandler.getEmployee().getEmployeeNumber()), "IN_CHAT");
        check("Ido state", mediator.getStateName(idoHandler.getEmployee().getEmployeeNumber()), "IN_CHAT");
        check("Free User call backs Ido", callback(freeHandler, idoHandler.getEmployee().getEmployeeNumber()), "QUEUED");
        check("branch 6 queue size", "" + mediator.getQueueSize(6), "1");
        check("Dana call backs offline employee", callback(danaHandler, 999), "ERROR: That employee is not online right now");
        check("Dana call backs herself", callback(danaHandler, danaHandler.getEmployee().getEmployeeNumber()), "ERROR: You cannot call yourself back");

        System.out.println("\n=== 9. Join chat as manager ===");
        check("Dana requests branch 2", request(danaHandler, 2), "CONNECTED|4|localhost|9201|Avi Avivi|2");
        Employee yossi = new Employee("1007", "Yossi Yosif", "0546666667", "18", 2, 202, Role.SHIFT_MANAGER);
        ClientHandler yossiHandler = login(yossi, 9202);
        check("Yossi lists chats", listChats(yossiHandler), "4,Avi Avivi,Dana Danini;");
        check("Avi lists chats", listChats(aviHandler), "ERROR: Only a shift manager can see open chats");
        check("Yossi joins chat 99", joinChat(yossiHandler, 99), "ERROR: There is no open chat with id 99");
        check("Yossi joins chat 3", joinChat(yossiHandler, 3), "ERROR: You can only join chats with someone from your branch");
        check("Yossi joins chat 4", joinChat(yossiHandler, 4), "localhost|9201");
        check("Yossi state", mediator.getStateName(yossiHandler.getEmployee().getEmployeeNumber()), "IN_CHAT");
        check("Yossi joins chat 4", joinChat(yossiHandler, 4), "ERROR: You are already in a chat.");
        check("Dana leaves chat 4", leave(danaHandler, 4), "left");
        check("Dana state", mediator.getStateName(danaHandler.getEmployee().getEmployeeNumber()), "FREE");
        check("Yossi state", mediator.getStateName(yossiHandler.getEmployee().getEmployeeNumber()), "IN_CHAT");
        check("Avi state", mediator.getStateName(aviHandler.getEmployee().getEmployeeNumber()), "IN_CHAT");

        System.out.println("\n=== 10. Save chat ===");
        check("Avi saves chat 4", save(aviHandler, 4, "2026-12-24T10:05,Avi Avivi,hi;2026-12-24T10:06,Yossi Yosif,hello" ), "saved");
        check("Dana saves chat 4", save(danaHandler, 4,  "2026-12-24T10:05,Avi Avivi,hi;2026-12-24T10:06,Yossi Yosif,hello"), "ERROR: You can only save a chat you are in");
        check("Avi saves empty chat 4", save(aviHandler, 4, ""), "ERROR: There are no messages to save");
        check("Avi saves bad record", save(aviHandler, 4, "yesterday,Avi,hi"), "ERROR: The chat could not be saved: a message has a bad format");
    }

    /** A fake connection that belongs to this employee. */
    private static ClientHandler handlerFor(Employee e) {
        ClientHandler h = new ClientHandler(null) {
            // no socket in this test: print what would be sent, and use a fixed host
            public synchronized void send(String line) {
                System.out.println("[to " + getEmployee().getFullName() + "] " + line);
            }

            public String getRemoteHost() {
                return "localhost";
            }
        };
        h.setEmployee(e);
        return h;
    }

    /** userOnline + CHAT_READY with a new connection. */
    private static ClientHandler login(Employee e, int port) {
        ClientHandler h = handlerFor(e);
        login(e, h, port);
        return h;
    }

    /** userOnline + CHAT_READY with an existing connection. */
    private static void login(Employee e, ClientHandler h, int port) {
        mediator.userOnline(e);
        mediator.chatReady(h, port);
    }

    /** CHAT_REQUEST; returns the reply, or "ERROR: " + the message. */
    private static String request(ClientHandler h, int branch) {
        try {
            return mediator.requestChat(h, branch);
        } catch (InvalidInputException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    /** CHAT_LEAVE; returns the reply, or "ERROR: " + the message. */
    private static String leave(ClientHandler h, int chatId) {
        try {
            return mediator.leaveChat(h, chatId);
        }
        catch (InvalidInputException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    /** CHAT_CALLBACK; returns the reply, or "ERROR: " + the message. */
    private static String callback(ClientHandler h, int employeeNumber) {
        try {
            return mediator.callbackChat(h, employeeNumber);
        }
        catch (InvalidInputException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    /** CHAT_LIST; returns the reply, or "ERROR: " + the message. */
    private static String listChats(ClientHandler h) {
        try {
            return mediator.listChats(h);
        }
        catch (InvalidInputException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    /** CHAT_JOIN; returns the reply, or "ERROR: " + the message. */
    private static String joinChat(ClientHandler h, int chatId) {
        try {
            return mediator.joinChat(h, chatId);
        }
        catch (InvalidInputException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    /** CHAT_SAVE; returns the reply, or "ERROR: " + the message. */
    private static String save(ClientHandler h, int chatId, String records) {
        try {
            return mediator.saveChat(h, chatId, records);
        }
        catch (InvalidInputException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    /** Prints OK if actual equals expected, otherwise FAIL with both values. */
    private static void check(String what, String actual, String expected) {
        if (actual.equals(expected)) {
            System.out.println("OK   " + what + ": " + actual);
        } else {
            System.out.println("FAIL " + what + ": got " + actual + ", expected " + expected);
        }
    }
}
