import React, {useEffect, useState} from 'react';
import { FaChartPie } from "react-icons/fa6";
import { MdCategory } from "react-icons/md";
import { GoGoal } from "react-icons/go";
import {
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  AppstoreOutlined,
  SettingOutlined,
  DollarOutlined,
  AreaChartOutlined,
  LogoutOutlined,
} from '@ant-design/icons';
import { Button, Layout, Menu, theme } from 'antd';
const { Header, Sider, Content } = Layout;


// dashboard pages
import DashboardHome from './Home/DashboardHome.jsx';
import SavingGoals from './SavingGoals/SavingGoals.jsx';
import AppLogo from '../../components/AppLogo/AppLogo.jsx';
import ExpenseManagement from './Expense/Expense.jsx';
import BudgetPage from './Budget/BudgetPage';
import Categories from './Categories/Categories';
import {useAuth} from "@/auth/AuthProvider.js";
import {useNavigate} from "react-router-dom";
import {useQueryClient} from "@tanstack/react-query";
import {prefetchCategories} from "@/queries/useCategoriesQuery.js";
import {prefetchTransactions} from "@/queries/useTransactionsQuery.js";
import {prefetchSavingsGoals} from "@/queries/useSavingsGoalsQuery.js";
import SpendingAnalysis from './SpendingAnalysis/SpendingAnalysis.jsx';
import Notifications from './Notifications';

// adapted from https://ant.design/components/layout
const Dashboard = () => {
  const qc = useQueryClient();

  useEffect(() => {
    // Invalidate all queries when the dashboard mounts to ensure fresh data
    qc.invalidateQueries();
    prefetchCategories(qc);
    prefetchTransactions(qc);
    prefetchSavingsGoals(qc);
  }, [qc]);

  const [collapsed, setCollapsed] = useState(false);
  const [activeKey, setActiveKey] = useState('1'); // default to Dashboard
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  const { logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate("/login", { replace: true });
  };


  const pages = [
    { key: '1', component: <DashboardHome setActiveKey={setActiveKey}/> },
    { key: '2', component: <ExpenseManagement /> },
    { key: '3', component: <SpendingAnalysis /> },
    { key: '4', component: <BudgetPage /> },
    { key: '5', component: <SavingGoals /> },
    { key: '6', component: <h2>Settings Page (to be implemented)</h2> },
    { key: '7', component: <Categories /> },
  ];


  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider trigger={null} collapsible collapsed={collapsed}>
        <div className="demo-logo-vertical" />
        <Menu
          theme="dark"
          mode="inline"
          defaultSelectedKeys={['1']}
          selectedKeys={[activeKey]}
          onClick={(e) => setActiveKey(e.key)}
          items={[
            {
              key: '1',
              icon: <AppstoreOutlined />,
              label: 'Dashboard',
            },
            {
              key: '2',
              icon: <DollarOutlined />,
              label: 'Expenses',
            },
            {
              key: '3',
              icon: <AreaChartOutlined />,
              label: 'Spending Analysis',
            },
            {
              key: '4',
              icon: <FaChartPie />,
              label: 'Budgets',
            },
            {
              key: '5',
              icon: <GoGoal />,
              label: 'Saving Goals',
            },
            {
              key: '6',
              icon: <SettingOutlined />,
              label: 'Setting',
            },
            {
              key: '7',
              icon: <MdCategory />,
              label: 'Categories',
            },
          ]}
        />
      </Sider>
      <Layout>
        <Header
          style={{
            padding: 0,
            background: colorBgContainer,
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between", // pushes items to left & right
          }}
        >
          {/* Left side: menu toggle + logo */}
          <div style={{ display: "flex", alignItems: "center" }}>
            <Button
              type="text"
              icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
              onClick={() => setCollapsed(!collapsed)}
              style={{
                fontSize: "16px",
                width: 64,
                height: 64,
                marginLeft: 0,
              }}
            />
            <AppLogo />
          </div>

          {/* Right side: logout */}
          <div style={{ display: "flex", alignItems: "center", marginRight: 10 }}>
            <Notifications />
            <Button
              type="text"
              icon={<LogoutOutlined />}
              onClick={handleLogout}
              style={{ fontSize: "16px", marginLeft: 16 }}
            >
              Logout
            </Button>
          </div>

        </Header>
        <Content
          style={{
            margin: '24px 16px',
            minHeight: "calc(100vh - 112px)", // header (64px) + margin (24px top + 24px bottom)
            background: colorBgContainer,
            borderRadius: borderRadiusLG,
          }}
        >
          {pages.map(({ key, component }) => (<div key={key} style={{ display: key === activeKey ? 'block' : 'none'}}>{component}</div>))}
        </Content>
      </Layout>
    </Layout>
  );
};


export default Dashboard;
