import { Modal, Form, Input, Select, Button, message, Row, Col } from "antd";
import CategoryService from "@/api/CategoryService.js";
import { useQueryClient } from "@tanstack/react-query";
import { categoriesKey } from "@/queries/useCategoriesQuery.js";
import { useState } from "react";

export default function AddCategoryModal({ open, onClose }) {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const queryClient = useQueryClient();

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);

      const payload = {
        name: values.name.trim(),
        icon: values.icon,
        isActive: true,
      };

      await CategoryService.create(payload);
      message.success("✅ Category added successfully");

      // Refresh categories
      queryClient.invalidateQueries({ queryKey: categoriesKey });

      form.resetFields();
      onClose();
    } catch (err) {
      console.error("❌ Error adding category:", err);
      message.error("Failed to add category");
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal
      title="➕ Add New Category"
      open={open}
      onOk={handleSubmit}
      onCancel={onClose}
      confirmLoading={loading}
      okText="Add"
    >
      <Form layout="vertical" form={form}>
        <Row gutter={16}>
          <Col span={6}>
            <Form.Item
              name="icon"
              label="Icon"
              rules={[{ required: true, message: "Please enter an icon" }]}
            >
              <Input placeholder="icon" />
            </Form.Item>
          </Col>

          <Col span={18}>
            <Form.Item
              name="name"
              label="Category Name (Maximum 20 characters)"
              rules={[
                { required: true, message: "Please enter category name" },
                { max: 20, message: "Name must be 20 characters or less" },
              ]}
            >
              <Input placeholder="e.g. Groceries" />
            </Form.Item>
          </Col>
        </Row>
      </Form>
    </Modal>
  );
}
