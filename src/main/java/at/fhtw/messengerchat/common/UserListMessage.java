package at.fhtw.messengerchat.common;

import java.util.List;

public class UserListMessage extends Message {
    private final List<String> users;

    public UserListMessage(List<String> users) {
        this.users = List.copyOf(users);
    }

    public List<String> getUsers() {
        return users;
    }

    @Override
    public MessageType getType() {
        return MessageType.USER_LIST;
    }

    @Override
    protected String[] getFields() {
        return users.toArray(new String[0]);
    }
}