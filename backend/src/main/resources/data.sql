-- Insert global preset categories (user_id = null)
insert into categories (created_at, updated_at, user_id, name, icon, is_active) values
  (now(), now(), null, 'Groceries', '🛒', true),
  (now(), now(), null, 'Transport', '🚌', true),
  (now(), now(), null, 'Entertainment', '📺', true),
  (now(), now(), null, 'Health', '❤️', true),
  (now(), now(), null, 'Utilities', '⚡', true);
