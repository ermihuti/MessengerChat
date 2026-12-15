package at.fhtw.messengerchat.common;

public abstract class AuthMessage extends Message {
    private final String username;
    private final String password;

    protected AuthMessage(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    @Override
    protected String[] getFields() {
        return new String[]{username, password};
    }

    @Override
    public String toString() {
        return getType() + "[" + username + ", ****]";
    }
}
