import React, { useState, useEffect } from "react";
import { Button, Table, Row, Col, Space, Popconfirm, message, Layout } from "antd";
import { RiDeleteBin2Line, RiEdit2Line } from "react-icons/ri";
import AddExpenseModal from "./AddExpense";
import { PlusOutlined } from '@ant-design/icons';
import TransactionService from '@/api/TransactionService'

import '../Subpage.css';
import {useQueryClient} from "@tanstack/react-query";
import {useCategoriesQuery} from "@/queries/useCategoriesQuery";
import { useTransactionsQuery } from "@/queries/useTransactionsQuery";

export default function ExpenseManagement() {
  const [isModalOpen, setIsModalOpen] = useState(false);
	const [expenseToEdit, setEditingExpense] = useState(null);
  const { data: categories } = useCategoriesQuery(true);
  const activeCategories = categories?.filter(
    (cat) => cat.isActive
  );
	const { data: expenses } = useTransactionsQuery();

	// add/edit handler
  const handleAddExpense = (expense) => {
		// if editing:
		if (expenseToEdit !== null) {
			setEditingExpense(null);
			message.success("Expense updated!");
		} else {
			message.success("Expense added successfully");
		}
  };

	// delete handler
	const handleDelete = async(index) => {
    try {
      await TransactionService.delete(index.id);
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
          categories={activeCategories}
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
						{ title: "Category", dataIndex: "category", key: "category", render: (c) => (
                <span style={{ display: "flex", alignItems: "center", gap: 8 }}>
                  <span style={{ fontSize: 18 }}>{c.icon}</span>
                  <span>{c.name}</span>
                </span>),
            },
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
