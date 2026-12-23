package store.part_6_chat;

import java.time.LocalDateTime;

/** A chat request waiting in a branch's queue because nobody there was free. */
public class ChatRequest {
    private final ChatUser requester;
    private final int targetBranch;
    private final LocalDateTime time;

    public ChatRequest(ChatUser requester, int targetBranch) {
        this.requester = requester;
        this.targetBranch = targetBranch;
        this.time = LocalDateTime.now();
    }

    public ChatUser getRequester() { return requester; }

    public int getTargetBranch() { return targetBranch; }

    public LocalDateTime getTime() { return time; }
}
