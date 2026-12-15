package store.part_6_chat;

/** In a chat, so busy. */
public class InChatState extends ChatState {

    @Override
    public boolean canBePicked() { return false; }

    @Override
    public String getName() { return "IN_CHAT"; }
}
