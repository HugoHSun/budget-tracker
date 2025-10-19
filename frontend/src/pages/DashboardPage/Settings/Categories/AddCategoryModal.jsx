import {Modal, Form, Input, Select, Button, message, Row, Col, Popover} from "antd";
import CategoryService from "@/api/CategoryService.js";
import { useQueryClient } from "@tanstack/react-query";
import { categoriesKey } from "@/queries/useCategoriesQuery.js";
import { useState } from "react";
import EmojiPicker from "emoji-picker-react";
import {SmileOutlined} from "@ant-design/icons";

export default function AddCategoryModal({ open, onClose }) {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const queryClient = useQueryClient();
  const [emojiPickerOpen, setEmojiPickerOpen] = useState(false);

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
        <Row gutter={16} align="bottom">
          <Col span={6} >
            <Form.Item
              name="icon"
              label="Icon"
              rules={[{ required: true, message: "Please choose an icon" }]}
              style={{ marginBottom: 0 }}
            >
              <Input placeholder="Pick an icon" readOnly />
            </Form.Item>
          </Col>

          <Col>
            <Popover
              content={
                <EmojiPicker
                  onEmojiClick={(emoji)=> {
                      form.setFieldValue("icon", emoji.emoji);
                      setEmojiPickerOpen(false);
                    }
                  }
                  lazyLoadEmojis
                  width={300}
                  height={350}
                />
              }
              trigger="click"
              open={emojiPickerOpen}
              onOpenChange={(open) => setEmojiPickerOpen(open)}
            >
              <SmileOutlined style={{ fontSize: 24, cursor: "pointer", marginLeft: 0, marginBottom: 0 }} />
            </Popover>
          </Col>

          <Col span={16}>
            <Form.Item
              name="name"
              label="Name"
              rules={[
                { required: true, message: "Please enter new name" },
                { max: 20, message: "Name cannot exceed 20 characters" },
              ]}
              style={{ marginLeft: 20, marginBottom: 0}}
            >
              <Input placeholder="Enter new category name" />
            </Form.Item>
          </Col>
        </Row>
      </Form>
    </Modal>
  );
}
