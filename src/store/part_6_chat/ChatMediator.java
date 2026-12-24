package store.part_6_chat;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Scanner;
import java.util.Vector;

import store.common.ChatMessage;
import store.common.Employee;
import store.common.InvalidInputException;
import store.common.LogType;
import store.common.Role;
import store.part_1_server.ClientHandler;
import store.part_5_customers.Logger;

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

    /** Called by Part 2 before logout or on disconnect: leaves the queue and any chat. */
    public void userOffline(Employee e) {
        Vector<OutgoingMessage> out = new Vector<OutgoingMessage>();
        synchronized (this) {
            ChatUser user = users.remove(e.getEmployeeNumber());
            if (user != null) {
                removeWaiting(user);
                removeFromChat(user, out);
            }
        }
        sendAll(out);
    }

    /** CHAT_LEAVE|chatId: the user leaves the chat and becomes FREE. Leaving twice is harmless. */
    public String leaveChat(ClientHandler client, int chatId) throws InvalidInputException {
        Vector<OutgoingMessage> out = new Vector<OutgoingMessage>();
        synchronized (this) {
            Employee employee = client.getEmployee();
            if (employee == null) throw new InvalidInputException("Please log in first.");
            ChatUser user = users.get(employee.getEmployeeNumber());
            if (user == null) throw new InvalidInputException("Please log in first.");
            ChatSession session = user.getSession();
            if (session == null || session.getChatId() != chatId) {return "left";}
            removeFromChat(user, out);
            user.setState(new FreeState());
            notifyNextWaiting(user, out);
        }
        sendAll(out);
        return "left";
    }

    /**
     * Takes the user out of their session. D5: if they were the host, or only one person is
     * left, the whole session ends. Call only inside the lock.
     */
    private void removeFromChat(ChatUser user, Vector<OutgoingMessage> out) {
        ChatSession session = user.getSession();
        if (session == null) {return;}
        session.removeParticipant(user);
        user.setSession(null);
        if (session.getHost() == user || session.getParticipants().size() <= 1) {
            endSession(session, out);
        }
    }

    /** D10: frees everyone still in the session and closes it. Call only inside the lock. */
    private void endSession(ChatSession session, Vector<OutgoingMessage> out) {
        for (ChatUser participant : session.getParticipants()) {
            participant.setState(new FreeState());
            participant.setSession(null);
            notifyNextWaiting(participant, out);
        }
        sessions.remove(session.getChatId());
        Logger.getInstance().log(LogType.CHAT, "Chat " + session.getChatId() + " ended");
    }

    /** CHAT_READY|port: stores where the client listens, makes the user FREE and checks the queue. */
    public void chatReady(ClientHandler client, int port) {
        Vector<OutgoingMessage> out = new Vector<OutgoingMessage>();
        synchronized (this) {
            Employee employee = client.getEmployee();
            if (employee == null) return;
            ChatUser user = users.get(employee.getEmployeeNumber());
            if (user == null) return;
            if (!(user.getState() instanceof OfflineState)) return;
            user.setHandler(client);
            user.setHost(client.getRemoteHost());
            user.setPort(port);
            user.setState(new FreeState());
            notifyNextWaiting(user, out);
        }
        sendAll(out);
    }

    /**
     * D4: the user just became free, so the first one waiting for their branch is called back.
     * Adds the pushes to 'out'. Call only inside the lock.
     */
    private void notifyNextWaiting(ChatUser freed, Vector<OutgoingMessage> out) {
        int freedBranch = freed.getEmployee().getBranchId();
        LinkedList<ChatRequest> branchQueue = waitingByBranch.get(freedBranch);
        if (branchQueue == null || branchQueue.isEmpty()) {return;}
        ChatRequest firstRequest = branchQueue.getFirst();
        if (firstRequest.getRequester() == freed) {return;}
        ChatUser requester = firstRequest.getRequester();
        removeWaiting(requester);
        String callbackMessage = "PUSH|CALLBACK|" + requester.getEmployee().getEmployeeNumber() + "|" + requester.getEmployee().getFullName() + "|" + requester.getEmployee().getBranchId();
        out.add(new OutgoingMessage(freed.getHandler(), callbackMessage));
        String infoMessage = "PUSH|INFO|" + freed.getEmployee().getFullName() + " from branch " + freedBranch + " was told you called.";
        out.add(new OutgoingMessage(requester.getHandler(), infoMessage));
    }

    /** Sends every collected push. Call only after the lock is released. */
    private void sendAll(Vector<OutgoingMessage> out) {
        for (OutgoingMessage m : out) {
            m.getTo().send(m.getLine());
        }
    }

    /** CHAT_REQUEST|branch: pairs the requester with a free employee there. Returns CONNECTED|... or QUEUED. */
    public String requestChat(ClientHandler client, int targetBranch) throws InvalidInputException {
        Vector<OutgoingMessage> out = new Vector<OutgoingMessage>();
        String reply;
        synchronized (this) {
            ChatUser requester = findUser(client);
            requester.getState().checkCanStartChat();
            reply = requestInLock(requester, targetBranch, out);
        }
        sendAll(out);
        return reply;
    }

    /** CHAT_CALLBACK|employeeNumber (D9): connects to that person if free, else requests their branch. */
    public String callbackChat(ClientHandler client, int employeeNumber) throws InvalidInputException {
        Vector<OutgoingMessage> out = new Vector<OutgoingMessage>();
        String reply = null;
        synchronized (this) {
            ChatUser requester = findUser(client);
            requester.getState().checkCanStartChat();
            ChatUser target = users.get(employeeNumber);
            if (target == null) {
                throw new InvalidInputException("That employee is not online right now");
            }
            if (target == requester) {
                throw new InvalidInputException("You cannot call yourself back");
            }
            if (target.getState().canBePicked()) {
                reply = startChat(requester, target, out);
            }
            else {
                reply = requestInLock(requester, target.getEmployee().getBranchId(), out);
            }
        }
        sendAll(out);
        return reply;
    }

    /**
     * CHAT_SAVE|chatId|time,fromName,text;... : a participant saves the chat before leaving it.
     * The lock is held only for the check; parsing and the file write happen outside it.
     */
    public String saveChat(ClientHandler client, int chatId, String records) throws InvalidInputException {
        synchronized (this) {
            ChatUser user = findUser(client);
            if (user.getSession() == null || user.getSession().getChatId() != chatId) {
                throw new InvalidInputException("You can only save a chat you are in");
            }
        }
        Vector<ChatMessage> messages = parseMessages(records);
        if (messages.isEmpty()) {
            throw new InvalidInputException("There are no messages to save");
        }
        Logger.getInstance().saveChat("" + chatId, messages);
        return "saved";
    }

    /** Turns time,fromName,text;... into messages. */
    private Vector<ChatMessage> parseMessages(String records) throws InvalidInputException {
        Vector<ChatMessage> messages = new Vector<ChatMessage>();
        if (records == null || records.isEmpty()) {return messages;}
        try {
            for (String record : records.split(";")) {
                messages.add(new ChatMessage(new Scanner(record)));
            }
        }
        catch (RuntimeException e) {
            throw new InvalidInputException("The chat could not be saved: a message has a bad format");
        }
        return messages;
    }

    /** CHAT_LIST: open chats with someone from the manager's branch, as chatId,name1,name2;... */
    public synchronized String listChats(ClientHandler client) throws InvalidInputException {
        ChatUser manager = findUser(client);
        if (!isOfRole(manager, Role.SHIFT_MANAGER)) {
            throw new InvalidInputException("Only a shift manager can see open chats");
        }
        StringBuilder sb = new StringBuilder();
        int managerBranch = manager.getEmployee().getBranchId();
        for (ChatSession session : sessions.values()) {
            if (hasMemberFromBranch(session, managerBranch)) {
                sb.append(session.getChatId());
                for (ChatUser participant : session.getParticipants()) {
                    sb.append(",");
                    sb.append(participant.getEmployee().getFullName());
                }
                sb.append(";");
            }
        }
        return sb.toString();
    }

    /** CHAT_JOIN|chatId: a shift manager joins an open chat in their branch. Returns host|port. */
    public synchronized String joinChat(ClientHandler client, int chatId) throws InvalidInputException {
        ChatUser manager = findUser(client);
        if (!isOfRole(manager, Role.SHIFT_MANAGER)) {
            throw new InvalidInputException("Only a shift manager can join a chat");
        }
        manager.getState().checkCanStartChat();
        ChatSession session = sessions.get(chatId);
        if (session == null) {
            throw new InvalidInputException("There is no open chat with id " + chatId);
        }
        if (!hasMemberFromBranch(session, manager.getEmployee().getBranchId())) {
            throw new InvalidInputException("You can only join chats with someone from your branch");
        }
        removeWaiting(manager);
        session.addParticipant(manager);
        manager.setState(new InChatState());
        manager.setSession(session);
        Logger.getInstance().log(LogType.CHAT, manager.getEmployee().getFullName() + " (branch " + manager.getEmployee().getBranchId() + ") joined chat " + session.getChatId());
        ChatUser host = session.getHost();
        return host.getHost() + "|" + host.getPort();
    }

    /** True if someone in the session belongs to this branch. Call only inside the lock. */
    private boolean hasMemberFromBranch(ChatSession session, int branchId) {
        for (ChatUser participant : session.getParticipants()) {
            if (participant.getEmployee().getBranchId() == branchId) {return true;}
        }
        return false;
    }

    /** True if the user has this role. */
    private boolean isOfRole(ChatUser user, Role role) {
        return user.getEmployee().getRole() == role;
    }

    /** The logged-in user behind this connection. Call only inside the lock. */
    private ChatUser findUser(ClientHandler client) throws InvalidInputException {
        Employee employee = client.getEmployee();
        if (employee == null) throw new InvalidInputException("Please log in first.");
        ChatUser user = users.get(employee.getEmployeeNumber());
        if (user == null) throw new InvalidInputException("Please log in first.");
        return user;
    }

    /** D8 + matching + queue for one request. Returns CONNECTED|... or QUEUED. Call only inside the lock. */
    private String requestInLock(ChatUser requester, int targetBranch, Vector<OutgoingMessage> out)
            throws InvalidInputException {
        ChatRequest existingRequest = waitingByUser.get(requester.getEmployee().getEmployeeNumber());
        if (existingRequest != null) {
            int existingBranchRequest = existingRequest.getTargetBranch();
            if (existingBranchRequest == targetBranch) {
                throw new InvalidInputException("You are already waiting for a chat with branch " + existingRequest.getTargetBranch());
            }
            removeWaiting(requester);
        }
        ChatUser picked = findFreeUser(targetBranch, requester);
        if (picked == null) {
            addWaiting(requester, targetBranch);
            return "QUEUED";
        }
        return startChat(requester, picked, out);
    }

    /** Opens a session (picked is the host), marks both IN_CHAT, queues the pushes. Returns CONNECTED|... Call only inside the lock. */
    private String startChat(ChatUser requester, ChatUser picked, Vector<OutgoingMessage> out) {
        ChatSession session = new ChatSession(nextChatId++, picked, requester);
        sessions.put(session.getChatId(), session);
        Logger.getInstance().log(LogType.CHAT, "Chat " + session.getChatId() + " started: " + requester.getEmployee().getFullName() + " (branch " + requester.getEmployee().getBranchId() 
                + ") with " + picked.getEmployee().getFullName() + " (branch " + picked.getEmployee().getBranchId() + ")");
        requester.setState(new InChatState());
        requester.setSession(session);
        picked.setState(new InChatState());
        picked.setSession(session);
        ChatRequest removedRequest = removeWaiting(picked);
        if (removedRequest != null) {
            out.add(new OutgoingMessage(picked.getHandler(),
                    "PUSH|INFO|Your waiting request for branch " + removedRequest.getTargetBranch() + " was cancelled."));
        }
        out.add(new OutgoingMessage(picked.getHandler(), "PUSH|CHAT_START|" + session.getChatId() + "|"
                + requester.getEmployee().getFullName() + "|" + requester.getEmployee().getBranchId()));
        return "CONNECTED|" + session.getChatId() + "|" + picked.getHost() + "|" + picked.getPort() + "|"
                + picked.getEmployee().getFullName() + "|" + picked.getEmployee().getBranchId();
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
