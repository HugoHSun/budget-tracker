import React, { useState} from 'react';
import { Button, Col, DatePicker, Form, Input, InputNumber, Layout, Modal, Popconfirm, Progress, Row, Space, Table, Tooltip } from 'antd';
import { EditOutlined, DeleteOutlined, PlusOutlined } from '@ant-design/icons';
import { LiaPiggyBankSolid } from "react-icons/lia";
import { RiDeleteBin2Line, RiEdit2Line } from "react-icons/ri";
import { IoIosInfinite } from "react-icons/io";

import GoalFormModal from './GoalFormModal';
import ContributeGoalModal from './ContributeGoalModal';
import './SavingGoals.css';

const { Header, Sider, Content, Footer } = Layout;

// mock data - to be replaced with API call
let data = [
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

export function calculateDaysLeft(end_date) {
  const endDate = new Date(end_date);
  const today = new Date();
  const timeDiff = endDate - today;
  const daysLeft = Math.ceil(timeDiff / (1000 * 60 * 60 * 24));
  return daysLeft;
}

const SavingGoals = () => {
  const [goals, setGoals] = useState(data);
  const [filter, setFilter] = useState('all'); // all, active, completed
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [selectedGoal, setSelectedGoal] = useState(null);
  const [showAddGoalModal, setShowAddGoalModal] = useState(false);
  const [showEditGoalModal, setShowEditGoalModal ] = useState(false);
  const [showContributeGoalModal, setShowContributeGoalModal ] = useState(false);
  const goalView = (row) => {
    setSelectedGoal(row);
    setIsModalVisible(true);
  }

  const today = new Date();

  const filteredData = goals.filter(goal => {
    if (filter === 'active') {
      return (new Date(goal.end_date) >= today && goal.current_amount < goal.target) || (goal.end_date === null && goal.current_amount < goal.target);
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
        if (current_amount >= target) return 'Completed';
        if (!end_date) return 'No deadline';
        const daysLeft = calculateDaysLeft(end_date);
        return daysLeft > 0 ? `${daysLeft} days` : 'Deadline passed';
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
      render: (_, record ) => {
        const daysLeft = calculateDaysLeft(record.end_date);
        
        return (
          <Space size="middle">
            {(record.current_amount >= record.target || (daysLeft < 0 && record.goal)) ? null :
              <Tooltip title="Contribute"><Button type="link" icon={<LiaPiggyBankSolid size='2.2em'/>}
                onClick={() => {
                  setSelectedGoal(record)
                  setShowContributeGoalModal(true);
                }}
              /></Tooltip>
            }
            <Button type="link" icon={<RiEdit2Line size='2em'/>} 
              onClick={() => {
                setSelectedGoal(record);
                setShowEditGoalModal(true);
              }}
            />
            <Popconfirm
              title="Delete this goal?"
              onConfirm={() => handleDeleteGoal(record.goal_id)}
              okText="Yes"
              cancelText="No"
            >
              <Button type="link" icon={<RiDeleteBin2Line size='2em'/>} />
            </Popconfirm>
          </Space>
        )
      },
    }
  ]

  const handleAddGoal = (values) => {
    // TODO: API Call
    const newGoal = {
      goal_id: goals.length + 1,
      name: values.name,
      description: values.description || '',
      target: values.target,
      current_amount: 0,
      start_date: new Date().toISOString().split("T")[0],
      end_date: values.date ? values.date.format('YYYY-MM-DD') : null,
    };
    setGoals([...goals, newGoal]);

    console.log("Add goal:", values);
    setShowAddGoalModal(false);
  }

  const handleUpdateGoal = (values) => {
    // TODO: API call
    if (!selectedGoal) return;
    setGoals(goals.map(goal => 
      goal.goal_id === selectedGoal.goal_id 
        ? {
          ...goal,
          name: values.name,
          description: values.description || '',
          target: values.target, 
          end_date: values.date ? values.date.format('YYYY-MM-DD') : null,
        }
      : goal
    ));
    console.log("Updated goal:", values);
    setShowEditGoalModal(false);
    setSelectedGoal(null);
  }
  
  const handleDeleteGoal = (goal_id) => {
    // TODO: API Call
    setGoals(goals.filter(goal => goal.goal_id !== goal_id));
  };

  const handleContributeGoal = (values) => {
    // TODO: API Call
    if (!selectedGoal) return;
    setGoals(goals.map(goal => 
      goal.goal_id === selectedGoal.goal_id 
        ? {
          ...goal,
          current_amount: goal.current_amount + values.amount,
        }
      : goal
    ));
    console.log(`Contribute to goal ${selectedGoal.name} with ${values.amount} -> current amount: ${selectedGoal.current_amount + values.amount}`);
    setShowContributeGoalModal(false);
    setSelectedGoal(null);
  }

  return (
    <Layout className="subpageLayout">
      <Row justify="space-between" align="middle" className="saving-goals-header">
        <Col>
          <h2 className="saving-goals-title">🏆 Saving Goals</h2>
        </Col>
        <Col>
          <button onClick={() => setShowAddGoalModal(true)} className="add-goal-btn"><PlusOutlined/> Add Goal</button>
        </Col>
      </Row>
      {goals.length === 0 ? <p className="description">No saving goals set</p> :
        <>
          <Space className="filter-buttons">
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

          <Table columns={columns} dataSource={filteredData} rowKey="goal_id"/>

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
              
              const startDate = new Date(selectedGoal.start_date);
              const daysLeft = calculateDaysLeft(selectedGoal.end_date);
              let days =  (selectedGoal.current_amount >= selectedGoal.target ? 'Completed' : (daysLeft > 0 ? `${daysLeft} days` : 'Deadline passed'));
              if (selectedGoal.end_date === null && selectedGoal.current_amount < selectedGoal.target) {
                days = <IoIosInfinite size={20}/>;
              }

              return (
                <Layout className="goal-details-layout">
                  <Layout>
                    <Content className="goal-details-content">
                      <h2>{selectedGoal.name}</h2>
                      <p className='description'>{selectedGoal.description}</p>
                    </Content>
                    <Sider width="25%" className="goal-details-sider">
                    <Progress
                      type="circle"
                      percent={(( selectedGoal.current_amount / selectedGoal.target) * 100).toFixed(0)}
                      size="small"
                    />
                    </Sider>
                  </Layout>
                  <Content className="goal-details-content">
                    <table>
                      <tbody>
                        <tr><td width="70%"><strong>Target</strong></td><td width="10%"></td><td>${selectedGoal.target}</td></tr>
                        <tr><td width="70%"><strong>Time to reach your goal</strong></td><td width="10%"></td><td>{days}</td></tr>
                        <tr><td width="70%"><strong>Saved since {startDate.getDate()} {startDate.toLocaleString('en-US', {month: 'short'})} {startDate.getFullYear()}</strong></td><td width="10%"></td><td>${selectedGoal.current_amount}</td></tr>
                      </tbody>
                    </table>
                  </Content>
                </Layout>
              );
            }) ()}
          </Modal>
        </>
      }

      <GoalFormModal
        open={showAddGoalModal}
        mode="add"
        onSave={handleAddGoal}
        onCancel={() => setShowAddGoalModal(false)}
      />

      <GoalFormModal
        open={showEditGoalModal}
        mode="edit"
        initialValues={selectedGoal}
        onSave={handleUpdateGoal}
        onCancel={() => {
          setShowEditGoalModal(false);
          setSelectedGoal(null);
        }}
      />

      <ContributeGoalModal
        open={showContributeGoalModal}
        goal={selectedGoal}
        onSave={handleContributeGoal}
        onCancel={() => {
          setShowContributeGoalModal(false);
          setSelectedGoal(null);
        }}
      />
    </Layout>
  );
};

export default SavingGoals;
