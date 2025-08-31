import React, { useState } from 'react';
import { FaChartPie } from "react-icons/fa6";
import { GoGoal } from "react-icons/go";
import {
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  AppstoreOutlined,
  SettingOutlined,
  DollarOutlined,
  AreaChartOutlined,
} from '@ant-design/icons';
import { Button, Layout, Menu, theme } from 'antd';
const { Header, Sider, Content } = Layout;

// dashboard pages
import DashboardHome from './DashboardHome.jsx';
import SavingGoals from './SavingGoals/SavingGoals.jsx';
import ExpenseManagement from './Expense/Expense.jsx';

// adapted from https://ant.design/components/layout
const Dashboard = () => {
  const [collapsed, setCollapsed] = useState(false);
  const [activeKey, setActiveKey] = useState('1'); // default to Dashboard
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  const renderContent = () => {
    switch (activeKey) {
      case '1':
        return <DashboardHome />;
      case '2':
        return <ExpenseManagement/>;
      // case '3':  
      //   return <SpendingAnalysis />;
      // case '4':
      //   return <Budgets />;
      case '5':
        return <SavingGoals />;
      // case '6':
      //   return <Settings />;
      default:
        return <DashboardHome />;
    }
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider trigger={null} collapsible collapsed={collapsed}>
        <div className="demo-logo-vertical" />
        <Menu
          theme="dark"
          mode="inline"
          defaultSelectedKeys={['1']}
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
          ]}
        />
      </Sider>
      <Layout>
        <Header style={{ padding: 0, background: colorBgContainer, display: 'flex', alignItems: 'center' }}>
          <Button
            type="text"
            icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
            onClick={() => setCollapsed(!collapsed)}
            style={{
              fontSize: '16px',
              width: 64,
              height: 64,
              marginLeft: '0',
            }}
          />
        </Header>
        <Content
          style={{
            margin: '24px 16px',
            padding: 24,
            minHeight: "calc(100vh - 112px)", // header (64px) + margin (24px top + 24px bottom)
            background: colorBgContainer,
            borderRadius: borderRadiusLG,
          }}
        >
          {renderContent()}
        </Content>
      </Layout>
    </Layout>
  );
};

export default Dashboard;