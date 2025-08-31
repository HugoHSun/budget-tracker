import { useState } from "react";
import { Button, Table, Row, Col } from "antd";
import AddExpenseModal from "./AddExpense";
import { PlusOutlined } from '@ant-design/icons';

export default function ExpenseManagement() {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [expenses, setExpenses] = useState([]);

  const handleAddExpense = (expense) => {
    setExpenses([...expenses, expense]);
  };

  return (
    <>
			<div>
				<Row justify="space-between" align="middle" style={{ marginBottom: 50 }}>
					<Col>
						<h2 style={{ margin: 0 }}>💸 Expense Management </h2>
					</Col>
					<Col>
						<button onClick={() => setIsModalOpen(true)} style={{ color: 'blue', background: 'white'}}><PlusOutlined/> Add Expense </button>
					</Col>
				</Row>

				<AddExpenseModal
					open={isModalOpen}
					onClose={() => setIsModalOpen(false)}
					onAdd={handleAddExpense}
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
					]}
					rowKey={(record, index) => index}
				/>
			</div>
    </>
			
  );
}
