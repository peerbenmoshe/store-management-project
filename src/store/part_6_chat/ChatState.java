package store.part_6_chat;

/** State pattern: a ChatUser holds one of these, and it decides what the user may do. */
public abstract class ChatState {

    public abstract boolean canBePicked();

    public abstract String getName();
}
