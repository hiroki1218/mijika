package io.github.hiroki1218.mijika.exception;

public class LinkNotFoundException extends RuntimeException {

    public LinkNotFoundException(String shortCode) {
        super("短縮コードが見つかりません: " + shortCode);
    }
}
