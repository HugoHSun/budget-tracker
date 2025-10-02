import { List, Progress, Typography } from "antd";

import './SavingGoalsList.css';

export const SavingGoalsList = ({ savingGoals }) => {
  const today = new Date();
  const activeSavingGoals = savingGoals.filter((goal) => {
    return (new Date(goal.endDate) >= today && goal.contributedAmount < goal.targetAmount) || (goal.endDate === null && goal.contributedAmount < goal.targetAmount);
  });

  return (
    <List
      dataSource={activeSavingGoals}
      pagination={{
        pageSize: 3,
      }}
      renderItem={(goal) => {
        const progress = (goal.contributedAmount/ goal.targetAmount) * 100;
        const daysLeft = Math.ceil((new Date(goal.endDate) - new Date()) / (1000*60*60*24));
        
        return (
          <List.Item className="goal-item">
            <div style={{ width: "100%" }}>
              {/* Header row */}
              <div className="goal-header">
                <span className="goal-name">{goal.name}</span>
                <span className="goal-days">{goal.endDate === null ? 'No deadline' : (daysLeft >= 0 ? `${daysLeft} days left` : (progress >= 100 ? 'Completed' : 'Deadline passed'))}</span>
              </div>
              {/* Amounts + Progress */}
              <div className="goal-body"> 
                <div className="goal-amounts">
                  <span>${goal.contributedAmount.toFixed(2)}</span>
                  <span>${goal.targetAmount.toFixed(2)}</span>
                </div>
                <Progress
                  percent={Math.min(progress, 100)}
                  showInfo={false}
                  size="small"
                />
                <p className="goal-progress">
                  {progress > 100 ? 'Completed' : `${progress.toFixed(0)}% complete`}
                </p>
              </div>
            </div>
          </List.Item>
        )
      }}
    />
  )
}