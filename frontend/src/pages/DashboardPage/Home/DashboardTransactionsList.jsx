import { List, Pagination } from "antd";
import { formatDate } from "@/utils/dateFormat";

import "./TransactionsList.css";
import { useState } from "react";

export const TransactionsList = ({transactions, categories}) => {
  const [currentPage, setCurrentPage] = useState(1);
  const pageSize = 5;

  const handlePageChange = (page) => {
    setCurrentPage(page);
  }

  const startIndex = (currentPage - 1) * pageSize;
  const endIndex = startIndex + pageSize;
  const paginatedData = transactions.slice(startIndex, endIndex);

  return (
    <List
      itemLayout="horizontal"
      dataSource={paginatedData}
      pagination={{
        current: currentPage,
        pageSize: pageSize,
        total: transactions.length,
        onChange: handlePageChange,
      }}
      renderItem={(expense) => {
        const category = categories.find(
          (c) => c.category_id === expense.category_id
        );
        return (
          <List.Item
            className="transaction-item"
          >
            {/* Left side */}
            <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
              <div style={{ fontSize: 24 }}>{category?.icon}</div>
              <div>
                <p className="transaction-category">{category?.category}</p>
                <p className="transaction-date">{formatDate(expense.date)}</p>
              </div>
            </div>

            {/* Right side */}
            <div style={{ textAlign: "right" }}>
              <p className="transaction-amount">
                -${expense.amount.toFixed(2)}
              </p>
            </div>
          </List.Item>
        );
      }}
    />
  )
}