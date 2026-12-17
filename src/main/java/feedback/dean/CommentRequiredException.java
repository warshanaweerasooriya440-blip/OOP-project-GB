package feedback.dean;


//If the comment is not included, the system detects and gives an error
public class CommentRequiredException extends Exception {
    public CommentRequiredException(String message) {
        super(message);
    }
}
