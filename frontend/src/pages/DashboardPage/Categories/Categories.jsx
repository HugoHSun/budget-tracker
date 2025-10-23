import React, { useState } from 'react';
import { Button, Layout, Row, Col, message, Spin } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import CategoryList from './CategoryList';
import CategoryModal from './CategoryModal';
import CategoryService from '@/api/CategoryService';
import { useCategoriesQuery, categoriesKey } from '@/queries/useCategoriesQuery';
import '../Subpage.css';


const Categories = () => {
  const [modalOpen, setModalOpen] = useState(false);
  const [editingCategory, setEditingCategory] = useState(null);
  const queryClient = useQueryClient();

  // Fetch categories from backend
  const { data: categories = [], isLoading, error } = useCategoriesQuery();

  // Create category mutation
  const createMutation = useMutation({
    mutationFn: (categoryData) => CategoryService.create(categoryData),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: categoriesKey });
      message.success('Category created successfully');
      setModalOpen(false);
      setEditingCategory(null);
    },
    onError: (error) => {
      message.error(`Failed to create category: ${error.message}`);
    },
  });

  // Delete category mutation
  const deleteMutation = useMutation({
    mutationFn: (categoryId) => CategoryService.remove(categoryId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: categoriesKey });
      message.success('Category deleted successfully');
    },
    onError: (error) => {
      message.error(`Failed to delete category: ${error.message}`);
    },
  });

  // Separate predefined and custom categories
  const predefinedCategories = categories.filter(c => c.preset) || [];
  const customCategories = categories.filter(c => !c.preset) || [];

  const handleSave = (category) => {
    // Note: Backend doesn't support editing, only create/reactivate
    // If editingCategory exists, we're essentially creating with the same name (reactivating)
    createMutation.mutate({
      name: category.name,
      icon: category.icon,
    });
  };

  const handleDelete = (categoryId) => {
    deleteMutation.mutate(categoryId);
  };

  if (isLoading) {
    return (
      <Layout className="subpageLayout" style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '400px' }}>
        <Spin size="large" tip="Loading categories..." />
      </Layout>
    );
  }

  if (error) {
    return (
      <Layout className="subpageLayout">
        <div style={{ color: 'red', textAlign: 'center' }}>
          Error loading categories: {error.message}
        </div>
      </Layout>
    );
  }


  return (
    <Layout className="subpageLayout">
      <Row justify="space-between" align="middle" style={{ marginBottom: 50 }}>
        <Col>
          <h2 style={{ margin: 0 }}>📑 Categories</h2>
        </Col>
        <Col>
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => {
              setEditingCategory(null);
              setModalOpen(true);
            }}
          >
            Add Category
          </Button>
        </Col>
      </Row>


      <CategoryList
        predefinedCategories={predefinedCategories}
        customCategories={customCategories}
        onEdit={category => {
          setEditingCategory(category);
          setModalOpen(true);
        }}
        onDelete={handleDelete}
      />


      {modalOpen && (
        <CategoryModal
          category={editingCategory}
          onCancel={() => {
            setModalOpen(false);
            setEditingCategory(null);
          }}
          onSave={handleSave}
        />
      )}
    </Layout>
  );
};


export default Categories;
