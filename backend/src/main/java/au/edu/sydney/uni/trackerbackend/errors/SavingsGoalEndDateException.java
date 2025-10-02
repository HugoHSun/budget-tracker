package au.edu.sydney.uni.trackerbackend.errors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(
    value = HttpStatus.BAD_REQUEST,
    reason = "End date must be in the future"
)
public class SavingsGoalEndDateException extends RuntimeException {
    public SavingsGoalEndDateException(String message) {
        super(message);
    }
}
