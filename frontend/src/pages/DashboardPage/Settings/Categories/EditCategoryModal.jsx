import { Modal, Form, Input, Select, Button, message } from "antd";
import { useState } from "react";
import CategoryService from "@/api/CategoryService.js";
import { useQueryClient } from "@tanstack/react-query";
import { categoriesKey } from "@/queries/useCategoriesQuery.js";
import { transactionsKey} from "@/queries/useTransactionsQuery.js";

export default function EditCategoryModal({ open, onClose, categories }) {
  const [form] = Form.useForm();
  const queryClient = useQueryClient();
  const [loading, setLoading] = useState(false);
  const [selectedCategoryId, setSelectedCategoryId] = useState(null);

  const handleCategoryChange = (categoryId) => {
    setSelectedCategoryId(categoryId);
    const category = categories.find((cat) => cat.id === categoryId);
    if (category) {
      form.setFieldsValue({
        name: category.name,
        icon: category.icon,
      });
    }
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);

      const payload = {
        name: values.name.trim(),
        icon: values.icon,
        isActive: true,
      };

      await CategoryService.update(selectedCategoryId, payload);
      message.success("Category updated successfully");
      queryClient.invalidateQueries({ queryKey: categoriesKey });
      queryClient.invalidateQueries({ queryKey: transactionsKey });

      form.resetFields();
      onClose();
    } catch (err) {
      console.error("Error updating category:", err);
      message.error("Failed to update category");
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal
      title="Edit Category"
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      confirmLoading={loading}
      okText="Save"
    >
      <Form form={form} layout="vertical">
        <Form.Item
          name="categoryId"
          label="Select Category"
          rules={[{ required: true, message: "Please select a category" }]}
        >
          <Select
            placeholder="Choose category to edit"
            onChange={handleCategoryChange}
          >
            {categories?.map((cat) => (
              <Select.Option key={cat.id} value={cat.id}>
                {cat.icon} {cat.name}
              </Select.Option>
            ))}
          </Select>
        </Form.Item>

        <Form.Item
          name="name"
          label="New Name"
          rules={[
            { required: true, message: "Please enter new name" },
            { max: 20, message: "Name cannot exceed 20 characters" },
          ]}
        >
          <Input placeholder="Enter new category name" />
        </Form.Item>

        <Form.Item
          name="icon"
          label="Icon"
          rules={[{ required: true, message: "Please choose an icon" }]}
        >
          <Input placeholder="icon" />
        </Form.Item>
      </Form>
    </Modal>
  );
}
