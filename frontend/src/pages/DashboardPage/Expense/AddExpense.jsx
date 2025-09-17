import { Modal, Form, Input, DatePicker, Select, InputNumber, Button } from "antd";
import dayjs from "dayjs";
import { useEffect } from "react";
import TransactionService from '../../../api/TransactionService.ts'

export default function AddExpenseModal({ open, onClose, onAdd, categories, initialValues }) {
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
      const payload = {
        categoryId: values.category,
        date: values.date?.format("YYYY-MM-DD"),
        amount: values.amount,
        note: values.note,
      }
      console.log("✅ Form Values:", payload);

      //NOTE: i manually created a user in the database, ID = 3.
      const res = await TransactionService.create(3, payload);

      // Add the new expense:
      onAdd(res.data);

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
            {categories.map((c) => (
              <Select.Option key={c.id} value={c.id}>
                {c.name}
              </Select.Option>
            ))}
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

        <Form.Item name="note" label="Notes">
          <Input.TextArea />
        </Form.Item>
      </Form>
    </Modal>
  );
}
