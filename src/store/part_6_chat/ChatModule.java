package store.part_6_chat;

import store.common.InvalidInputException;
import store.common.Protocol;
import store.common.Role;
import store.common.StoreException;
import store.part_1_server.ClientHandler;
import store.part_1_server.CommandHandler;
import store.part_1_server.RequestRouter;
import store.part_2_auth.Permissions;

/** Connects the CHAT_* command words to ChatMediator. Part 1 calls registerAll() once on start. */
public class ChatModule {

    /** Registers one handler (a command object) per chat command. */
    public static void registerAll() {
        RequestRouter router = RequestRouter.getInstance();

        // CHAT_READY|port
        router.register(Protocol.CMD_CHAT_READY, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                int port = readInt(fields, 1, "port");
                ChatMediator.getInstance().chatReady(client, port);
                return "ready";
            }
        });

        // CHAT_REQUEST|targetBranchId
        router.register(Protocol.CMD_CHAT_REQUEST, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                int branchId = readInt(fields, 1, "branch number");
                return ChatMediator.getInstance().requestChat(client, branchId);
            }
        });

        // CHAT_LEAVE|chatId
        router.register(Protocol.CMD_CHAT_LEAVE, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                int chatId = readInt(fields, 1, "chat number");
                return ChatMediator.getInstance().leaveChat(client, chatId);
            }
        });

        // CHAT_LIST
        router.register(Protocol.CMD_CHAT_LIST, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireRole(client, Role.SHIFT_MANAGER);
                return ChatMediator.getInstance().listChats(client);
            }
        });

        // CHAT_JOIN|chatId
        router.register(Protocol.CMD_CHAT_JOIN, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireRole(client, Role.SHIFT_MANAGER);
                int chatId = readInt(fields, 1, "chat number");
                return ChatMediator.getInstance().joinChat(client, chatId);
            }
        });

        // CHAT_CALLBACK|employeeNumber
        router.register(Protocol.CMD_CHAT_CALLBACK, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                int employeeNumber = readInt(fields, 1, "employee number");
                return ChatMediator.getInstance().callbackChat(client, employeeNumber);
            }
        });

        // CHAT_SAVE|chatId|time,fromName,text;...
        router.register(Protocol.CMD_CHAT_SAVE, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                int chatId = readInt(fields, 1, "chatId");
                String records = fields.length < 3 ? "" : fields[2];
                return ChatMediator.getInstance().saveChat(client, chatId, records);
            }
        });
    }

    /** Reads fields[index] as a number; a missing or non-number field is a readable error. */
    private static int readInt(String[] fields, int index, String what) throws InvalidInputException {
        if (fields.length <= index) {
            throw new InvalidInputException("The " + what + " is missing.");
        }
        try {
            return Integer.parseInt(fields[index].trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("The " + what + " must be a number.");
        }
    }
}
