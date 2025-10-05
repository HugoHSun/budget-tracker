-- CREATE TRIGGER
CREATE OR REPLACE FUNCTION check_category_budget_sum()
RETURNS TRIGGER AS $$
DECLARE
total_budget NUMERIC(15, 2);
    category_sum NUMERIC(15, 2);
BEGIN
    -- 1. Get the Total Budget for this user/month (category_id IS NULL)
SELECT planned_amount INTO total_budget
FROM monthly_budget
WHERE user_id = NEW.user_id
  AND year_month = NEW.year_month
  AND category_id IS NULL;

-- 2. Calculate the sum of all Category Budgets for this user/month (category_id IS NOT NULL)
SELECT COALESCE(SUM(planned_amount), 0) INTO category_sum
FROM monthly_budget
WHERE user_id = NEW.user_id
  AND year_month = NEW.year_month
  AND category_id IS NOT NULL;

-- Exclude the current row's old value if it's an UPDATE on a category budget
IF TG_OP = 'UPDATE' AND NEW.category_id IS NOT NULL THEN
        category_sum := category_sum - OLD.planned_amount;
END IF;

    -- Add the new/updated amount
    IF NEW.category_id IS NOT NULL THEN
        category_sum := category_sum + NEW.planned_amount;
END IF;

    -- 3. Perform the Check
    IF total_budget IS NOT NULL AND category_sum > total_budget THEN
        RAISE EXCEPTION 'Category budget sum (%) exceeds the total budget amount (%) for user % in %.',
            category_sum, total_budget, NEW.user_id, NEW.year_month;
END IF;

    -- If the row being modified is the total budget, we need a final check.
    IF NEW.category_id IS NULL THEN
        IF NEW.planned_amount < category_sum THEN
            RAISE EXCEPTION 'New total budget amount (%) is less than the sum of existing category budgets (%).',
                NEW.planned_amount, category_sum;
END IF;
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER check_budget_integrity
  BEFORE INSERT OR UPDATE ON monthly_budget
                     FOR EACH ROW EXECUTE FUNCTION check_category_budget_sum();
