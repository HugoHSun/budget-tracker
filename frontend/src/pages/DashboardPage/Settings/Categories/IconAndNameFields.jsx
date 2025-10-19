import {Col, Form, Input, Popover, Row} from "antd";
import EmojiPicker from "emoji-picker-react";
import {SmileOutlined} from "@ant-design/icons";
import {useState} from "react";

export default function IconAndNameFields({form}) {
  const [emojiPickerOpen, setEmojiPickerOpen] = useState(false);
  const handleIconSelect = (icon) => {
    form.setFieldValue("icon", icon);
    setEmojiPickerOpen(false);
  }
  return (
  <Row gutter={16} align="bottom">
    <Col span={6} >
      <Form.Item
        name="icon"
        label="Icon"
        rules={[{ required: true, message: "Please choose an icon" }]}
        style={{ marginBottom: 0 }}
      >
        <Input placeholder="icon" readOnly />
      </Form.Item>
    </Col>

    <Col>
      <Popover
        content={
          <EmojiPicker
            onEmojiClick={(emoji)=>handleIconSelect(emoji.emoji)}
            lazyLoadEmojis
            width={300}
            height={350}
          />
        }
        trigger="click"
        open={emojiPickerOpen}
        onOpenChange={(open) => setEmojiPickerOpen(open)} // toggle when clicked
      >
        <SmileOutlined style={{ fontSize: 24, cursor: "pointer", marginLeft: 0 }} />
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
        <Input placeholder="Enter category name" />
      </Form.Item>
    </Col>
  </Row>
  )
}
