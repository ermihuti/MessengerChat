package at.fhtw.messengerchat.common;

public abstract class TextMessage extends Message {
    private final String text;

    protected TextMessage(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    @Override
    protected String[] getFields() {
        return new String[]{text};
    }
}
