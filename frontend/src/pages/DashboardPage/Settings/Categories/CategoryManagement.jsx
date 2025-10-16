import { Button, Row, Col, Layout, Spin, Popconfirm, message } from "antd";
import { PlusOutlined, EditOutlined, CloseOutlined } from '@ant-design/icons';
import AddCategoryModal from "@/pages/DashboardPage/Settings/Categories/AddCategoryModal.jsx";
import EditCategoryModal from "@/pages/DashboardPage/Settings/Categories/EditCategoryModal.jsx";
import CategoryService from "@/api/CategoryService.js";
import '../Settings.css';
import { useState } from "react";
import {categoriesKey, useCategoriesQuery} from "@/queries/useCategoriesQuery.js";
import { useQueryClient } from "@tanstack/react-query";

export default function CategoryManagement() {
  const { data: categories, isLoading, isError } = useCategoriesQuery(false);
  const userCategories = categories?.filter(
    (cat) => !cat.preset
  );

  const [isCategoryModalOpen, setCategoryModalOpen] = useState(false);
  const [isEditCatModalOpen, setEditCatModalOpen] = useState(false);
  const queryClient = useQueryClient();

  if (isLoading) return <Spin tip="Loading categories..." />;
  if (isError) return <div>Error loading categories</div>;

  const handleDelete = async (categoryId) => {
    try {
      await CategoryService.remove(categoryId);
      message.success("Category deleted successfully");

      // Refresh categories
      queryClient.invalidateQueries({ queryKey: categoriesKey });
    } catch (error) {
      console.error("Failed to delete category:", error);
      message.error("Failed to delete category");
    }
  };
  return (
    <div className="category-management-container">
      <Row>
        <Col>
          <h3 className="settings-session-heading">📑 My Categories
            <Button
              icon={<EditOutlined />}
              type="text"
              onClick={() => setEditCatModalOpen(true)}
              className="category-edit-button"
            />

          </h3>
        </Col>
      </Row>
      <Row>

        {/* List of user custom categories */}
        {userCategories && userCategories.length > 0 ? (userCategories.map((category) => (
          <Col key={category.id}>
            <div className="category-card">
              <span className="category-icon">{category.icon}</span>
              <span className="category-name">{category.name}</span>
              <Popconfirm
                title="Delete Category"
                description="Are you sure you want to delete this category?"
                okText="Yes"
                cancelText="No"
                onConfirm={() => handleDelete(category.id)}
              >
                <CloseOutlined
                  className="category-delete"
                />
              </Popconfirm>

            </div>
          </Col>
        ))) : (
          <div className="no-cat-text">
            <p>No custom categories yet.</p>
          </div>
        )}

        {/* Add new category */}
        <Col>
          <Button
            icon={<PlusOutlined />}
            type="text"
            className="plus-button"
            onClick={() => setCategoryModalOpen(true)}
          />
        </Col>
      </Row>

      {/* Add Cat Modal */}
      <AddCategoryModal
        open={isCategoryModalOpen}
        onClose={() => setCategoryModalOpen(false)}
      />

      {/* Edit Cat Modal */}
      <EditCategoryModal
        open={isEditCatModalOpen}
        onClose={() => setEditCatModalOpen(false)}
        categories={userCategories}
      />

    </div>
  )
}
