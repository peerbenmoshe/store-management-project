package store.common;

/** Thrown when a user is not allowed to do an action. */
public class PermissionDeniedException extends StoreException {

    /**
     * Creates the exception.
     *
     * @param message a full sentence for the user; the client prints it as is
     */
    public PermissionDeniedException(String message) {
        super(message);
    }
}
