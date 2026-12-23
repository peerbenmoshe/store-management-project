package store.part_6_chat;

import java.util.HashMap;
import java.util.LinkedList;

import store.common.Employee;
import store.common.InvalidInputException;
import store.part_1_server.ClientHandler;

/**
 * Mediator: decides who chats with whom and hands out addresses; the text goes client to client.
 * All shared data is used only inside this object's lock.
 */
public class ChatMediator {
    private static ChatMediator instance;

    private final HashMap<Integer, ChatUser> users = new HashMap<Integer, ChatUser>();       // by employee number
    private final HashMap<Integer, ChatSession> sessions = new HashMap<Integer, ChatSession>(); // by chatId
    private final HashMap<Integer, LinkedList<ChatRequest>> waitingByBranch = new HashMap<Integer, LinkedList<ChatRequest>>(); // FIFO per target branch
    private final HashMap<Integer, ChatRequest> waitingByUser = new HashMap<Integer, ChatRequest>(); // by requester's number
    private int nextChatId = 1;

    private ChatMediator() { }

    public static synchronized ChatMediator getInstance() {
        if (instance == null) instance = new ChatMediator();
        return instance;
    }

    /** Called by Part 2 after login. The user stays OFFLINE until CHAT_READY. */
    public synchronized void userOnline(Employee e) {
        ChatUser user = new ChatUser(e);
        users.put(e.getEmployeeNumber(), user);
    }

    /** Called by Part 2 before logout or on disconnect. */
    public synchronized void userOffline(Employee e) {
        ChatUser user = users.remove(e.getEmployeeNumber());
        if (user != null) {
            removeWaiting(user);
        }
    }

    /** CHAT_READY|port: stores where the client listens and makes the user FREE. */
    public synchronized void chatReady(ClientHandler client, int port) {
        Employee employee = client.getEmployee();
        if (employee == null) return;
        ChatUser user = users.get(employee.getEmployeeNumber());
        if (user == null) return;
        if (!(user.getState() instanceof OfflineState)) return;
        user.setHandler(client);
        user.setHost(client.getRemoteHost());
        user.setPort(port);
        user.setState(new FreeState());
    }

    /** CHAT_REQUEST|branch: pairs the requester with a free employee there. Returns CONNECTED|... or QUEUED. */
    public String requestChat(ClientHandler client, int targetBranch) throws InvalidInputException {
        ChatUser requester = null;
        ChatUser picked = null;
        ChatSession session = null;
        String pushString = null;
        String replyString = null;
        String infoString = null;

        synchronized (this) {
            Employee employee = client.getEmployee();
            if (employee == null) throw new InvalidInputException("Please log in first.");
            requester = users.get(employee.getEmployeeNumber());
            if (requester == null) throw new InvalidInputException("Please log in first.");
            ChatState requesterState = requester.getState();
            requesterState.checkCanStartChat();
            ChatRequest existingRequest = waitingByUser.get(requester.getEmployee().getEmployeeNumber());
            if (existingRequest != null) {
                int existingBranchRequest = existingRequest.getTargetBranch();
                if (existingBranchRequest == targetBranch) {
                    throw new InvalidInputException("You are already waiting for a chat with branch " + existingRequest.getTargetBranch());
                }
                removeWaiting(requester);
            }
            picked = findFreeUser(targetBranch, requester);
            if (picked == null) {
                addWaiting(requester, targetBranch);
                return "QUEUED";
            }
            session = new ChatSession(nextChatId++, picked, requester);
            sessions.put(session.getChatId(), session);
            requester.setState(new InChatState());
            requester.setSession(session);
            picked.setState(new InChatState());
            picked.setSession(session);
            ChatRequest removedRequest = removeWaiting(picked);
            if (removedRequest != null) {
                infoString = "PUSH|INFO|Your waiting request for branch " + removedRequest.getTargetBranch() + " was cancelled.";
            }

            pushString = "PUSH|CHAT_START|" + session.getChatId() + "|" + requester.getEmployee().getFullName() + "|" + requester.getEmployee().getBranchId();
            replyString = "CONNECTED|" + session.getChatId() + "|" + picked.getHost() + "|" + picked.getPort() + "|" + picked.getEmployee().getFullName() + "|" + picked.getEmployee().getBranchId();
        }

        // send only after the lock is released
        if (infoString != null) {
            picked.getHandler().send(infoString);
        }
        picked.getHandler().send(pushString);
        return replyString;
    }

    /** Puts the user at the end of the branch's queue. Call only inside the lock. */
    private void addWaiting(ChatUser user, int branchId) {
        LinkedList<ChatRequest> queue = waitingByBranch.get(branchId);
        if (queue == null) {
            queue = new LinkedList<ChatRequest>();
            waitingByBranch.put(branchId, queue);
        }
        ChatRequest request = new ChatRequest(user, branchId);
        queue.addLast(request);
        waitingByUser.put(user.getEmployee().getEmployeeNumber(), request);
    }

    /** Removes the user's waiting request from both maps; returns it, or null if there was none. Call only inside the lock. */
    private ChatRequest removeWaiting(ChatUser user) {
        ChatRequest request = waitingByUser.remove(user.getEmployee().getEmployeeNumber());
        if (request == null) {
            return null;
        }
        LinkedList<ChatRequest> queue = waitingByBranch.get(request.getTargetBranch());
        if (queue != null) {
            queue.remove(request);
        }
        return request;
    }

    /** For tests: how many requests wait for this branch. */
    public synchronized int getQueueSize(int branchId) {
        LinkedList<ChatRequest> queue = waitingByBranch.get(branchId);
        if (queue == null) return 0;
        return queue.size();
    }

    /** First free user in the branch, never the requester; null if none. Call only inside the lock. */
    private ChatUser findFreeUser(int branchId, ChatUser requester) {
        for (ChatUser user : users.values()) {
            if (user.getEmployee().getBranchId() == branchId) {
                if (user != requester && user.getState().canBePicked()) {
                    return user;
                } 
            }
        }
        return null;
    }

    /** For tests: the user's state name, or NONE if they have no record. */
    public synchronized String getStateName(int employeeNumber) {
        ChatUser user = users.get(employeeNumber);
        if (user == null) return "NONE";
        return user.getState().getName();
    }
}
