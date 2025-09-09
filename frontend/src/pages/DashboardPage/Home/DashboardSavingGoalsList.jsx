import { List, Progress, Typography } from "antd";

import './SavingGoalsList.css';

export const SavingGoalsList = ({ savingGoals }) => {
  const today = new Date();
  const activeSavingGoals = savingGoals.filter((goal) => {
    return (new Date(goal.end_date) >= today && goal.current_amount < goal.target) || (goal.end_date === null && goal.current_amount < goal.target);
  });

  return (
    <List
      dataSource={activeSavingGoals}
      pagination={{
        pageSize: 3,
      }}
      renderItem={(goal) => {
        const progress = (goal.current_amount/ goal.target) * 100;
        const daysLeft = Math.ceil((new Date(goal.end_date) - new Date()) / (1000*60*60*24));
        
        return (
          <List.Item className="goal-item">
            <div style={{ width: "100%" }}>
              {/* Header row */}
              <div className="goal-header">
                <span className="goal-name">{goal.name}</span>
                <span className="goal-days">{goal.end_date === null ? 'No deadline' : (daysLeft >= 0 ? `${daysLeft} days left` : (progress >= 100 ? 'Completed' : 'Deadline passed'))}</span>
              </div>
              {/* Amounts + Progress */}
              <div className="goal-body"> 
                <div className="goal-amounts">
                  <span>${goal.current_amount.toFixed(2)}</span>
                  <span>${goal.target.toFixed(2)}</span>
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