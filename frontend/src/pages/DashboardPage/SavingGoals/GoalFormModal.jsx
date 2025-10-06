import React, { useEffect } from 'react';
import { Modal, Form, Input, InputNumber, DatePicker } from 'antd';
import dayjs from "dayjs";

const GoalFormModal = ({ open, mode = "add", title, initialValues, onSave, onCancel }) => {
  const [form] = Form.useForm();

  useEffect(() => {
    if (open) {
      form.setFieldsValue({
        ...initialValues,
        target: initialValues?.targetAmount || null,
        date: initialValues?.endDate ? dayjs(initialValues.endDate) : null
      });
    }
  }, [open, initialValues, form]);

  const disabledDate = (current) => {
    // can not select days before today and today
    return current && current.valueOf() < Date.now();
  }

  const handleOk = () => {
    form.validateFields()
      .then(values => {
        onSave(values);
        form.resetFields();
      })
      .catch(info => {
        console.log('Validate Failed:', info);
      });
  };

  const handleCancel = () => {
    onCancel();
    form.resetFields();
  }

  return (
    <Modal
      title={title || (mode === "add" ? "Add Savings Goal" : "Edit Saving Goal")}
      open={open}
      onOk={handleOk}
      onCancel={handleCancel}
      okText={mode === "add" ? "Save Goal" : "Update Goal"}
    >
      <Form 
        form={form} 
        layout="vertical" 
        name={mode === "add" ? "add_goal_form" : "edit_goal_form"}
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
          rules={[
            { required: true, type: "number", min: 1, message: 'Target must be at least $1' },
          ]}
        >
          <InputNumber 
            style={{ width: '100%' }}
            min="1"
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
  );
};

export default GoalFormModal; 