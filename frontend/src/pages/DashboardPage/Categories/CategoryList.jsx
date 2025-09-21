import React from 'react';
import { List, Card, Button, Popconfirm, Typography, Space, Tag } from 'antd';
import { EditOutlined, DeleteOutlined } from '@ant-design/icons';


const { Title } = Typography;


const CategoryList = ({
                        predefinedCategories,
                        customCategories,
                        onEdit,
                        onDelete
                      }) => {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Predefined Categories */}
      <section>
        <Title level={4}>Predefined Categories</Title>
        <List
          grid={{ gutter: 16, column: 3 }}
          dataSource={predefinedCategories}
          renderItem={category => (
            <List.Item>
              <Card>
                <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <span style={{ fontSize: '24px' }}>{category.icon}</span>
                  <span>{category.name}</span>
                  <Tag color="blue">Preset</Tag>
                </div>
              </Card>
            </List.Item>
          )}
        />
      </section>


      {/* Custom Categories */}
      <section>
        <Title level={4}>Custom Categories</Title>
        <List
          grid={{ gutter: 16, column: 3 }}
          dataSource={customCategories}
          renderItem={category => (
            <List.Item>
              <Card
                actions={[
                  <Button
                    type="text"
                    icon={<EditOutlined />}
                    onClick={() => onEdit(category)}
                  />,
                  <Popconfirm
                    title="Delete this category?"
                    description="This won't affect existing transactions and budgets"
                    onConfirm={() => onDelete(category.id)}
                    okText="Yes"
                    cancelText="No"
                  >
                    <Button
                      type="text"
                      danger
                      icon={<DeleteOutlined />}
                    />
                  </Popconfirm>
                ]}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <span style={{ fontSize: '24px' }}>{category.icon}</span>
                  <span>{category.name}</span>
                </div>
              </Card>
            </List.Item>
          )}
        />
      </section>
    </div>
  );
};


export default CategoryList;
