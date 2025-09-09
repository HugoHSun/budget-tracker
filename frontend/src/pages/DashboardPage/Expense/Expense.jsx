import React, { useState } from "react";
import { Button, Form, Table, Row, Col, Space, Popconfirm, message, Layout } from "antd";
import { RiDeleteBin2Line, RiEdit2Line } from "react-icons/ri";
import AddExpenseModal from "./AddExpense";
import { PlusOutlined } from '@ant-design/icons';

import '../Subpage.css';

export default function ExpenseManagement() {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [expenses, setExpenses] = useState([]);
	const [expenseToEdit, setEditingExpense] = useState(null);

	// add/edit handler
  const handleAddExpense = (expense) => {
		// if editing:
		if (expenseToEdit !== null) {
			//update existing expense:
			const updatedExpenses = expenses.map((exp, index) =>
        index === expenseToEdit ? expense : exp
      );
			setExpenses(updatedExpenses);
			setEditingExpense(null);
			message.success("Expense updated!");
		} else {
			setExpenses([...expenses, expense]);
			message.success("Expense added successfully");
		} 
  };

	// delete handler
	const handleDelete = (index) => {
    setExpenses((prev) => prev.filter((_, i) => i !== index));
		message.info("Expense deleted");

  };

  return (
    <>
			<Layout className="subpageLayout">
				<Row justify="space-between" align="middle" style={{ marginBottom: 50 }}>
					<Col>
						<h2 style={{ margin: 0 }}>💸 Expense Management </h2>
					</Col>
					<Col>
						<button 
							onClick={() => {
								setEditingExpense(null);
								setIsModalOpen(true);
							}} 
							style={{ color: 'blue', background: 'white'}}
						>
							<PlusOutlined/> Add Expense 
						</button>
					</Col>
				</Row>

				<AddExpenseModal
					open={isModalOpen}
					onClose={() => setIsModalOpen(false)}
					onAdd={handleAddExpense}
					initialValues={expenseToEdit !== null ? expenses[expenseToEdit] : null}
				/>

				<Table
					style={{ marginTop: 20 }}
					dataSource={expenses}
					columns={[
						{ 
							title: "Amount",
							dataIndex: "amount",
							key: "amount",
							render: (value) => `$${value}`
						},
						{ title: "Category", dataIndex: "category", key: "category" },
						{ title: "Date", dataIndex: "date", key: "date" },
						{ title: "Notes", dataIndex: "notes", key: "notes" },
						{ title: '',
							key: 'action',
							render: (_, __, index) => (
								<Space size="middle">
									<Button type="link" icon={<RiEdit2Line size='2em'/>}
										onClick={() => {
											setEditingExpense(index);
											setIsModalOpen(true);
										}}
									/>
									<Popconfirm
                    title="Are you sure to delete this expense?"
                    onConfirm={() => handleDelete(index)}
                    okText="Yes"
                    cancelText="No"
                  >
                    <Button
                      type="link"
                      danger
                      icon={<RiDeleteBin2Line size="1.5em" />}
                    />
                  </Popconfirm>
								</Space>
							),
						}
					]}
					rowKey={(record, index) => index}
				/>
			</Layout>
    </>
			
  );
}
