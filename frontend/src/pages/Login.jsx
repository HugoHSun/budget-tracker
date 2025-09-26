import React, { useState } from "react";
import { Button, Checkbox, Form, Input, theme, Typography, message } from "antd";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "@/auth/AuthProvider";

const Login = () => {
  const {
    token: { colorBgContainer },
  } = theme.useToken();
  const { Text } = Typography;

  const { login, status } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [submitting, setSubmitting] = useState(false);

  // If the user came from a protected page, AuthGuard stored it here
  const from = (location.state && location.state.from && location.state.from.pathname) || "/dashboard";

  const onFinish = async (values) => {
    // values: { email, password, remember }
    try {
      setSubmitting(true);
      await login({ email: values.email, password: values.password });
      navigate(from, { replace: true });
    } catch (err) {
      message.error(err.response?.data?.message || "Login failed. Please try again.");
    } finally {
      setSubmitting(false);
    }
  };

  const onFinishFailed = () => {
    message.error("Please check the form and try again.");
  };

  return (
    <div
      style={{
        display: "flex",
        justifyContent: "center",
        minHeight: "100vh",
        alignItems: "center",
        background: colorBgContainer,
      }}
    >
      <Form
        name="login"
        style={{ maxWidth: 600 }}
        initialValues={{ remember: true }}
        onFinish={onFinish}
        onFinishFailed={onFinishFailed}
        autoComplete="off"
        layout="vertical"
        disabled={submitting || status === "loading"}
      >
        <Text type="primary" style={{ display: "block", marginBottom: 16, fontSize: 24, fontWeight: "bold" }}>
          Welcome back
        </Text>
        <Text type="secondary" style={{ display: "block", marginBottom: 16 }}>
          Sign in to your account
        </Text>

        <Form.Item
          label="Email"
          name="email"
          rules={[
            { required: true, message: "Please input your email!" },
            { type: "email", message: "Please enter a valid email address!" },
          ]}
        >
          <Input placeholder="you@example.com" />
        </Form.Item>

        <Form.Item
          label="Password"
          name="password"
          rules={[{ required: true, message: "Please input your password!" }]}
        >
          <Input.Password placeholder="••••••••" />
        </Form.Item>

        <Form.Item name="remember" valuePropName="checked" label={null}>
          <Checkbox>Remember me (keeps this session active)</Checkbox>
        </Form.Item>

        <Text type="secondary" style={{ display: "block", marginBottom: 16 }}>
          Don’t have an account? <Link to="/signup">Create one</Link>
        </Text>

        <Form.Item label={null}>
          <Button type="primary" htmlType="submit" loading={submitting} block>
            Sign in
          </Button>
        </Form.Item>
      </Form>
    </div>
  );
};

export default Login;
