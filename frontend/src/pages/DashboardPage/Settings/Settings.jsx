import { Button, Row, Col, Layout, Spin, Popconfirm, message } from "antd";
import { PlusOutlined, EditOutlined, CloseOutlined } from '@ant-design/icons';
import './Settings.css';
import { useState } from "react";
import {categoriesKey, useCategoriesQuery} from "@/queries/useCategoriesQuery.js";
import { useQueryClient } from "@tanstack/react-query";
import AddCategoryModal from "@/pages/DashboardPage/Settings/Categories/AddCategoryModal.jsx";
import CategoryService from "@/api/CategoryService.js";
import EditCategoryModal from "@/pages/DashboardPage/Settings/Categories/EditCategoryModal.jsx";
import CategoryManagement from "@/pages/DashboardPage/Settings/Categories/CategoryManagement.jsx";

export default function Settings() {
  return (
    <>
      <Layout className="subpageLayout">
        <Row justify="space-between" align="middle">
          <Col>
            <h2 style={{ margin: 0}}>⚙️ Settings</h2>
          </Col>
        </Row>

        { /* Category Management */ }
        <CategoryManagement />

      </Layout>
    </>
  )
}
