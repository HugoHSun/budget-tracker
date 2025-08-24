import { useState } from "react";
import { Button, Table } from "antd";
import AddExpenseModal from "./AddExpense";
import NavBar from '../../components/NavBar/NavBar.jsx'

export default function ExpenseManagement() {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [expenses, setExpenses] = useState([]);

  const handleAddExpense = (expense) => {
    setExpenses([...expenses, expense]);
  };

  return (
    <>
			<NavBar />
			<div style={{ padding: 20 }}>
				<h2>Expense Management</h2>
				<Button type="primary" onClick={() => setIsModalOpen(true)}>
					Add an Expense
				</Button>

				<AddExpenseModal
					open={isModalOpen}
					onClose={() => setIsModalOpen(false)}
					onAdd={handleAddExpense}
				/>

				<Table
					style={{ marginTop: 20 }}
					dataSource={expenses}
					columns={[
						{ title: "Amount", dataIndex: "amount", key: "amount" },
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
