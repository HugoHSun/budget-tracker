import { List, Progress, Typography } from "antd";
import "./BudgetsList.css";

const { Text } = Typography;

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

export const BudgetsList = ( {monthlyExpenses, monthlyBudget, categories} ) => {
  if (!monthlyBudget) return <Text type="secondary">No budget set for this month</Text>;
  const { totalBudget, categoryBudgetsList } = monthlyBudget;
  const data = [];
  if (totalBudget) {
    const totalSpent = monthlyExpenses.reduce((sum, txn) => sum + txn.amount, 0);
    data.push({ label: "Total Budget", planned: totalBudget.plannedAmount, spent: totalSpent });
  }

  const deactivatedCategories = [];
  if (categories){
    if (categories.length) {
      categories.forEach((item, index) => {
        if (!item.isActive) {
          deactivatedCategories.push(item.id);
        }
      })
    }
  }

  if (categoryBudgetsList && categoryBudgetsList.length > 0) {
    categoryBudgetsList.forEach((cb) => {
      if (!deactivatedCategories.includes(cb.category.id)){
        const categoryExpense = monthlyExpenses
          .filter((txn) => txn.category.id === cb.category.id)
          .reduce((sum, txn) => sum + txn.amount, 0);
    
        data.push({
          label: cb.category.name,
          spent: categoryExpense,
          planned: cb.plannedAmount,
        }); 
      }
    });
  }

  return (
    <List
      dataSource={data}
      pagination={{
        pageSize: 5,
      }}
      renderItem={(item) => 
        budgetItem(item.label, item.spent, item.planned)
      }
    />
  )
}