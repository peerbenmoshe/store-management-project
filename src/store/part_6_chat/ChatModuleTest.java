package store.part_6_chat;

import store.common.Employee;
import store.common.Role;
import store.part_1_server.ClientHandler;
import store.part_1_server.RequestRouter;

/** Sends full protocol lines through the router, the way the server will. Each check prints OK or FAIL. */
public class ChatModuleTest {
    private static RequestRouter router = RequestRouter.getInstance();

    public static void main(String[] args) {
        ChatModule.registerAll();
        ChatMediator mediator = ChatMediator.getInstance();

        Employee dana = new Employee("1000", "Dana Danini", "0501234567", "11", 1, 101, Role.SELLER);
        Employee avi = new Employee("1001", "Avi Avivi", "0529876543", "10", 2, 201, Role.SELLER);
        Employee yossi = new Employee("1007", "Yossi Yosif", "0546666667", "18", 2, 202, Role.SHIFT_MANAGER);
        ClientHandler danaH = handlerFor(dana);
        ClientHandler aviH = handlerFor(avi);
        ClientHandler yossiH = handlerFor(yossi);
        ClientHandler guestH = new ClientHandler();

        System.out.println("=== 1. Bad input ===");
        check("not logged in", router.route(guestH, "CHAT_REQUEST|2"), "ERROR|Please log in first.");
        mediator.userOnline(dana);
        check("no port", router.route(danaH, "CHAT_READY"), "ERROR|The port is missing.");
        check("port not a number", router.route(danaH, "CHAT_READY|abc"), "ERROR|The port must be a number.");

        System.out.println("\n=== 2. Ready and request ===");
        check("Dana ready", router.route(danaH, "CHAT_READY|9101"), "OK|ready");
        mediator.userOnline(avi);
        check("Avi ready", router.route(aviH, "CHAT_READY|9201"), "OK|ready");
        check("Dana asks branch 2", router.route(danaH, "CHAT_REQUEST|2"), "OK|CONNECTED|1|localhost|9201|Avi Avivi|2");

        System.out.println("\n=== 3. Manager list and join ===");
        mediator.userOnline(yossi);
        check("Yossi ready", router.route(yossiH, "CHAT_READY|9202"), "OK|ready");
        check("Avi lists (seller)", router.route(aviH, "CHAT_LIST"), "ERROR|You are not allowed to do this.");
        check("Yossi lists", router.route(yossiH, "CHAT_LIST"), "OK|1,Avi Avivi,Dana Danini;");
        check("Yossi joins 1", router.route(yossiH, "CHAT_JOIN|1"), "OK|localhost|9201");

        System.out.println("\n=== 4. Save and leave ===");
        check("Dana saves", router.route(danaH, "CHAT_SAVE|1|2026-12-24T10:05,Dana Danini,hi"), "OK|saved");
        check("Dana saves nothing", router.route(danaH, "CHAT_SAVE|1|"), "ERROR|There are no messages to save");
        check("Dana leaves", router.route(danaH, "CHAT_LEAVE|1"), "OK|left");
        check("Avi leaves (host)", router.route(aviH, "CHAT_LEAVE|1"), "OK|left");
        check("Yossi is free again", mediator.getStateName(202), "FREE");

        System.out.println("\n=== 5. Callback ===");
        check("Dana calls back Avi", router.route(danaH, "CHAT_CALLBACK|201"), "OK|CONNECTED|2|localhost|9201|Avi Avivi|2");
        check("Yossi calls back x", router.route(yossiH, "CHAT_CALLBACK|x"), "ERROR|The employee number must be a number.");
    }

    /** A fake connection that belongs to this employee. */
    private static ClientHandler handlerFor(Employee e) {
        ClientHandler h = new ClientHandler();
        h.setEmployee(e);
        return h;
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
