import { Modal, Form, Input, DatePicker, Select, InputNumber, Button } from "antd";
import dayjs from "dayjs";
import { useEffect } from "react";

export default function AddExpenseModal({ open, onClose, onAdd, initialValues }) {
  const [form] = Form.useForm();
   useEffect(() => {
    if (open) {
      if (initialValues) {
        form.setFieldsValue({
          ...initialValues,
          date: initialValues.date ? dayjs(initialValues.date) : dayjs(),
        })
      } else {
        form.resetFields();
      }
    }
   })

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      console.log("✅ Form Values:", values);

      // Add the new expense:
      onAdd({
        ...values,
        date: values.date.format("YYYY-MM-DD"),
      });

      form.resetFields();
      onClose();

    } catch (err) {
      console.log("❌ Validation Failed:", err);
    }
  };

  // no future date
  const disableFutureDates = (current) => {
    return current && current > dayjs().endOf("day");
  };

  return (
    <Modal title={initialValues ? "Edit Expense" : "Add Expense"} open={open} onOk={handleOk} onCancel={onClose}>
      <Form form={form} layout="vertical">
        <Form.Item
          name="amount"
          label="Amount"
          rules={[
            { required: true, message: "" },
            {
              validator: (_, value) => {
                if (value === undefined || value === null || value === "") {
                  return Promise.reject("Please input the amount!");
                }
                if (isNaN(value)) {
                  return Promise.reject("Amount must be a number!");
                }
                if (value <= 0) {
                  return Promise.reject("Amount must be greater than 0!");
                }
                return Promise.resolve();
              },
            },

          ]}
        >
          <Input style={{ width: "100%" }} min={0} />
        </Form.Item>

        <Form.Item
          name="category"
          label="Category"
          rules={[{ required: true, message: "Please select a category!" }]}
        >
          {/* TODO: retrieve the Category list for current user id */}
          <Select>
            <Select.Option value="Groceries">Groceries</Select.Option>
            <Select.Option value="Transport">Transport</Select.Option>
            <Select.Option value="Entertainment">Entertainment</Select.Option>
          </Select>
        </Form.Item>

        <Form.Item
          name="date"
          label="Date"
          rules={[{ required: true, message: "Please pick a date!" }]}
        >
          <DatePicker
            style={{ width: "100%" }}
            disabledDate={disableFutureDates}
          />
        </Form.Item>

        <Form.Item name="notes" label="Notes">
          <Input.TextArea />
        </Form.Item>
      </Form>
    </Modal>
  );
}