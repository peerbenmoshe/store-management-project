package store.part_6_chat;

/** Logged in, but not reachable yet (no CHAT_READY). */
public class OfflineState extends ChatState {

    @Override
    public boolean canBePicked() { return false; }

    @Override
    public String getName() { return "OFFLINE"; }
}
