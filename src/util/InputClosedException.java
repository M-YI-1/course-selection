package util;

public class InputClosedException extends RuntimeException{
    public InputClosedException() {
        super("输入流已结束");
    }
}
