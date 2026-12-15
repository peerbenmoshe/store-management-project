package store.part_6_chat;

import store.common.Employee;
import store.common.Role;
import store.part_1_server.ClientHandler;
import store.common.InvalidInputException;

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

        Employee avi = new Employee("1001", "Avi Avivi", "0529876543", "10", 2, 201, Role.SELLER);
        ClientHandler aviHandler = new ClientHandler();
        aviHandler.setEmployee(avi);
        mediator.userOnline(avi);
        mediator.chatReady(aviHandler, 9201);
        mediator.userOnline(dana);
        mediator.chatReady(handler, 9101);

        try {
            String response = mediator.requestChat(handler, 2);
            System.out.println("request chat response: " + response);
            System.out.println("dana after request chat: " + mediator.getStateName(dana.getEmployeeNumber()));
            System.out.println("avi after request chat: " + mediator.getStateName(avi.getEmployeeNumber()));
        }
        catch (InvalidInputException e) {
            System.out.println("request chat failed: " + e.getMessage());
        }

        try {
            String response = mediator.requestChat(handler, 2);
            System.out.println("request chat response: " + response);
        }
        catch (InvalidInputException e) {
            System.out.println("request chat failed: " + e.getMessage());
        }

        Employee freeUser = new Employee("1002", "Free User", "0541111112", "13", 1, 102, Role.SELLER);
        ClientHandler freeHandler = new ClientHandler();
        freeHandler.setEmployee(freeUser);
        mediator.userOnline(freeUser);
        mediator.chatReady(freeHandler, 9102);
        try {
           String response = mediator.requestChat(freeHandler, 3);
           System.out.println("request chat response: " + response);
        }
        catch (InvalidInputException e) {
            System.out.println("request chat failed: " + e.getMessage());
        }
    }
}
