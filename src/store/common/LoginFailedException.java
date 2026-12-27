package store.common;

/** Thrown when a login is refused. */
public class LoginFailedException extends StoreException {
    public LoginFailedException(String message) {
        super(message);
    }
}
