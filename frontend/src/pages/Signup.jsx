import React, { useState } from "react";
import { Button, Form, Input, theme, Typography, message } from "antd";
import { useNavigate } from "react-router-dom";
import { useAuth } from "@/auth/AuthProvider";

const formItemLayout = {
  labelCol: { xs: { span: 24 }, sm: { span: 8 } },
  wrapperCol: { xs: { span: 24 }, sm: { span: 16 } },
};

const tailFormItemLayout = { wrapperCol: { xs: { span: 24 }, sm: { offset: 8, span: 16 } } };

const Signup = () => {
  const [form] = Form.useForm();
  const {
    token: { colorBgContainer },
  } = theme.useToken();
  const { Text } = Typography;

  const navigate = useNavigate();
  const { register } = useAuth();
  const [submitting, setSubmitting] = useState(false);

  const onFinish = async (values) => {
    // Adjust this shape to your backend’s RegisterReq
    const req = {
      email: values.email,
      firstName: values.firstName,
      lastName: values.lastName,
      password: values.password,
    };

    try {
      setSubmitting(true);
      await register(req);
      message.success("Account created. Please sign in.");
      navigate("/login", { replace: true, state: { email: values.email, registered: true } });
    } catch (err) {
      const apiMsg = err?.response?.data?.message;
      message.error(apiMsg || "Sign up failed. Please try again.");
    } finally {
      setSubmitting(false);
    }
  };

  const onFinishFailed = () => message.error("Please check the form and try again.");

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
        {...formItemLayout}
        form={form}
        name="register"
        onFinish={onFinish}
        onFinishFailed={onFinishFailed}
        style={{ maxWidth: 640, width: "100%" }}
        scrollToFirstError
        layout="vertical"
        disabled={submitting}
      >
        <Text type="primary" style={{ display: "block", marginBottom: 16, fontSize: 24, fontWeight: "bold" }}>
          Create your account
        </Text>
        <Text type="secondary" style={{ display: "block", marginBottom: 16 }}>
          It takes less than a minute.
        </Text>

        <Form.Item
          name="firstName"
          label="First name"
          rules={[{ required: true, message: "Please enter your first name" }]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          name="lastName"
          label="Last name"
          rules={[{ required: true, message: "Please enter your last name" }]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          name="email"
          label="E-mail"
          rules={[
            { type: "email", message: "Please enter a valid email" },
            { required: true, message: "Please enter your email" },
          ]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          name="password"
          label="Password"
          rules={[{ required: true, message: "Please enter your password" }, { min: 6, message: "At least 6 characters" }]}
          hasFeedback
        >
          <Input.Password />
        </Form.Item>

        <Form.Item
          name="confirm"
          label="Confirm password"
          dependencies={["password"]}
          hasFeedback
          rules={[
            { required: true, message: "Please confirm your password" },
            ({ getFieldValue }) => ({
              validator(_, value) {
                if (!value || getFieldValue("password") === value) return Promise.resolve();
                return Promise.reject(new Error("The passwords do not match"));
              },
            }),
          ]}
        >
          <Input.Password />
        </Form.Item>

        <Form.Item {...tailFormItemLayout}>
          <Button type="primary" htmlType="submit" loading={submitting} block>
            Sign up
          </Button>
        </Form.Item>
      </Form>
    </div>
  );
};

export default Signup;
