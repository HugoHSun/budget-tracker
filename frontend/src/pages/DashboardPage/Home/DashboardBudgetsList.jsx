import { List, Progress, Typography } from "antd";

const { Text } = Typography;

import "./BudgetsList.css";

function budgetItem(category, currentSpent, budget) {
  return (
    <List.Item>
      <div className="budget-list-item">
        <div className='budget-list-item-content'>
          <span>{category}</span>
          <span>${currentSpent.toFixed(2)} / ${budget.toFixed(2)}</span>
        </div>
        {currentSpent > budget ? <Progress percent={(currentSpent/budget)*100} showInfo={false} status="exception"/> : <Progress percent={(currentSpent/budget)*100} showInfo={false} />}
        <span style={{fontSize: '10px', textAlign: 'left'}}>{currentSpent > budget ? `Exceeded by $${currentSpent - budget}` : `$${(budget - currentSpent).toFixed(2)} remaining`}</span>
        </div>
    </List.Item>
  )
}

export const BudgetsList = ( {monthlyExpenses, budgets} ) => {
  return (
    <>
      <List
        dataSource={budgets}
        pagination={{
          pageSize: 5,
        }}
        renderItem={(item) => {
          if (item.category === null){
            let currentMonthTotalSpent = monthlyExpenses.reduce((sum, txn) => sum + txn.amount, 0);
            return budgetItem("Total Budget", currentMonthTotalSpent, item.budget);
          }
          let categoryExpense = monthlyExpenses
          .filter(txn => txn.category_id === item.category_id)
          .reduce((sum, txn) => sum + txn.amount, 0);
          return (
            budgetItem(item.category, categoryExpense, item.budget)
        )}}
      />
    </>
  )
}