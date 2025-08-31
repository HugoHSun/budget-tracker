import React, { useState } from 'react';
import {
  Button,
  Form,
  Input,
  theme,
  Typography
} from 'antd';

// adapted from https://ant.design/components/form
const formItemLayout = {
  labelCol: {
    xs: { span: 24 },
    sm: { span: 10 },
  },
  wrapperCol: {
    xs: { span: 24 },
    sm: { span: 16 },
  },
};

const tailFormItemLayout = {
  wrapperCol: {} // i think this overwrites the wrapper style lol maybe can tweak this
};


const Signup = () => {
  const [form] = Form.useForm();
  // const onFinish = values => {
  //   console.log('Received values of form: ', values);
  // };
  const {
    token: { colorBgContainer },
  } = theme.useToken();
  const { Text } = Typography;

  return (
    <div style={{ display: 'flex', justifyContent: 'center', minHeight: '100vh', alignItems: 'center', background: colorBgContainer}}>
      <Form
        {...formItemLayout}
        form={form}
        name="register"
        // onFinish={onFinish}
        style={{ maxWidth: 600 }}
        scrollToFirstError
      >
        
        <Text type="primary" style={{ display: 'block', marginBottom: 16, fontSize: 24, fontWeight: 'bold' }}>Welcome to the Signup Page!</Text>
        <Text type="primary" style={{ display: 'block', marginBottom: 16 }}>This is also placeholder text</Text>
        
        <Form.Item
          name="username"
          label="Username"
          tooltip="Please do not use your real name."
          rules={[{ required: true, message: 'Please input your username!', whitespace: true }]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          name="email"
          label="E-mail"
          rules={[
            {
              type: 'email',
              message: 'The input is not valid E-mail!',
            },
            {
              required: true,
              message: 'Please input your E-mail!',
            },
          ]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          name="password"
          label="Password"
          rules={[
            {
              required: true,
              message: 'Please input your password!',
            },
          ]}
          hasFeedback
        >
          <Input.Password />
        </Form.Item>

        <Form.Item
          name="confirm"
          label="Confirm Password"
          dependencies={['password']}
          hasFeedback
          rules={[
            {
              required: true,
              message: 'Please confirm your password!',
            },
            ({ getFieldValue }) => ({
              validator(_, value) {
                if (!value || getFieldValue('password') === value) {
                  return Promise.resolve();
                }
                return Promise.reject(new Error('The passwords do not match!'));
              },
            }),
          ]}
        >
          <Input.Password />
        </Form.Item>

        <Form.Item {...tailFormItemLayout}>
          <Button type="primary" htmlType="submit">
            Register
          </Button>
        </Form.Item>
      </Form>
    </div>
  );
};
export default Signup;