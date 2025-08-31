import React from 'react';
import { Button, Checkbox, Form, Input, theme, Typography } from 'antd';
import { Link } from 'react-router-dom';


// const onFinish = values => {
//   console.log('Success:', values);
// };
// const onFinishFailed = errorInfo => {
//   console.log('Failed:', errorInfo);
// };

// adapted from https://ant.design/components/form
const Login = () => {
  const {
    token: { colorBgContainer },
  } = theme.useToken();
  const { Text } = Typography;
  
  return (
    <div style={{ display: 'flex', justifyContent: 'center', minHeight: '100vh', alignItems: 'center', background: colorBgContainer}}>
      <Form
        name="basic"
        style={{maxWidth: 600 }}
        initialValues={{ remember: true }}
        // onFinish={onFinish}
        // onFinishFailed={onFinishFailed}
        autoComplete="off"
      >
        <Text type="primary" style={{ display: 'block', marginBottom: 16, fontSize: 24, fontWeight: 'bold' }}>Welcome to the Login Page!</Text>
        <Text type="primary" style={{ display: 'block', marginBottom: 16 }}>This is placeholder text</Text>
        <Form.Item
          label="Username"
          name="username"
          rules={[{ required: true, message: 'Please input your username!' }]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          label="Password"
          name="password"
          rules={[{ required: true, message: 'Please input your password!' }]}
        >
          <Input.Password />
        </Form.Item>

        <Form.Item name="remember" valuePropName="checked" label={null}>
          <Checkbox>Remember me</Checkbox>
        </Form.Item>

        <Text type="secondary" style={{ display: 'block', marginBottom: 16 }}>
          Don't have an account? <Link to="/signup">Create one</Link>
        </Text>

        <Form.Item label={null}>
          <Button type="primary" htmlType="submit">
            Submit
          </Button>
        </Form.Item>
      </Form>
    </div>
  );
};

export default Login;