import React, { useState, useMemo } from 'react';
import { Button, Badge, Typography, Divider } from 'antd';
import { BellOutlined, DeleteOutlined, ExclamationCircleFilled, GiftFilled, SunFilled } from '@ant-design/icons';
import { Popover } from 'antd';
import {useQuery} from "@tanstack/react-query";
import {api} from "@/api/http";

const groupNotifications = (notifications: any[]) => {
  const now = new Date();
  const thisWeek: any[] = [];
  const lastWeek: any[] = [];
  const others: Record<string, any[]> = {};

  notifications.forEach((n) => {
    const date = n.dateObj;
    const diffDays = Math.floor((now.getTime() - date.getTime()) / (1000 * 60 * 60 * 24));
    if (diffDays < 7) {
      thisWeek.push(n);
    } else if (diffDays < 14) {
      lastWeek.push(n);
    } else {
      const dateStr = date.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
      if (!others[dateStr]) others[dateStr] = [];
      others[dateStr].push(n);
    }
  });
  return { thisWeek, lastWeek, others };
};

const Notifications = () => {
  const [visible, setVisible] = useState(false);
  const [notifications, setNotifications] = useState([
    { id: 1, title: 'Budget Alert!', description: 'You have exceeded your budget for entertainment ($100) this month by $20.', dateObj: new Date('2025-10-13'), icon: <ExclamationCircleFilled style={{ color: '#faad14', fontSize: 20 }} /> },
    { id: 2, title: 'Budget Alert!', description: 'You have spent 25% of your budget for food this month ($100), with $75 remaining.', dateObj: new Date('2025-10-12'), icon: <ExclamationCircleFilled style={{ color: '#faad14', fontSize: 20 }} /> },
    { id: 3, title: 'Congrats!', description: 'You have achieved your saving goal for New Laptop!', dateObj: new Date('2025-10-07'), icon: <GiftFilled style={{ color: '#52c41a', fontSize: 20 }} /> },
    { id: 4, title: 'Milestone achieved!', description: 'You have reached 25% of your saving goal for Vacation!', dateObj: new Date('2025-08-30'), icon: <SunFilled style={{ color: '#faad14', fontSize: 20 }} /> },
  ]);

  const { data } = useQuery({
    queryKey: ["alerts"],
    queryFn: () => api.get("/goals/alerts").then(res => res.data),
  });

  const count  = data?.count ?? 0;
  const alerts = data?.items ?? [];


  const handleDeleteNotification = (id: number) => {
    setNotifications((prev) => prev.filter((notification) => notification.id !== id));
  };

  const handleClearAll = () => {
    setNotifications([]);
  };

  const grouped = useMemo(() => groupNotifications(notifications), [notifications]);

  const notificationPanel = (
    <div style={{ width: 350, maxHeight: 400, overflowY: 'auto', background: '#fff', boxShadow: '0 2px 8px rgba(0,0,0,0.15)', borderRadius: 8, padding: 16, border: '2px solid #d9d9d9' }}>
      <div style={{ display: 'flex', alignItems: 'center', marginBottom: 8 }}>
        <Typography.Title level={5} style={{ margin: 0 }}>
          Notifications ({notifications.length})
        </Typography.Title>
        <Button
          type="text"
          icon={<DeleteOutlined style={{ color: '#ff4d4f' }} />}
          onClick={handleClearAll}
          style={{ marginLeft: 'auto' }}
          disabled={notifications.length === 0}
        />
      </div>
      <Divider style={{ margin: '8px 0' }} />

      {notifications.length === 0 ? (
        <Typography.Text type="secondary">No notifications</Typography.Text>
      ) : (
        <>
          {grouped.thisWeek.length > 0 && (
            <>
              <Typography.Text strong>This week</Typography.Text>
              {grouped.thisWeek.map((item) => (
                <div key={item.id} style={{ display: 'flex', alignItems: 'flex-start', margin: '10px 0' }}>
                  {item.icon}
                  <div style={{ marginLeft: 8, flex: 1 }}>
                    <Typography.Text strong>{item.title}</Typography.Text>
                    <br />
                    <Typography.Text>{item.description}</Typography.Text>
                  </div>
                  <Button type="text" size="small" icon={<DeleteOutlined />} onClick={() => handleDeleteNotification(item.id)} />
                </div>
              ))}
            </>
          )}
          {grouped.lastWeek.length > 0 && (
            <>
              <Divider style={{ margin: '8px 0' }} />
              <Typography.Text strong>Last week</Typography.Text>
              {grouped.lastWeek.map((item) => (
                <div key={item.id} style={{ display: 'flex', alignItems: 'flex-start', margin: '10px 0' }}>
                  {item.icon}
                  <div style={{ marginLeft: 8, flex: 1 }}>
                    <Typography.Text strong>{item.title}</Typography.Text>
                    <br />
                    <Typography.Text>{item.description}</Typography.Text>
                  </div>
                  <Button type="text" size="small" icon={<DeleteOutlined />} onClick={() => handleDeleteNotification(item.id)} />
                </div>
              ))}
            </>
          )}
          {Object.keys(grouped.others).map((dateStr) => (
            <React.Fragment key={dateStr}>
              <Divider style={{ margin: '8px 0' }} />
              <Typography.Text strong>{dateStr}</Typography.Text>
              {grouped.others[dateStr].map((item) => (
                <div key={item.id} style={{ display: 'flex', alignItems: 'flex-start', margin: '10px 0' }}>
                  {item.icon}
                  <div style={{ marginLeft: 8, flex: 1 }}>
                    <Typography.Text strong>{item.title}</Typography.Text>
                    <br />
                    <Typography.Text>{item.description}</Typography.Text>
                  </div>
                  <Button type="text" size="small" icon={<DeleteOutlined />} onClick={() => handleDeleteNotification(item.id)} />
                </div>
              ))}
            </React.Fragment>
          ))}
        </>
      )}
    </div>
  );

  return (
    <Popover
      content={notificationPanel}
      trigger="click"
      open={visible}
      onOpenChange={setVisible}
      placement="bottomRight"
      overlayStyle={{ padding: 0 }}
      overlayInnerStyle={{ background: 'transparent', boxShadow: 'none' }}
    >
      <Badge count={notifications.length} offset={[6, 0]}>
        <Button
          type="text"
          icon={<BellOutlined />}
          style={{ fontSize: '20px' }}
        />
      </Badge>
    </Popover>
  );
};

export default Notifications;
