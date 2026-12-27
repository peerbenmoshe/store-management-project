package store.part_6_chat;

import store.common.InvalidInputException;

/** In a chat, so busy. */
public class InChatState extends ChatState {

    @Override
    public boolean canBePicked() { return false; }

    @Override
    public String getName() { return "IN_CHAT"; }

    @Override
    public void checkCanStartChat() throws InvalidInputException {
        throw new InvalidInputException("You are already in a chat.");
    }
}
