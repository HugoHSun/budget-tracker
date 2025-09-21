import React, { useEffect, useState } from 'react';
import {
  Modal, 
  Form,
  InputNumber,
  Progress,
  Space,
  Button
} from 'antd';
import { LiaPiggyBankSolid } from "react-icons/lia";

import './SavingGoals.css'
import { calculateDaysLeft } from './SavingGoals';

const ContributeGoalModal = ({ open, goal, onSave, onCancel}) => {
  const [form] = Form.useForm();
  const [percent, setPercent] = useState(0);
  const [days, setDays] = useState('');

  useEffect(() => {
    if (!goal) return;
    // update percent 
    const initialPercent = (goal?.current_amount / goal?.target)*100;
    setPercent(initialPercent);

    if (!goal?.end_date){ // null
      setDays('No deadline');
    } else {
      let daysLeft = calculateDaysLeft(goal?.end_date);
      setDays(`${daysLeft} days`);
    }
  }, [goal]);
  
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

  const onInputChange = () => {
    form.validateFields()
      .then(values => {
        const curPercent = (((goal?.current_amount + values.amount)/ goal?.target)*100)|| 0;
        setPercent(curPercent);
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
      {/* Progress bar */}
      <div style={{ marginBottom: '2rem' }}>
        <div style={{display: "flex", justifyContent: "space-between", width: '88%', marginLeft: '12%'}}>
          <span>
            ${((goal?.current_amount || 0) + (form.getFieldValue("amount") || 0)).toFixed(2)}
          </span>
          <span>${goal?.target?.toFixed(2) || 0}</span>
        </div>
        <Progress percent={percent} type="line" format={(p) => ( p === 100 ? '100%' : `${p.toFixed(2)}%`) } percentPosition={{ align: 'start', type: 'outer'}}/>

        <div style={{display: "flex", justifyContent: "flex-end"}}>
          <small>{days}</small>
        </div>
      </div>

      {/* Bottom-right aligned input + button */}
      <div style={{ display: "flex", justifyContent: "flex-end" }}>
        <Form
          form={form}
          layout="inline"
          name="contribute_form"
        >
          <Form.Item
            name="amount"
            style={{ margin: 0 }}
            rules={[
              {required: true, message: 'Please enter an amount'},
              { validator: (_, value) => value >= 1 ? Promise.resolve(): Promise.reject('You must contribute at least $1')}
            ]}
          >
            <InputNumber
              min={1}
              step={0.01}
              precision={2}
              style={{ width:150, borderTopRightRadius: 0, borderBottomRightRadius: 0 }}
              onChange={onInputChange}
            />
          </Form.Item>
            
          <Button type="primary" onClick={handleOk} style={{ borderTopLeftRadius: 0, borderBottomLeftRadius: 0, padding: 5}}><LiaPiggyBankSolid size='2em'/></Button>
        </Form>
      </div>
    </Modal>
  );
};

export default ContributeGoalModal;