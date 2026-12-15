package store.part_6_chat;

import store.common.Employee;
import store.common.Role;
import store.part_1_server.ClientHandler;

/** Checks the user states in ChatMediator without the network. */
public class ChatMediatorTest {
    public static void main(String[] args) {
        Employee dana = new Employee("1000", "Dana Danini", "0501234567", "11", 1, 101, Role.SELLER);

        ClientHandler handler = new ClientHandler();
        handler.setEmployee(dana);

        ChatMediator mediator = ChatMediator.getInstance();

        System.out.println("before all: " + mediator.getStateName(dana.getEmployeeNumber()));
        mediator.userOnline(dana);
        System.out.println("after online: " + mediator.getStateName(dana.getEmployeeNumber()));
        mediator.chatReady(handler, 9101);
        System.out.println("after chat ready: " + mediator.getStateName(dana.getEmployeeNumber()));
        mediator.chatReady(handler, 9101);
        System.out.println("after second chat ready: " + mediator.getStateName(dana.getEmployeeNumber()));
        mediator.userOffline(dana);
        mediator.chatReady(handler, 9101);
        System.out.println("after offline: " + mediator.getStateName(dana.getEmployeeNumber()));

        ClientHandler emptyHandler = new ClientHandler();
        mediator.chatReady(emptyHandler, 9101);
        System.out.println("chat ready with no employee did not crash");
    }
}
