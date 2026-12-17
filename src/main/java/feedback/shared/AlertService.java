package feedback.shared;

public interface AlertService {
    void raiseAlert(AlertType type, String message);
}
