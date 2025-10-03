import React, { useEffect, useState } from 'react';
import {
  Modal, 
  Form,
  Flex,
  InputNumber,
  Progress,
  Space,
  Button
} from 'antd';
import { LiaPiggyBankSolid } from "react-icons/lia";

import './SavingGoals.css'
import { calculateDaysLeft } from './SavingGoals';

const GoalCalculation = ({ goal, form }) => {
  const amount = Form.useWatch('amount', form);

  const contributed = goal?.contributedAmount || 0;
  const currentAmount = contributed + (Number(amount) || 0);
  const curPercent = ((currentAmount / goal?.targetAmount) * 100) || 0;

  return (
    // Progress bar
    <div style={{ marginBottom: '2rem' }}>
        <div style={{display: "flex", justifyContent: "space-between", width: '88%', marginLeft: '12%'}}>
          <span>${currentAmount.toFixed(2)}</span>
          <span>${goal?.targetAmount?.toFixed(2) || 0}</span>
        </div>
        <Progress percent={curPercent} type="line" format={(p) => ( p === 100 ? '100%' : `${p.toFixed(2)}%`) } percentPosition={{ align: 'start', type: 'outer'}}/>

        <div style={{display: "flex", justifyContent: "flex-end"}}>
          <small>{!goal?.endDate ? 'No deadline' : `${calculateDaysLeft(goal?.endDate)} days`}</small>
        </div>
      </div>
  )
}

const ContributeGoalModal = ({ open, goal, onSave, onCancel}) => {
  const [form] = Form.useForm();  
  const handleOk = () => {
    form.validateFields()
      .then(values => {
        onSave(values);
        form.resetFields();
      })
      .catch(error => {
        console.log('Validate Failed', error);
      });
  };
  
  const handleCancel = () => {
    onCancel();
    form.resetFields();
  }

  return (
    <Modal 
      title={'Contribute to'}
      open={open}
      onOk={handleOk}
      onCancel={handleCancel}
      footer={null}
    >
      <h2>{goal?.name}</h2>
      <GoalCalculation goal={goal} form={form}/>

      {/* Bottom-right aligned input + button */}
      <div style={{ display: "flex", justifyContent: "flex-end" }}>
        <Form
          form={form}
          layout="inline"
          name="contribute_form"
        >
          <Form.Item
            name="amount"
            style={{ margin: 0 ,marginBottom: 24 }}
            rules={[
              {required: true, message: ''},
              { validator: (_, value) => value >= 1 ? Promise.resolve(): Promise.reject('You must contribute at least $1')}
            ]}
            wrapperCol={{ span: 24}}
          >
            <Flex justify="flex-end" align="center">
            <InputNumber
              min={1}
              step={0.01}
              precision={2}
              style={{ width:150, borderTopRightRadius: 0, borderBottomRightRadius: 0 }}
            />
            <Button type="primary" onClick={handleOk} style={{ borderTopLeftRadius: 0, borderBottomLeftRadius: 0, padding: 5}}><LiaPiggyBankSolid size='2em'/></Button>
            </Flex>
          </Form.Item>
        </Form>
      </div>
    </Modal>
  );
};

export default ContributeGoalModal;