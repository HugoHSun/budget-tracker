import React from 'react';
import { useState } from 'react';
import { Layout, Card, Row, Col, Typography, Table, Select, Button, Progress, List } from 'antd';
import dayjs from 'dayjs'; 

import { isSameWeek, isSameMonth, isSameYear } from '@/utils/dateCheck';

import { TransactionsList } from './DashboardTransactionsList';
import { SavingGoalsList } from './DashboardSavingGoalsList';
import { BudgetsList } from './DashboardBudgetsList';
import { SpendingByCategoryPieChart } from './DashboardSpendingAnalysis';
import './Dashboard.css';

const { Content } = Layout;
const { Title, Text } = Typography;
const { Option } = Select;

// mock data - to be replaced with API call
let transactions = [
  { transaction_id: 1, date: '2024-10-01', notes: 'Grocery Shopping', amount: 150.75, category_id: 1, category: 'Food' },
  { transaction_id: 2, date: '2024-10-03', notes: 'Electricity Bill', amount: 60.50, category_id: 2, category: 'Utilities' },
  { transaction_id: 3, date: '2025-02-05', notes: 'Movie Night', amount: 30.00, category_id: 3, category: 'Entertainment' },
  { transaction_id: 4, date: '2025-03-07', notes: 'Dining Out', amount: 80.20, category_id: 1, category: 'Food' },
  { transaction_id: 5, date: '2025-06-10', notes: 'Internet Bill', amount: 45.00, category_id: 2, category: 'Utilities' },
  { transaction_id: 6, date: '2025-09-01', notes: 'Concert Tickets', amount: 120.00, category_id: 3, category: 'Entertainment' },
  { transaction_id: 7, date: '2025-09-18', notes: 'Coffee with Friends', amount: 25.00, category_id: 1, category: 'Food' },
  { transaction_id: 8, date: '2025-10-18', notes: 'Water Bill', amount: 35.75, category_id: 2, category: 'Utilities' },
]

// mock data - user category 
let categories = [
  { category_id: 1, category: 'Food', icon: '🍔'},
  { category_id: 2, category: 'Utilities', icon: '💡'},
  { category_id: 3, category: 'Entertainment', icon: '🎬'},
  { category_id: 4, category: 'Transport', icon: '🚗'},
  { category_id: 5, category: 'Healthcare', icon: '💊'},
  { category_id: 6, category: 'Miscellaneous', icon: '🛍️'},
  { category_id: 7, category: 'Shopping', icon: '🛒'},
  { category_id: 8, category: 'Groceries', icon: '🥦'},
  { category_id: 9, category: 'Other', icon: '🔖'},
]
// mock data - total monthly budget 
let budgets = [
  { budget_id: 0, category_id: null, category: null, budget: 4000 },
  { budget_id: 1, category_id: 1, category: 'Food', budget: 100 },
  { budget_id: 2, category_id: 2, category: 'Utilities', budget: 600 },
  { budget_id: 3, category_id: 3, category: 'Entertainment', budget: 400 },
  { budget_id: 4, category_id: 4, category: 'Transport', budget: 300 },
  { budget_id: 5, category_id: 5, category: 'Healthcare', budget: 200 },
  { budget_id: 6, category_id: 6, category: 'Miscellaneous', budget: 500 },
  { budget_id: 7, category_id: 7, category: 'Shopping', budget: 700 },
  { budget_id: 8, category_id: 8, category: 'Groceries', budget: 800 },
  { budget_id: 9, category_id: 9, category: 'Other', budget: 300 },
]

let savingGoals = [
  {
    goal_id: 1,
    name: 'New Laptop',
    description: 'Save for a new laptop - MacBook Pro',
    target: 1500,
    current_amount: 2500,
    start_date: '2024-01-01',
    end_date: '2024-12-31',
  },
  {
    goal_id: 2,
    name: 'Vacation',
    description: 'Trip to Japan',
    target: 3000,
    current_amount: 1200,
    start_date: '2024-06-01',
    end_date: '2025-09-30',
  },
  {
    goal_id: 3,
    name: 'Emergency Fund',
    description: 'Build an emergency fund',
    target: 5000,
    current_amount: 1000,
    start_date: '2023-01-01',
    end_date: null,
  }
];

let userName = "John";

