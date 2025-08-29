import React, { useState} from 'react';
import { Button, Col, Layout, Modal, Progress, Row, Space, Table, Tooltip } from 'antd';
import { EditOutlined, DeleteOutlined, PlusOutlined } from '@ant-design/icons';
import { LiaPiggyBankSolid } from "react-icons/lia";
import { IoIosInfinite } from "react-icons/io";
import './SavingGoals.css';

const { Header, Sider, Content, Footer } = Layout;

const SavingGoals = () => {
  const [filter, setFilter] = useState('all'); // all, active, completed
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [selectedGoal, setSelectedGoal] = useState(null);

  const goalView = (row) => {
    setSelectedGoal(row);
    setIsModalVisible(true);
  }

  // mock data - to be replaced with API call
  const data = [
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

  const today = new Date();

  const filteredData = data.filter(goal => {
    if (filter === 'active') {
      return (new Date(goal.end_date) >= today && goal.current_amount < goal.target) || goal.end_date === null;
    } else if (filter === 'completed') {
      return goal.current_amount >= goal.target;
    }
    return true; // all
  });
  
  const columns = [
    {
      title: 'Goal',
      dataIndex: 'name',
      key: 'goal',
      render: (text, record ) => <a onClick={() => goalView(record)}>{text}</a>,
    },
    {
      title: 'Target',
      dataIndex: 'target',
      key: 'target',
    },
    {
      title: 'Time left',
      key: 'deadline',
      render: (_, { target, current_amount, end_date }) => {
        if (!end_date) return 'No deadline';
        const endDate = new Date(end_date);
        const today = new Date();
        const timeDiff = endDate - today;
        const daysLeft = Math.ceil(timeDiff / (1000 * 60 * 60 * 24));
        return daysLeft > 0 ? `${daysLeft} days` : (current_amount >= target) ? 'Completed' : 'Deadline passed';
      },
    },
    {
      title: 'Progress',
      key: 'progress',
      render: (_, { current_amount, target }) => (
        <Tooltip title={`Current: $${current_amount}`}>
          <Progress
            type="circle"
            percent={((current_amount / target) * 100).toFixed(0)}
            size="small"
          />
        </Tooltip>
      ),
    }, 
    {
      title: '',
      key: 'action',
      render: (_, {target, current_amount}) => (
        <Space size="middle">
          {current_amount >= target ? null :
            <Button type="link" icon={<LiaPiggyBankSolid />} />
          }
          <Button type="link" icon={<EditOutlined />} />
          <Button type="link" icon={<DeleteOutlined />} />
        </Space>
      ),
    }
  ]

  const contentStyle = {
    minHeight: 120,
    backgroundColor: '#fff',
  };

  const siderStyle = {
    textAlign: 'center',
    lineHeight: '120px',
    backgroundColor: '#fff',
  };
    
  const layoutStyle = {
    borderRadius: 8,
    overflow: 'hidden',
    width: 'calc(100% - 8px)', // 50% width minus half the gap
    maxWidth: 'calc(100% - 8px)', // Ensure it doesn't exceed 50%
  }

  const addGoal = () => {
    // to be implemented
    console.log("Add goal clicked");
  }

  return (
    <>
      <Row justify="space-between" align="middle" style={{ marginBottom: 50 }}>
        <Col>
        <h2 style={{ margin: 0 }}>Goals</h2>
        </Col>
        <Col>
          <Button type="primary" icon={<PlusOutlined />} onClick={addGoal}>Add goal</Button>
        </Col>
      </Row>

      <Space>
        <Button 
          type={filter === 'all' ? 'primary' : 'default'}
          style={{ marginBottom: 16 }}
          onClick={() => setFilter('all')}
        >
          All Goals
        </Button>
        <Button 
          type={filter === "active" ? "primary" : "default"}
          style={{ marginBottom: 16 }}
          onClick={() => setFilter("active")}
        >
          Active Goals
        </Button>
        <Button
          type={filter === "completed" ? "primary" : "default"}
          style={{ marginBottom: 16 }}
          onClick={() => setFilter("completed")}
        >
          Completed Goals
        </Button>
      </Space>

      <Table columns={columns} dataSource={filteredData} />

      <Modal
        title="Goal Details"
        open={isModalVisible}
        onOk={() => setIsModalVisible(false)}
        onCancel={() => setIsModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setIsModalVisible(false)}>
            Close
          </Button>,
        ]}
      >
        { selectedGoal && (() => {
          // calculate days left
          const endDate = new Date(selectedGoal.end_date);
          const startDate = new Date(selectedGoal.start_date);
          const timeDiff = endDate - today;
          const daysLeft = Math.ceil(timeDiff / (1000 * 60 * 60 * 24));
          let days = daysLeft > 0 ? `${daysLeft} days` : (selectedGoal.current_amount >= selectedGoal.target) ? 'Completed' : 'Deadline passed';
          if (selectedGoal.end_date === null) {
            days = <IoIosInfinite size={20}/>;
          }

          return (
            <Layout style={layoutStyle}>
              <Layout>
                <Content style={contentStyle}>
                  <h2>{selectedGoal.name}</h2>
                  <p className='description'>{selectedGoal.description}</p>
                  <table>
                    <tbody>
                      <tr><td width="70%"><strong>Target</strong></td><td width="10%"></td><td>${selectedGoal.target}</td></tr>
                      <tr><td width="70%"><strong>Time to reach your goal</strong></td><td width="10%"></td><td>{days}</td></tr>
                      <tr><td width="70%"><strong>Saved since {startDate.getDate()} {startDate.toLocaleString('en-US', {month: 'short'})} {startDate.getFullYear()}</strong></td><td width="10%"></td><td>${selectedGoal.current_amount}</td></tr>

                    </tbody>
                  </table>
                </Content>
                <Sider width="25%" style={siderStyle}>
                <Progress
                  type="circle"
                  percent={(( selectedGoal.current_amount / selectedGoal.target) * 100).toFixed(0)}
                  size="small"
                />
                </Sider>
              </Layout>
            </Layout>
          );
        }) ()}
      </Modal>
    </>
  );
};

export default SavingGoals;
