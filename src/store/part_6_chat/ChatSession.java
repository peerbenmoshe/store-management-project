package store.part_6_chat;

import java.time.LocalDateTime;
import java.util.Vector;

/** One open chat as the server sees it: who is in it and who hosts it. The text never passes here. */
public class ChatSession {
    private final int chatId;
    private final ChatUser host;
    private final Vector<ChatUser> participants = new Vector<ChatUser>();
    private final LocalDateTime startTime;

    /** The host is the one who was picked; the others connect to the host's client. */
    public ChatSession(int chatId, ChatUser host, ChatUser requester) {
        this.chatId = chatId;
        this.host = host;
        this.startTime = LocalDateTime.now();
        participants.add(host);
        participants.add(requester);
    }

    public int getChatId() { return chatId; }

    public ChatUser getHost() { return host; }

    public LocalDateTime getStartTime() { return startTime; }

    public Vector<ChatUser> getParticipants() { return participants; }

    public void addParticipant(ChatUser user) { participants.add(user); }

    public void removeParticipant(ChatUser user) { participants.remove(user); }
}