const DashboardHome = ({ setActiveKey }) => {
  const [ timeFilter, setTimeFilter ] = useState('week');

  const now = new Date();
  // filter transactions based on time filter
  const filteredTransactions = transactions.filter((tx) => {
    const txDate = new Date(tx.date);
    if (timeFilter === "week") {
      return isSameWeek(txDate);
    }
    if (timeFilter === "month") {
      return isSameMonth(txDate);
    }
    if (timeFilter === "year") {
      return isSameYear(txDate);
    }
    return true;
  });
  
  const recentTransactions = filteredTransactions
    .sort((a, b) => dayjs(b.date).diff(dayjs(a.date)));
    
  // sum of all expenses
  const totalExpenses = transactions.reduce((sum, txn) => sum + txn.amount, 0);

  // monthly expenses
  const currentMonth = new Date().getMonth();
  const currentYear = new Date().getFullYear();
  const monthlyExpenses = transactions.filter(txn => {
    const txnDate = new Date(txn.date);
    return txnDate.getMonth() === currentMonth && txnDate.getFullYear() === currentYear;
  });
  const currentMonthTotalSpent = monthlyExpenses.reduce((sum, txn) => sum + txn.amount, 0);
  
  const totalBudget = budgets.find((budget) => budget.category === null);
  const monthlyBudget = (totalBudget !== undefined ? totalBudget.budget : null);

  // placeholder summary cards data
  const summaryCards = [
    { title: "Total Expenses", value: totalExpenses, icon: "💸", bg: "#d9f5c1"},
    { title: "Monthly Expenses", value: currentMonthTotalSpent, icon: "📊", bg: "#f5c1de"},
    { title: "Budget Remaining", value: (monthlyBudget > 0 ? monthlyBudget - currentMonthTotalSpent : null), icon: "💰", bg: "#c1e5f5"},
  ]

  // quick actions handler
  const onAddExpense = () => setActiveKey("2"); // jump to Expenses
  const onSetBudget = () => setActiveKey("4"); // jump to Budgets
  const onSetSavings = () => setActiveKey("5"); // jump to Saving Goals
  const onAnalytics = () => setActiveKey("3"); // jump to Spending Analysis

  const quickActions = [
    { key: "addExpense", label: "Add Expense", icon: "➕", onClick: onAddExpense },
    { key: "setBudget", label: "Set Budget", icon: "📋", onClick: onSetBudget },
    { key: "savingsGoal", label: "Savings Goal", icon: "🎯", onClick: onSetSavings },
    { key: "analytics", label: "Analytics", icon: "📈", onClick: onAnalytics },
  ]

  return (
    <>
      <Layout style={{ minHeight: "100vh", background: "#edf1fa", width: "100%" }}>
      <Content style={{ padding: "24px", width: '80%', margin: "0 auto", alignItems: "center" }}>
      <h2 style={{ marginBottom: 16 }}>Welcome, {userName}!</h2>

        {/* Overview Cards */}
        <Row gutter={[24, 24]} style={{ marginBottom: 24 }} justify="center">
          {summaryCards.map((card, index) => (
            <Col span={8} key={index}>
              <Card bordered className="dashboard-card">
                <div
                  style={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "center",
                  }}
                >
                  {/* title and data value */}
                  <div>
                    <Text type="primary">{card.title}</Text>
                    <Title level={3} style={{ margin: 0 }}>
                      {card.value !== null ? `$${card.value}` : '/'}
                    </Title>
                  </div>
                  {/* icon with background color */}
                  <div
                    style={{
                      width: 48,
                      height: 48,
                      borderRadius: 8,
                      background: card.bg,
                      display: "flex",
                      alignItems: "center",
                      justifyContent: "center",
                      fontSize: 20,
                    }}
                  >
                    {card.icon}
                  </div>
                </div>
              </Card>
            </Col>
          ))}
        </Row>

        <Row gutter={[24, 24]}>
          {/* Left Column */}
          <Col xs={24} lg={16}>
            {/* Quick Actions */}
            <Card 
              title="Quick Actions" 
              className="dashboard-card" 
              style={{ marginBottom: 24 }}
            >
              <Row gutter={[16, 16]}>
                {quickActions.map((action) => (
                  <Col span={6} key={action.key}>
                    <Button block onClick={action.onClick} className="quick-action-button">
                      <div className="quick-action-button-content">
                        <div className="quick-action-icon">{action.icon}</div>
                        <div className="quick-action-label">{action.label}</div>
                      </div>
                    </Button>
                  </Col>
                ))}
              </Row>
            </Card>
            {/* Recent Transactions */}
            <Card
              title="Recent Transactions"
              extra={
                <Select valule={timeFilter} defaultValue={timeFilter} size="small" style={{ width: 120 }} onChange={setTimeFilter}>
                  <Option value="week">This Week</Option>
                  <Option value="month">This Month</Option>
                  <Option value="year">This Year</Option>
                </Select>
              }
              bordered
              className="dashboard-card"
              style={{ marginBottom: 24 }}
            >
              <TransactionsList transactions={recentTransactions} categories={categories}/>
            </Card>

            {/* Spending Analysis */}
            <Card
              title="Spending by Category"
              bordered
              className='dashboard-card'
            >
              {/* Placeholder for chart */}
              <div style={{ height: 260, display: "flex", alignItems: "center", justifyContent: "center", color: "#999" }}>
                <SpendingByCategoryPieChart transactions={filteredTransactions}/>
              </div>
            </Card>
          </Col>

          {/* Right Column */}
          <Col xs={24} lg={8}>
            {/* Monthly Budget */}
            <Card
              title="Budget Progress"
              bordered
              className='dashboard-card'
              style={{ marginBottom: 24 }}
            >
              <BudgetsList monthlyExpenses={monthlyExpenses} budgets={budgets} />
            </Card>

            {/* Savings Goals */}
            <Card
              title="Active Savings Goals"
              bordered
              className='dashboard-card'
            >
              <SavingGoalsList savingGoals={savingGoals}/>
            </Card>
          </Col>
        </Row>
      </Content>
    </Layout>
    </>
  );
};

export default DashboardHome;
