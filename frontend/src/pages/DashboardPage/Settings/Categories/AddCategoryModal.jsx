import {Modal, Form, Input, Select, Button, message, Row, Col, Popover} from "antd";
import CategoryService from "@/api/CategoryService.js";
import { useQueryClient } from "@tanstack/react-query";
import { categoriesKey } from "@/queries/useCategoriesQuery.js";
import { useState } from "react";
import EmojiPicker from "emoji-picker-react";
import {SmileOutlined} from "@ant-design/icons";
import IconAndNameFields from "@/pages/DashboardPage/Settings/Categories/IconAndNameFields.jsx";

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
      message.success("Category added successfully");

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
          <IconAndNameFields form={form}/>
      </Form>
    </Modal>
  );
}
