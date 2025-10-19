import { Modal, Form, Input, Select, Tabs, Row, Col, Button, Popover, message } from "antd";
import { SmileOutlined } from "@ant-design/icons";
import EmojiPicker from 'emoji-picker-react';
import { useState } from "react";
import CategoryService from "@/api/CategoryService.js";
import { useQueryClient } from "@tanstack/react-query";
import { categoriesKey } from "@/queries/useCategoriesQuery.js";
import { transactionsKey} from "@/queries/useTransactionsQuery.js";
import IconAndNameFields from "@/pages/DashboardPage/Settings/Categories/IconAndNameFields.jsx";

export default function EditCategoryModal({ open, onClose, categories }) {
  const [form] = Form.useForm();
  const queryClient = useQueryClient();
  const [loading, setLoading] = useState(false);
  const [selectedCategoryId, setSelectedCategoryId] = useState(null);
  const [activeTab, setActiveTab] = useState("active"); // "active" or "archived"

  // filter tabs in the modal based on active status
  const filteredCategories = categories?.filter((cat) =>
    activeTab === "active" ? cat.isActive : !cat.isActive
  );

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
      onCancel={()=>{
          form.resetFields();
          onClose();
        }
      }
      confirmLoading={loading}
      okText="Save"
    >
      <Tabs
        activeKey={activeTab}
        onChange={(key) => {
          setActiveTab(key);
          form.resetFields();
          setSelectedCategoryId(null);
        }}
        items={[
          { key: "active", label: "Active" },
          { key: "archived", label: "Archived" },
        ]}
      />
      <Form form={form} layout="vertical">
        <Form.Item
          name="categoryId"
          label={`Select ${activeTab === "active" ? "Active" : "Archived"} Category`}
          rules={[{ required: true, message: "Please select a category" }]}
        >
          <Select
            placeholder={`Choose ${activeTab === "active" ? "active" : "archived"} category`}
            onChange={handleCategoryChange}
          >
            {filteredCategories?.length > 0 ? (
              filteredCategories.map((cat) => (
                <Select.Option key={cat.id} value={cat.id}>
                  {cat.icon} {cat.name}
                </Select.Option>
              ))
            ) : (
              <Select.Option disabled>No categories found</Select.Option>
            )}
          </Select>
        </Form.Item>

        {/* Input fields for icon and name */}
        <IconAndNameFields
          form={form}
        />

      </Form>
    </Modal>
  );
}
