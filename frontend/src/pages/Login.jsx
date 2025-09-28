import React, { useState } from "react";
import {
  Button,
  Card,
  Form,
  Input,
  Typography,
  theme,
  message,
  Divider,
} from "antd";
import { MailOutlined, LockOutlined } from "@ant-design/icons";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "@/auth/AuthProvider";

const { Title, Text } = Typography;

const Login = () => {
  const { login, status } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [submitting, setSubmitting] = useState(false);

  const {
    token: { colorBgLayout, colorBgElevated, borderRadiusLG, boxShadowSecondary },
  } = theme.useToken();

  const from = location.state?.from ? (location.state.from).pathname : "/dashboard";
  const initialEmail = location.state?.email;

  const onFinish = async (values) => {
    try {
      setSubmitting(true);
      await login({ email: values.email, password: values.password });
      navigate(from, { replace: true });
    } catch (err) {
      message.error(err?.response?.data?.message || "Login failed. Please try again.");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      style={{
        minHeight: "100vh",
        background: colorBgLayout,
        display: "grid",
        placeItems: "center",
        padding: 24,
      }}
    >
      <Card
        bordered={false}
        style={{
          width: "100%",
          maxWidth: 520,
          background: colorBgElevated,
          borderRadius: borderRadiusLG,
          boxShadow: boxShadowSecondary,
        }}
      >
        <div style={{ textAlign: "center", marginBottom: 8 }}>
          <Title level={3} style={{ marginBottom: 4 }}>Welcome back</Title>
          <Text type="secondary">Sign in to your account</Text>
        </div>

        <Form
          name="login"
          layout="vertical"
          onFinish={onFinish}
          initialValues={{ remember: true, email: initialEmail }}
          autoComplete="off"
          disabled={submitting || status === "loading"}
        >
          <Form.Item
            label="Email"
            name="email"
            rules={[
              { required: true, message: "Please enter your email" },
              { type: "email", message: "Please enter a valid email address" },
            ]}
          >
            <Input prefix={<MailOutlined />} placeholder="you@example.com" />
          </Form.Item>

          <Form.Item
            label="Password"
            name="password"
            rules={[{ required: true, message: "Please enter your password" }]}
          >
            <Input.Password prefix={<LockOutlined />} placeholder="••••••••" />
          </Form.Item>

          <Button type="primary" htmlType="submit" loading={submitting} block style={{ height: 40, fontWeight: 600 }}>
            Sign in
          </Button>

          <Divider style={{ margin: "16px 0" }} />

          <div style={{ display: "flex", flexDirection: "column", textAlign: "center", gap: 8 }}>
            <Text type="secondary">
              Don’t have an account? <Link to="/signup">Create one</Link>
            </Text>
            <Text type="secondary">
              <Link to="/">Go back home</Link>
            </Text>
          </div>
        </Form>
      </Card>
    </div>
  );
};

export default Login;
