import React, { useState, useEffect } from "react";
import { Button, Form, Table, Row, Col, Space, Popconfirm, message, Layout } from "antd";
import { RiDeleteBin2Line, RiEdit2Line } from "react-icons/ri";
import AddExpenseModal from "./AddExpense";
import { PlusOutlined } from '@ant-design/icons';
import TransactionService from '@/api/TransactionService.ts'
import CategoryService from "@/api/CategoryService.js";

import '../Subpage.css';

export default function ExpenseManagement() {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [expenses, setExpenses] = useState([]);
	const [expenseToEdit, setEditingExpense] = useState(null);
  const [categories, setCategories] = useState([]);

  const fetchCategories = async() => {
    try {
      const res = await CategoryService.getAllByUser(null);
      setCategories(res.data);
    } catch(err) {
      console.error("Failed to fetch categories:", err);
    }
  }

	let userId = 4;
	//TO TEST: manually create a user in the database, and replace userID 

	const fetchTransactions = async() => {
		try {
			const res = await TransactionService.getAll(userId);
			setExpenses(res.data);
		} catch (error) {
			console.error("Failed to fetch transactions for Expense page:", error);
		}
	}


  //Fetch the categories and transactions
	useEffect(() => {
    fetchCategories();
		fetchTransactions();
	}, []);

	// add/edit handler
  const handleAddExpense = (expense) => {
		// if editing:
		if (expenseToEdit !== null) {
			//update existing expense:
			const updatedExpenses = expenses.map((exp) =>
        exp.id === expenseToEdit.id ? expense : exp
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
	const handleDelete = async(index) => {
    try {
      //use mock user for now
      await TransactionService.delete(userId, index.id);
      setExpenses((prev) => prev.filter((exp) => exp.id !== index.id));
      message.info("Expense deleted");
    } catch (err){
      console.error("Error deleting expense: ", index.id);
      console.error(err.message);
    }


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
          categories={categories}
					initialValues={expenseToEdit}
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
						{ title: "Category", dataIndex: "category", key: "category", render: (c) => c.name },
						{ title: "Date", dataIndex: "date", key: "date" },
						{ title: "Notes", dataIndex: "note", key: "note" },
						{ title: '',
							key: 'action',
							render: (record) => (
								<Space size="middle">
									<Button type="link" icon={<RiEdit2Line size='2em'/>}
										onClick={() => {
                      console.log(record);
											setEditingExpense(record);
                      console.log(expenseToEdit);
											setIsModalOpen(true);
										}}
									/>
									<Popconfirm
                    title="Are you sure to delete this expense?"
                    onConfirm={() => handleDelete(record)}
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
					rowKey={(record) => record.id}
				/>
			</Layout>
    </>

  );
}
