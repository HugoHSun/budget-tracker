import React, { useState, useEffect } from "react";
import { Button, Col, DatePicker, Row, Layout, message } from "antd";
import {PlusOutlined, LeftOutlined, RightOutlined} from "@ant-design/icons";
import dayjs, {Dayjs} from 'dayjs'; 
import type { MonthlyBudgetRes, CreateOrUpdateBudgetReq, Budget } from "@/api/types"; 
import { useBudgetsQuery } from "@/queries/useBudgetsQuery";
import BudgetsService from "@/api/BudgetsService";
import BudgetList from "./BudgetList";
import BudgetModal from "./BudgetModal";
import { BudgetSpentComparisonChart } from "./BudgetSpentComparisonChart";

import '../Subpage.css';
import './Budgets.css';
import axios from "axios";

export default function BudgetPage() {
  const { data: monthlyBudgets = [] } = useBudgetsQuery();

  // Initiate state with current month
  const [currentYearMonth, setCurrentYearMonth] = useState(dayjs().format('YYYY-MM'));
  const [monthlyBudget, setMonthlyBudget] = useState<MonthlyBudgetRes>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<{ yearMonth: string; id: number; budget?: Budget } | null>(null);

  function handleOnEdit(yearMonth, id, budget: Budget) {
    setEditing({ yearMonth, id, budget }); 
    setModalOpen(true);
  }

  useEffect(() => {
    if (monthlyBudgets.length > 0 ) {
      setMonthlyBudget(monthlyBudgets.find(b => b.yearMonth === currentYearMonth) || null);
    }
  }, [monthlyBudgets, currentYearMonth]);


  const handleMonthChange = (newDate: Dayjs) => {
    if (!newDate) return;
    setCurrentYearMonth( newDate.format('YYYY-MM'));
  };

  // handlers for previous/next month buttons
  const handlePreviousMonth = () => {
    handleMonthChange(dayjs(currentYearMonth).subtract(1, 'month'));
  };

  const handleNextMonth = () => {
    handleMonthChange(dayjs(currentYearMonth).add(1, 'month'));
  };

  // handler for direct DatePicker change
  const handleDatePickerChange = (date) => {
    if (date) {
      handleMonthChange(date);
    }
    // if user cancels picker, date will be null -> ignore change to keep current state
  }

  async function handleOnSave(create: boolean, id: number, budgetReq: CreateOrUpdateBudgetReq) {
    try {
      console.log("REQUEST PAYLOAD", budgetReq);
      if (create) {
        await BudgetsService.create(budgetReq);
        message.success("Budget created successfully!");
      } else {
        await BudgetsService.update(id, budgetReq);
        message.success("Budget updated successfully");
      }
      setModalOpen(false); 
    } catch (err) {
      let userMessage = "An unexpected error occurred.";
      if (axios.isAxiosError(err)) {
        const backendMsg = err.response?.data?.message ?? "";

        if (backendMsg.includes("Category budget sum")) {
          userMessage = "Category budgets cannot exceed your total budget.";
        } else if (backendMsg.includes("New total budget amount")) {
          userMessage = "Total budget must be at least the sum of all category budgets.";
        } else if (err.response?.status === 400) {
          userMessage = "Invalid request — please check your input.";
        }
      }
      message.error(userMessage);
      console.error("Failed to save budget: ", err);
    }
  }
  
  return (
    <Layout className="subpageLayout">
      <Row justify="space-between" align="middle" className="budgets-header">
        <Col>
          <h2 style={{ margin: 0 }}>💰 Budgets</h2>
        </Col>
        <Col>
          <button onClick={() => { setEditing(null); setModalOpen(true); }} className="add-budget-btn">
            <PlusOutlined/> Add Budget
          </button>
        </Col>
      </Row>
      <Row className="filter-row" justify="end" align="middle">
        <Button type="text" onClick={handlePreviousMonth} size="middle" icon={<LeftOutlined/>}/>
        {/* The DatePicker component */}
        <DatePicker
          className="filter-date-picker"
          picker="month"
          // Set the value from the state, converting 'YYYY-MM' string back to a dayjs object
          value={dayjs(currentYearMonth)}
          format="MMM YYYY" 
          onChange={handleDatePickerChange}
          inputReadOnly // Prevent manual text input
          size="middle"
          style={{ 
            border: '1px solid #d9d9d9',
            borderRadius: 6,
            width: 120,
            margin: '0 8px', // Spacing
          }}
        />
        <Button type="text" onClick={handleNextMonth} size="middle" icon={<RightOutlined/>}/>
      </Row>

      {monthlyBudget ? 
        <>
          <Row gutter={12}>
            <Col span={12}>
              <BudgetSpentComparisonChart monthlyBudget={monthlyBudget} />
            </Col>
            <Col span={12}>
              <BudgetList
                monthlyBudget={monthlyBudget}
                onEdit={handleOnEdit}
                onDelete={(id) => { BudgetsService.delete(id); }}
              />
            </Col>
          </Row>
        </> 
        : 'No budget set for this month'}

      {modalOpen && (
        <BudgetModal
          initial={editing ?? undefined}
          onCancel={() => setModalOpen(false)}
          onSave={handleOnSave}
        />
      )}
    </Layout>
  );
}
