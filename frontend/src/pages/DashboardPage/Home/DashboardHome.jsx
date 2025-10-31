import React from 'react';
import { useState, useEffect } from 'react';
import { Client } from "@stomp/stompjs";
import { Layout, Card, Row, Col, Typography, Select, Button } from 'antd';
import dayjs from 'dayjs';

import { isSameWeek, isSameMonth, isSameYear } from '@/utils/dateCheck';

import { TransactionsList } from './DashboardTransactionsList';
import { SavingGoalsList } from './DashboardSavingGoalsList';
import { BudgetsList } from './DashboardBudgetsList';
import { SpendingByCategoryPieChart } from './DashboardSpendingAnalysis';
import './Dashboard.css';
import {useAuth} from "@/auth/AuthProvider";
import {useCategoriesQuery} from "@/queries/useCategoriesQuery";
import {useTransactionsQuery} from "@/queries/useTransactionsQuery";
import { useSavingsGoalsQuery } from '@/queries/useSavingsGoalsQuery';
import { useBudgetsQuery } from "@/queries/useBudgetsQuery";
import {useQueryClient} from "@tanstack/react-query";
import {authService} from "@/api/authService";
import { filterExpensesByYearMonth } from '@/utils/filterTransactions';

const { Content } = Layout;
const { Title, Text } = Typography;
const { Option } = Select;

const DashboardHome = ({ setActiveKey }) => {
  let { user } = useAuth();
  const queryClient = useQueryClient();

  const [ timeFilter, setTimeFilter ] = useState('week');
  const { data: categories } = useCategoriesQuery(true);
  const { data: transactions = [], isLoading, error } = useTransactionsQuery();
  const { data: savingGoals = [] } = useSavingsGoalsQuery();
  const { data: allMonthlyBudgets = [] } = useBudgetsQuery();
  const currentYearMonth = dayjs().format("YYYY-MM");

  let monthlyBudget = null;
  if (allMonthlyBudgets.length) {
    monthlyBudget = allMonthlyBudgets.find(b => b.yearMonth == currentYearMonth);
  }

  useEffect(() => {
    // connect websocket
    const stompClient = new Client({
      brokerURL: "ws://localhost:8080/ws?token=" + authService.getAccessToken(),
      reconnectDelay: 5000, //auto-reconnect
      debug: (str) => console.log(str),
      onConnect: () => {
        console.log("Connected to WebSocket");

        // Subscribe to user-specific queue
        stompClient.subscribe("/user/queue/transactions", (message) => {
          if (message.body) { // if there's an update
            console.log("Transaction table has an update");
            queryClient.invalidateQueries("transactions");
          }
        });

        stompClient.subscribe("/user/queue/goals", (message) => {
          if (message.body) { // if there's an update
            console.log("Savings Goals table has an update");
            queryClient.invalidateQueries("goals");
          }
        });

        stompClient.subscribe("/user/queue/alerts", (message) => {
          console.log(`Alerts has an update: ${message.body}`);
          queryClient.invalidateQueries({ queryKey: ["alerts"] });
        });

        stompClient.subscribe("/user/queue/budgets", (message) => {
          if (message.body) { // if there's an update
            console.log("Monthly Budgets table has an update");
            queryClient.invalidateQueries("budgets");
          }
        });
      },
    });

    stompClient.activate();

    return () => stompClient.deactivate();
  }, [queryClient]);

  const now = new Date();
  // filter transactions based on time filter
  const filteredTransactions = (transactions ?? []).filter((tx) => {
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
  const totalExpenses = transactions?.reduce((sum, txn) => sum + txn.amount, 0);

  // monthly expenses
  const monthlyExpenses = filterExpensesByYearMonth(transactions, currentYearMonth);
  const currentMonthTotalSpent = monthlyExpenses.reduce((sum, txn) => sum + txn.amount, 0);

  let monthlyBudgetPlannedAmount = null;
  if (monthlyBudget) {
    const totalBudget = monthlyBudget.totalBudget ? monthlyBudget.totalBudget : null;
    monthlyBudgetPlannedAmount = (totalBudget !== null ? totalBudget.plannedAmount : null);
  }

  // placeholder summary cards data
  const summaryCards = [
    { title: "Total Expenses", value: totalExpenses, icon: "💸", bg: "#d9f5c1"},
    { title: "Monthly Expenses", value: currentMonthTotalSpent, icon: "📊", bg: "#f5c1de"},
    { title: "Budget Remaining", value: (monthlyBudgetPlannedAmount > 0 ? monthlyBudgetPlannedAmount - currentMonthTotalSpent : null), icon: "💰", bg: "#c1e5f5"},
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
      <h2 style={{ marginBottom: 16 }}>Welcome, {user.name}!</h2>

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
              extra={<Text>Current {timeFilter}</Text>}
            >
              {/* Spending Analysis chart for selected time period */}
              <div style={{ height: 260, display: "flex", alignItems: "center", justifyContent: "center", color: "#999" }}>
                {filteredTransactions.length === 0 ? `No recorded transactions this ${timeFilter}` :
                  <SpendingByCategoryPieChart transactions={filteredTransactions} categories={categories}/>
                }
              </div>
            </Card>
          </Col>

          {/* Right Column */}
          <Col xs={24} lg={8}>
            {/* Monthly Budget */}
            <Card
              title="Monthly Budget Progress"
              bordered
              className='dashboard-card'
              style={{ marginBottom: 24 }}
            >
              <BudgetsList monthlyExpenses={monthlyExpenses} monthlyBudget={monthlyBudget} categories={categories}/>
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
