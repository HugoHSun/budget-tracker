import { Card, Row, Col, Button } from 'antd';
import React from 'react';
import { Space, Table, Progress, Tooltip } from 'antd';
import { EditOutlined, DeleteOutlined } from '@ant-design/icons';

const columns = [
  {
    title: 'Goal',
    dataIndex: 'goal',
    key: 'goal',
    render: (text) => <a>{text}</a>,
  },
  {
    title: 'Target',
    dataIndex: 'target',
    key: 'target',
  },
  {
    title: 'Deadline',
    dataIndex: 'deadline',
    key: 'deadline',
  },
  {
    title: 'Progress',
    key: 'progress',
    render: (_, { currentAmount, target }) => (
      // <span>
      //   {((currentAmount / target) * 100).toFixed(2)}%
      // </span>
      <Tooltip title={`Current: $${currentAmount}`}>
        <Progress
          type="circle"
          percent={((currentAmount / target) * 100).toFixed(0)}
          size="small"
        />
      </Tooltip>
    ),
  }, 
  {
    title: '',
    key: 'action',
    render: () => (
      <Space size="middle">
        <Button type="link" icon={<EditOutlined />} />
        <Button type="link" icon={<DeleteOutlined />} />
      </Space>
    ),
  }
]

const data = [
  {
    key: '1',
    goal: 'New Laptop',
    target: 1500,
    currentAmount: 2500,
    deadline: '2024-12-31',
  },
  {
    key: '2',
    goal: 'Vacation',
    target: 3000,
    currentAmount: 1200,
    deadline: '2025-06-30',
  },
];

const SavingGoals = () => {
  return (
    <>
      <h2 style={{ marginBottom: 16 }}>My Saving Goals</h2>
      <Button type="primary" style={{ marginBottom: 16 }}>Add New Goal</Button>

      <Table columns={columns} dataSource={data} />
    </>
  );
};

export default SavingGoals;
