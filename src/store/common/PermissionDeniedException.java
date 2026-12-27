package store.common;

/** Thrown when a user is not allowed to do an action. */
public class PermissionDeniedException extends StoreException {
    public PermissionDeniedException(String message) {
        super(message);
    }
}
