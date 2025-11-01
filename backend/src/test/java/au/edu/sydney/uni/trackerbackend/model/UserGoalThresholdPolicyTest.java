package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserGoalThresholdPolicyTest {
    // just to ensure a commit
    @Test
    void testFieldsAndConstructor() throws Exception {
        UserGoalThresholdPolicy policy = new UserGoalThresholdPolicy();
        // set id via reflection
        var idField = policy.getClass().getSuperclass().getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(policy, 1L);
        assertEquals(1L, policy.getId());
        // set policyVersion
        policy.setPolicyVersion(3);
        assertEquals(3, policy.getPolicyVersion());
        // set thresholds
        policy.getThresholds().add(50);
        assertEquals(1, policy.getThresholds().size());
        assertEquals(50, policy.getThresholds().get(0));
    }

    @Test
    void testEqualsAndHashCode() throws Exception {
        UserGoalThresholdPolicy p1 = new UserGoalThresholdPolicy();
        UserGoalThresholdPolicy p2 = new UserGoalThresholdPolicy();
        var idField = p1.getClass().getSuperclass().getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(p1, 1L);
        idField.set(p2, 1L);
        assertEquals(p1, p1);
        assertEquals(p1.hashCode(), p1.hashCode());
        assertNotEquals(p1, p2);
        idField.set(p2, 2L);
        assertNotEquals(p1, p2);
    }
}
