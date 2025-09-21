import React, { useState } from 'react';
import { Button, Layout, Row, Col } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import CategoryList from './CategoryList';
import CategoryModal from './CategoryModal';
import '../Subpage.css';


const Categories = () => {
  const [modalOpen, setModalOpen] = useState(false);
  const [editingCategory, setEditingCategory] = useState(null);


  // Mock predefined categories - later fetch from API
  const predefinedCategories = [
    { id: 1, name: 'Bills', icon: '💰', isPreset: true },
    { id: 2, name: 'Groceries', icon: '🛒', isPreset: true },
    { id: 3, name: 'Transport', icon: '🚗', isPreset: true },
  ];


  // Mock custom categories - later fetch from API
  const [customCategories, setCustomCategories] = useState([
    { id: 4, name: 'Entertainment', icon: '🎬', isPreset: false },
    { id: 5, name: 'Shopping', icon: '🛍️', isPreset: false },
  ]);


  const handleSave = (category) => {
    if (editingCategory) {
      setCustomCategories(prev =>
        prev.map(c => c.id === editingCategory.id ? {...category, id: c.id} : c)
      );
    } else {
      setCustomCategories(prev => [...prev, {...category, id: Date.now()}]);
    }
    setModalOpen(false);
    setEditingCategory(null);
  };


  const handleDelete = (categoryId) => {
    // TODO: Check if category is used in active budgets
    setCustomCategories(prev => prev.filter(c => c.id !== categoryId));
  };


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
