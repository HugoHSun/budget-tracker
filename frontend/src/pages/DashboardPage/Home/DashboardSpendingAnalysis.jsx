import { Pie } from '@ant-design/charts'

export const SpendingByCategoryPieChart = ({transactions, categories}) => {
  const categoryTotals = {};
  transactions.forEach(expense => {
    categoryTotals[expense.category.id] = (categoryTotals[expense.category.id] || 0) + expense.amount;
  })

  let spending = [];
  Object.keys(categoryTotals).forEach(key => {
    let category = categories.find(
      (c) => c.id === Number(key)
    );
    spending.push({category: category?.name, spent: categoryTotals[key]})
  })

  const config = {
    data: spending, 
    angleField: 'spent', 
    colorField: 'category',
    innerRadius: 0.6,
    legend: {
      color: {
        title: 'Category', 
        position: 'right',
        rowPadding: 5,
      },
    },
  };
  return <Pie {...config}/>;
}