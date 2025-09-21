import React from 'react';
import { Modal, Form, Input, Select } from 'antd';


const EMOJI_OPTIONS = [
  { label: '💰 Money', value: '💰' },
  { label: '🛒 Cart', value: '🛒' },
  { label: '🚗 Car', value: '🚗' },
  { label: '🏠 House', value: '🏠' },
  { label: '🎬 Entertainment', value: '🎬' },
  { label: '🍔 Food', value: '🍔' },
  { label: '💊 Health', value: '💊' },
  { label: '📚 Education', value: '📚' },
  { label: '🎮 Gaming', value: '🎮' },
  { label: '✈️ Travel', value: '✈️' },
  { label: 'Custom', value: '📁' },
];


const CategoryModal = ({ category, onSave, onCancel }) => {
  const [form] = Form.useForm();


  const handleOk = () => {
    form.validateFields()
      .then(values => {
        onSave(values);
        form.resetFields();
      });
  };


  return (
    <Modal
      title={category ? 'Edit Category' : 'Add Category'}
      open={true}
      onOk={handleOk}
      onCancel={onCancel}
    >
      <Form
        form={form}
        layout="vertical"
        initialValues={category || {}}
      >
        <Form.Item
          name="name"
          label="Category Name"
          rules={[{ required: true, message: 'Please enter category name' }]}
        >
          <Input />
        </Form.Item>


        <Form.Item
          name="icon"
          label="Icon"
          rules={[{ required: true, message: 'Please select an icon' }]}
        >
          <Select
            options={EMOJI_OPTIONS}
          />
        </Form.Item>
      </Form>
    </Modal>
  );
};


export default CategoryModal;
