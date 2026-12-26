package store.part_6_chat;

import store.common.InvalidInputException;

/** State pattern: a ChatUser holds one of these, and it decides what the user may do. */
public abstract class ChatState {

    public abstract boolean canBePicked();

    public abstract String getName();

    /** By default a user may not start a chat; FreeState allows it. */
    public void checkCanStartChat() throws InvalidInputException {
        throw new InvalidInputException("You cannot start a chat right now.");
    }
}
