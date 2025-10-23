import { Button, Row, Col, Spin, Popconfirm, message, Tooltip, Modal } from "antd";
import { PlusOutlined, EditOutlined, InboxOutlined, ReloadOutlined } from '@ant-design/icons';
import AddCategoryModal from "@/pages/DashboardPage/Settings/Categories/AddCategoryModal.jsx";
import EditCategoryModal from "@/pages/DashboardPage/Settings/Categories/EditCategoryModal.jsx";
import CategoryService from "@/api/CategoryService.js";
import '../Settings.css';
import { useState } from "react";
import {categoriesKey, useCategoriesQuery} from "@/queries/useCategoriesQuery.js";
import { budgetsKey} from "@/queries/useBudgetsQuery.js";
import { useQueryClient } from "@tanstack/react-query";

export default function CategoryManagement() {
  const { data: categories, isLoading, isError } = useCategoriesQuery(true);
  const userCustomCategories = categories?.filter(
    (cat) => !cat.preset
  )
  const userCategoriesActive = userCustomCategories?.filter(
    (cat) => cat.isActive
  );
  const userCategoriesDeactivated = userCustomCategories?.filter(
    (cat) => !cat.isActive
  );

  const [isCategoryModalOpen, setCategoryModalOpen] = useState(false);
  const [isEditCatModalOpen, setEditCatModalOpen] = useState(false);
  const queryClient = useQueryClient();

  if (isLoading) return <Spin tip="Loading categories..." />;
  if (isError) return <div>Error loading categories</div>;

  const handleDelete = async (categoryId) => {
    try {
      const inUse = await CategoryService.isCatInUse(categoryId);

      if (inUse) {
        Modal.confirm({
          title: "Category in Use",
          content: "This category is used in at least 1 budget this month. If you deactivate it, all budgets you set under this category will be hidden unless you reactivate this category. Do you still want to proceed?",
          onOk: async () => {
            await CategoryService.toggleActiveStatus(categoryId, false);
            message.success("Category deactivated successfully");
            // Refresh categories
            queryClient.invalidateQueries({ queryKey: categoriesKey });
            queryClient.invalidateQueries({queryKey: budgetsKey});
          },
        });
      } else {
        await CategoryService.toggleActiveStatus(categoryId, false);
        message.success("Category deactivated successfully");
        // Refresh categories
        queryClient.invalidateQueries({ queryKey: categoriesKey });
      }



    } catch (error) {
      console.error("Failed to delete category:", error);
      message.error("Failed to delete category");
    }
  };

  const handleReactivate = async (categoryId) => {
    try {
      await CategoryService.toggleActiveStatus(categoryId, true);
      message.success("Category reactivated successfully");

      // Refresh categories
      queryClient.invalidateQueries({ queryKey: categoriesKey });
      queryClient.invalidateQueries({queryKey: budgetsKey});
    } catch (error) {
      console.error("Failed to reactivate category: ", error);
      message.error("Failed to reactivate category");
    }
  }
  return (
    <div className="category-management-container">
      <Row>
        <Col>
          <h3 className="settings-session-heading">📑 My Categories
            <Tooltip title="Edit">
              <Button
                icon={<EditOutlined />}
                type="text"
                onClick={() => setEditCatModalOpen(true)}
                className="category-edit-button"
              />
            </Tooltip>
          </h3>
        </Col>
      </Row>
      <Row className="categories-wrapper">
        <Col>
          <h3 className="active-cat-text">❇️Active Categories: </h3>
        </Col>
        {/* List of user custom categories (actives) */}
        {userCategoriesActive && userCategoriesActive.length > 0 ? (userCategoriesActive.map((category) => (
            <Col key={category.id}>
              <div className="category-card">
                <span className="category-icon">{category.icon}</span>
                <span className="category-name">{category.name}</span>
                <Popconfirm
                  title="Archive This Category"
                  description="Are you sure you want to deactivate this category?"
                  okText="Yes"
                  cancelText="No"
                  onConfirm={() => handleDelete(category.id)}
                >
                  <Tooltip title="Deactivate">
                    <InboxOutlined
                      className="category-deactivate"
                    />
                  </Tooltip>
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

      <Row className="categories-wrapper">
        {/* List of deactivated categories */}
        <Col>
          <h3 className="archived-cat-text">📙Archived Categories:</h3>
        </Col>
        {/* List of user custom categories (archives) */}
        {userCategoriesDeactivated && userCategoriesDeactivated.length > 0 ? (userCategoriesDeactivated.map((category) => (
          <Col key={category.id}>
            <div className="category-card">
              <span className="category-icon">{category.icon}</span>
              <span className="category-name">{category.name}</span>
              <Popconfirm
                title="Reactivate Category"
                description="Are you sure you want to reactivate this category?"
                okText="Yes"
                cancelText="No"
                onConfirm={() => handleReactivate(category.id)}
              >
                <Tooltip title="Reactivate">
                  <ReloadOutlined
                    className="category-deactivate"
                  />
                </Tooltip>
              </Popconfirm>
            </div>
          </Col>
        ))) : (
          <div className="no-cat-text">
            <p>No archived categories.</p>
          </div>
        )}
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
        categories={userCustomCategories}
      />

    </div>
  )
}
