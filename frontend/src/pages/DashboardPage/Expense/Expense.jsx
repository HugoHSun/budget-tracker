import React, {useState, useEffect, useMemo} from "react";
import { Button, Table, Row, Col, Space, Popconfirm, message, Layout, Input, Select, DatePicker, InputNumber } from "antd";
import { RiDeleteBin2Line, RiEdit2Line } from "react-icons/ri";
import AddExpenseModal from "./AddExpense";
import { PlusOutlined, SearchOutlined } from '@ant-design/icons';
import TransactionService from '@/api/TransactionService';
import dayjs from "dayjs";

import '../Subpage.css';
import {useCategoriesQuery} from "@/queries/useCategoriesQuery";
import { useTransactionsQuery } from "@/queries/useTransactionsQuery";

const { RangePicker } = DatePicker;

export default function ExpenseManagement() {
  const [isModalOpen, setIsModalOpen] = useState(false);
	const [expenseToEdit, setEditingExpense] = useState(null);
  const { data: categories} = useCategoriesQuery(true);

  // Active categories
  const activeCategories = categories?.filter(
    (cat) => cat.isActive
  );

  //Expense List:
	const { data: expenses } = useTransactionsQuery();

  const sortedExpenses = [...(expenses || [])].sort(
    (a, b) => new Date(b.date).getTime() - new Date(a.date).getTime()
  );

  // Search/Filter/Sort states
  const [searchText, setSearchText] = useState("");
  const [categoryFilter, setCategoryFilter] = useState(null);
  const [dateRange, setDateRange] = useState([]);
  const [amountRange, setAmountRange] = useState([null, null]);
  const [sortedInfo, setSortedInfo] = useState({});

	// add/edit handler
  const handleAddExpense = () => {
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

  // sort handler:
  const handleSortChange = (pagination, filter, sorter) => {
    setSortedInfo(sorter);
  }

  // combined filtering logic:
  const filteredExpense = useMemo(() => {
    if (!expenses) return null;
    return sortedExpenses
      .filter((exp) => {
        const matchesSearch =
          exp.note?.toLowerCase().includes(searchText.toLowerCase()) ||
          exp.category?.name?.toLowerCase().includes(searchText.toLowerCase());

        const matchesCategory = categoryFilter
          ? exp.category?.id === categoryFilter
          : true;

        const matchesDate =
          dateRange.length === 2
            ? dayjs(exp.date).isAfter(dateRange[0] - 1, "day") &&
            dayjs(exp.date).isBefore(dateRange[1] + 1, "day")
            : true;

        const matchesAmount =
          (amountRange[0] === null || exp.amount >= amountRange[0]) &&
          (amountRange[1] === null || exp.amount <= amountRange[1])

        return matchesSearch && matchesCategory && matchesDate && matchesAmount;
      })
      .sort((a, b) => {
        if (!sortedInfo.order) return 0;
        const order = sortedInfo.order === "ascend" ? 1 : -1;
        if (sortedInfo.columnKey === "amount") return (a.amount - b.amount) * order;
        if (sortedInfo.columnKey === "date")
          return (
            (dayjs(a.date).isAfter(dayjs(b.date)) ? 1 : -1) * order
          );
        return 0;
      });
  },  [expenses, searchText, categoryFilter, dateRange, amountRange, sortedInfo]);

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

        {/* --- Filters --- */}
        <Row gutter={16} style={{ marginBottom: 16 }}>
          <Col span={6}>
            <Input
              prefix={<SearchOutlined />}
              placeholder="Search by note or category..."
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
            />
          </Col>
          <Col span={4}>
            <Select
              allowClear
              placeholder="Filter by Category"
              value={categoryFilter}
              onChange={(value) => setCategoryFilter(value)}
              style={{ width: "100%" }}
            >
              {(categories ?? []).map((cat) => (
                <Select.Option key={cat.id} value={cat.id}>
                  {cat.icon} {cat.name}
                </Select.Option>
              ))}
            </Select>
          </Col>
          <Col span={6}>
            <RangePicker
              style={{ width: "100%" }}
              value={dateRange}
              onChange={(range) => setDateRange(range || [])}
            />
          </Col>
          <Col span={8}>
            <Space>
              <InputNumber
                placeholder="Min Amount"
                value={amountRange[0]}
                onChange={(val) => setAmountRange([val, amountRange[1]])}
              />
              <InputNumber
                placeholder="Max Amount"
                value={amountRange[1]}
                onChange={(val) => setAmountRange([amountRange[0], val])}
              />
            </Space>
          </Col>
        </Row>

        {/* --- Table --- */}
				<Table
					style={{ marginTop: 20 }}
					dataSource={filteredExpense}
          onChange={handleSortChange}
					columns={[
						{
							title: "Amount",
							dataIndex: "amount",
							key: "amount",
              sorter: true,
              sortOrder: sortedInfo.columnKey === "amount" ? sortedInfo.order : null,
							render: (value) => `$${value}`
						},
						{
              title: "Category",
              dataIndex: "category",
              key: "category",
              render: (c) => (
                <span style={{ display: "flex", alignItems: "center", gap: 8 }}>
                  <span style={{ fontSize: 18 }}>{c.icon}</span>
                  <span>{c.name}</span>
                </span>),
            },
						{ title: "Date",
              dataIndex: "date",
              key: "date",
              sorter: true,
              sortOrder: sortedInfo.columnKey === "date" ? sortedInfo.order : null,
            },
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
