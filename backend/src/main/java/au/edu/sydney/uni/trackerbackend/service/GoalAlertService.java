package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.controller.SavingsGoalController;
import au.edu.sydney.uni.trackerbackend.repository.GoalAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GoalAlertService {
    private final GoalAlertRepository alertRepo;

    public SavingsGoalController.GoalAlertListRes getVisibleAlertsWithCount(long userId) {
        // visible = not dismissed
        var alerts = alertRepo.findByUserIdAndDismissedOrderByCreatedAtDesc(userId, false);
        var count  = alertRepo.countByUserIdAndDismissed(userId, false);

        var items = alerts.stream()
            .map(a -> new SavingsGoalController.GoalAlertMsg(a.getId(), a.getMessage()))
            .toList();

        return new SavingsGoalController.GoalAlertListRes(count, items);
    }
}
