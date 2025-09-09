import { Pie } from '@ant-design/charts'

export const SpendingByCategoryPieChart = ({transactions}) => {
  const categoryTotals = {};
  transactions.forEach(expense => {
    categoryTotals[expense.category] = (categoryTotals[expense.category] || 0) + expense.amount;
  })

  let spending = [];
  Object.keys(categoryTotals).forEach(key => {
    spending.push({category: key, spent: categoryTotals[key]})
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