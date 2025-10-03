import React, { useState} from 'react';
import { Button, Col, DatePicker, Form, Input, InputNumber, Layout, message, Modal, Popconfirm, Progress, Row, Space, Table, Tooltip } from 'antd';
import { EditOutlined, DeleteOutlined, PlusOutlined } from '@ant-design/icons';
import { LiaPiggyBankSolid } from "react-icons/lia";
import { RiDeleteBin2Line, RiEdit2Line } from "react-icons/ri";
import { IoIosInfinite } from "react-icons/io";

import GoalFormModal from './GoalFormModal';
import ContributeGoalModal from './ContributeGoalModal';
import './SavingGoals.css';

import SavingsGoalsService from '@/api/SavingsGoalsService';
import { useSavingsGoalsQuery } from '@/queries/useSavingsGoalsQuery';
import { useQueryClient } from "@tanstack/react-query";
import { authService } from '@/api/authService';

const { Header, Sider, Content, Footer } = Layout;

export function calculateDaysLeft(endDate) {
  const deadline = new Date(endDate);
  const today = new Date();
  const timeDiff = deadline - today;
  const daysLeft = Math.ceil(timeDiff / (1000 * 60 * 60 * 24));
  return daysLeft;
}

const SavingGoals = () => {
  const queryClient = useQueryClient();
  const { data: goals = [] } = useSavingsGoalsQuery();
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
      return (new Date(goal.endDate) >= today && goal.contributedAmount < goal.targetAmount) || (goal.endDate === null && goal.contributedAmount < goal.targetAmount);
    } else if (filter === 'completed') {
      return goal.contributedAmount >= goal.targetAmount;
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
      dataIndex: 'targetAmount',
      key: 'target',
    },
    {
      title: 'Time left',
      key: 'deadline',
      render: (_, { targetAmount, contributedAmount, endDate }) => {
        if (contributedAmount >= targetAmount) return 'Completed';
        if (!endDate) return 'No deadline';
        const daysLeft = calculateDaysLeft(endDate);
        return daysLeft > 0 ? `${daysLeft} days` : 'Deadline passed';
      },
    },
    {
      title: 'Progress',
      key: 'progress',
      render: (_, { contributedAmount, targetAmount }) => (
        <Tooltip title={`Current: $${contributedAmount}`}>
          <Progress
            type="circle"
            percent={((contributedAmount / targetAmount) * 100).toFixed(0)}
            size="small"
          />
        </Tooltip>
      ),
    }, 
    {
      title: '',
      key: 'action',
      render: (_, record ) => {
        const daysLeft = calculateDaysLeft(record.endDate);
        
        return (
          <Space size="middle">
            {(record.contributedAmount >= record.targetAmount || (daysLeft < 0 && record.goal)) ? null :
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
              onConfirm={() => handleDeleteGoal(record.id)}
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

  const handleAddGoal = async (values) => {
    const newGoal = {
      name: values.name,
      description: values.description || '',
      target: values.target,
      endDate: values.date ? values.date.format('YYYY-MM-DD') : null,
    };

    try {
      await SavingsGoalsService.create(newGoal);
      message.success("Created new goal!");
    } catch (error) {
      console.log("Error creating goal:", error);
      message.error("Failed to create goal. Please try again.");
    }
    setShowAddGoalModal(false);
  }

  const handleUpdateGoal = async (values) => {
    if (!selectedGoal) return;
    const updatedGoal = {
      name: values.name,
      description: values.description || '',
      target: values.target,
      endDate: values.date ? values.date.format('YYYY-MM-DD') : null,
    };

    try {
      await SavingsGoalsService.update(selectedGoal.id, updatedGoal);
      message.success("Updated goal!");
    } catch (error) {
      console.log("Error updating goal:", error);
      message.error("Failed to update goal. Please try again.");
    }    
    setShowEditGoalModal(false);
    setSelectedGoal(null);
  }
  
  const handleDeleteGoal = async (goal_id) => {
    try {
      await SavingsGoalsService.delete(goal_id);
      message.info("Goal deleted");
    } catch (error) {
      console.log("Error deleting goal:", error);
      message.error("Failed to delete goal. Please try again.");
    }
  };

  const handleContributeGoal = async (values) => {
    if (!selectedGoal) return;
    const data = {
      amount: values.amount,
    };

    try {
      await SavingsGoalsService.contribute(selectedGoal.id, data);
      message.success("Contributed!");
    } catch (error) {
      console.log("Error contributing to goal:", error);
      message.error("Failed to contribute. Please try again.");
    }
    setShowContributeGoalModal(false);
    setSelectedGoal(null);
  }

  return (
    <Layout className="subpageLayout">
      <Row justify="space-between" align="middle" className="saving-goals-header">
        <Col>
          <h2 className="saving-goals-title">🏆 Savings Goals</h2>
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
              const startDate = new Date(selectedGoal.createdAt);
              const daysLeft = calculateDaysLeft(selectedGoal.endDate);
              let days =  (selectedGoal.contributedAmount >= selectedGoal.targetAmount ? 'Completed' : (daysLeft > 0 ? `${daysLeft} days` : 'Deadline passed'));
              if (selectedGoal.endDate === null && selectedGoal.contributedAmount < selectedGoal.targetAmount) {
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
                      percent={(( selectedGoal.contributedAmount / selectedGoal.targetAmount) * 100).toFixed(0)}
                      size="small"
                    />
                    </Sider>
                  </Layout>
                  <Content className="goal-details-content">
                    <table style={{ width: '90%'}}>
                      <tbody>
                        <tr><td width="70%"><strong>Target</strong></td><td width="10%"></td><td>${selectedGoal.targetAmount}</td></tr>
                        <tr><td width="70%"><strong>Time to reach your goal</strong></td><td width="10%"></td><td>{days}</td></tr>
                        <tr><td width="70%"><strong>Saved since {startDate.getDate()} {startDate.toLocaleString('en-US', {month: 'short'})} {startDate.getFullYear()}</strong></td><td width="10%"></td><td>${selectedGoal.contributedAmount}</td></tr>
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
