import React, { useState } from "react";
import {
  Button,
  Card,
  Col,
  Divider,
  Form,
  Input,
  Row,
  Typography,
  theme,
  message,
} from "antd";
import { MailOutlined, LockOutlined, UserOutlined, CheckOutlined, CloseOutlined } from "@ant-design/icons";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "@/auth/AuthProvider";

const { Text, Title } = Typography;

// Regular expressions for password validation
const passwordRules = {
  minLength: /.{8,}/,
  upperCase: /[A-Z]/,
  lowerCase: /[a-z]/,
  number: /\d/,
  specialChar: /[!@#$%^&*(),.?'":;{}|<>/\\\[\]]/,
};

const Signup = () => {
  const [form] = Form.useForm();
  const { register } = useAuth();
  const navigate = useNavigate();
  const [submitting, setSubmitting] = useState(false);
  const [password, setPassword] = useState("");
  const [passwordStrength, setPasswordStrength] = useState({
    minLength: false,
    upperCase: false,
    lowerCase: false,
    number: false,
    specialChar: false,
  });

  const handlePasswordChange = (e) => {
    const newPassword = e.target.value;
    setPassword(newPassword);

    // Check each requirement
    setPasswordStrength({
      minLength: passwordRules.minLength.test(newPassword),
      upperCase: passwordRules.upperCase.test(newPassword),
      lowerCase: passwordRules.lowerCase.test(newPassword),
      number: passwordRules.number.test(newPassword),
      specialChar: passwordRules.specialChar.test(newPassword),
    });
  };

  const renderChecklist = () => (
    <ul style={{listStyleType: "none"}}>
      <li style={{ color: passwordStrength.minLength ? "green" : "red" }}>
        {passwordStrength.minLength ? <CheckOutlined/> : <CloseOutlined/>} Minimum 8 characters
      </li>
      <li style={{ color: passwordStrength.upperCase ? "green" : "red" }}>
        {passwordStrength.upperCase ? <CheckOutlined/> : <CloseOutlined/>} At least one uppercase letter
      </li>
      <li style={{ color: passwordStrength.lowerCase ? "green" : "red" }}>
        {passwordStrength.lowerCase ? <CheckOutlined/> : <CloseOutlined/>} At least one lowercase letter
      </li>
      <li style={{ color: passwordStrength.number ? "green" : "red" }}>
        {passwordStrength.number ? <CheckOutlined/> : <CloseOutlined/>} At least one digit
      </li>
      <li style={{ color: passwordStrength.specialChar ? "green" : "red" }}>
        {passwordStrength.specialChar ? <CheckOutlined/> : <CloseOutlined/>} At least one special character (! @ # $ % ^ & * ( ) , . ? ' " : ; &#123; &#125; | &lt; &gt; / \ [ ])
      </li>
    </ul>
  );

  const {
    token: {
      colorBgLayout,
      colorBgElevated,
      borderRadiusLG,
      boxShadowSecondary,
    },
  } = theme.useToken();

  const onFinish = async (values) => {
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
        style={{
          width: "100%",
          maxWidth: 600,
          background: colorBgElevated,
          borderRadius: borderRadiusLG,
          boxShadow: boxShadowSecondary,
        }}
        bordered={false}
      >
        <div style={{ textAlign: "center", marginBottom: 8 }}>
          <Title level={3} style={{ marginBottom: 4 }}>
            Create your account
          </Title>
          <Text type="secondary">It takes less than a minute.</Text>
        </div>

        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          scrollToFirstError
          disabled={submitting}
        >
          {/* Names in one row on md+; stacked on small screens */}
          <Row gutter={12}>
            <Col xs={24} sm={12}>
              <Form.Item
                name="firstName"
                label="First name"
                rules={[{ required: true, message: "Please enter your first name" }]}
              >
                <Input prefix={<UserOutlined />} placeholder="First name" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="lastName"
                label="Last name"
                rules={[{ required: true, message: "Please enter your last name" }]}
              >
                <Input prefix={<UserOutlined />} placeholder="Last name" />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item
            name="email"
            label="E-mail"
            rules={[
              { type: "email", message: "Please enter a valid email" },
              { required: true, message: "Please enter your email" },
            ]}
          >
            <Input prefix={<MailOutlined />} placeholder="you@example.com" />
          </Form.Item>

          <Form.Item
            name="password"
            label="Password"
            rules={[
              { required: true, message: "" },
              {
                validator: (_, value) => {
                  if (!passwordStrength.minLength) {
                    return Promise.reject("Password must be at least 8 characters.");
                  }
                  if (!passwordStrength.upperCase) {
                    return Promise.reject("Password must contain at least one uppercase letter.");
                  }
                  if (!passwordStrength.lowerCase) {
                    return Promise.reject("Password must contain at least one lowercase letter.");
                  }
                  if (!passwordStrength.number) {
                    return Promise.reject("Password must contain at least one number.");
                  }
                  if (!passwordStrength.specialChar) {
                    return Promise.reject("Password must contain at least one special character.");
                  }
                  return Promise.resolve();
                },
              },
            ]}
            hasFeedback
          >
            <Input.Password prefix={<LockOutlined />} placeholder="••••••••" value={password} onChange={handlePasswordChange}/>
          </Form.Item>

          {/* Password Strength Checklist */}
          <Form.Item>
            <div style={{ fontSize: "12px" }}>
              {renderChecklist()}
            </div>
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
            <Input.Password prefix={<LockOutlined />} placeholder="••••••••" />
          </Form.Item>

          <Button
            type="primary"
            htmlType="submit"
            loading={submitting}
            block
            style={{ height: 40, fontWeight: 600 }}
          >
            Sign up
          </Button>

          <Divider style={{ margin: "16px 0" }} />

          <div style={{ display: "flex", flexDirection: "column", textAlign: "center", gap: 8 }}>
            <Text type="secondary">
              Already have an account?{" "}
              <Link to="/login">Sign in</Link>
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

export default Signup;
