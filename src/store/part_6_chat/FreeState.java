package store.part_6_chat;

/** Reachable and not in a chat. */
public class FreeState extends ChatState {

    @Override
    public boolean canBePicked() { return true; }

    @Override
    public String getName() { return "FREE"; }

    @Override
    public void checkCanStartChat() { }
}
