import React, { useState} from 'react';
import { Button, Col, DatePicker, Form, Input, InputNumber, Layout, Modal, Progress, Row, Space, Table, Tooltip } from 'antd';
import { EditOutlined, DeleteOutlined, PlusOutlined } from '@ant-design/icons';
import { LiaPiggyBankSolid } from "react-icons/lia";
import { RiDeleteBin2Line, RiEdit2Line } from "react-icons/ri";
import { IoIosInfinite } from "react-icons/io";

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

const SavingGoals = () => {
  const [filter, setFilter] = useState('all'); // all, active, completed
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [selectedGoal, setSelectedGoal] = useState(null);
  const [showAddGoalModal, setShowAddGoalModal] = useState(false);
  const [form] = Form.useForm();
  const goalView = (row) => {
    setSelectedGoal(row);
    setIsModalVisible(true);
  }

  const disabledDate = (current) => {
    // can not select days before today and today
    return current && current.valueOf() < Date.now();
  }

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
            <Tooltip title="Contribute"><Button type="link" icon={<LiaPiggyBankSolid size='2.2em'/>}/></Tooltip>
          }
          <Button type="link" icon={<RiEdit2Line size='2em'/>} />
          <Button type="link" icon={<RiDeleteBin2Line size='2em'/>} />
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

  const handleOk = () => {
    form.validateFields()
      .then(values => {
        addGoal(values);
        setShowAddGoalModal(false);
        form.resetFields();
      })
      .catch(info => {
        console.log('Validate Failed:', info);
      });
  }
  
  const handleCancel = () => {
    setShowAddGoalModal(false);
    form.resetFields();
  }

  const addGoal = (values) => {
    // to be implemented
    data.push({
      goal_id: data.length + 1,
      name: values.name,
      description: values.description || '',
      target: values.target,
      current_amount: 0,
      start_date: new Date().toISOString().split("T")[0],
      end_date: values.date ? values.date.format('YYYY-MM-DD') : null,
    })
    console.log("Add goal clicked", values);
    console.log(data);
  }

  return (
    <>
      <Row justify="space-between" align="middle" style={{ marginBottom: 50 }}>
        <Col>
          <h2 style={{ margin: 0 }}>🏆 Saving Goals</h2>
        </Col>
        <Col>
          <button onClick={() => setShowAddGoalModal(true)} style={{ color: 'blue', background: 'white'}}><PlusOutlined/> Add Goal</button>
        </Col>
      </Row>
      {data.length === 0 ? <p className="description">No saving goals set</p> :
        <>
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
      }

      <Modal
        title="Add Savings Goal"
        open={showAddGoalModal}
        onOk={handleOk}
        onCancel={handleCancel}
        okText="Save Goal"
      >
        <Form 
          form={form}
          layout="vertical"
          name="add_goal_form"
        >
          <Form.Item
            name="name"
            label="Goal Name"
            rules={[{ required: true, message: 'Please input the goal name' }]}
          >
            <Input placeholder="New Laptop" />
          </Form.Item>
          <Form.Item
            name="description"
            label="Description"
            rules={[{ required: false }]}
          >
            <Input.TextArea placeholder="What is this goal about?" />
          </Form.Item>
          <Form.Item
            name="target"
            label="Target Amount ($)"
            rules={[{ required: true, message: 'Please input the target amount you are aiming to save' }, { type: 'number', min: 1, message: 'Target must be at least $1' }]}
          >
            <InputNumber 
              style={{ width: '100%' }}
              defaultValue='1'
              min="0"
              step="0.01"
              precision={2}
            />
          </Form.Item>
          <Form.Item
            name="date"
            label="End Date"
            rules={[{ required: false }]}
          >
            <DatePicker
              disabledDate={disabledDate}
              showToday={false}
            />
          </Form.Item>
        </Form>        
      </Modal>
    </>
  );
};

export default SavingGoals;
