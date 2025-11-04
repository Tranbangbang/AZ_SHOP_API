-- Simplify expenses table - remove unnecessary columns one by one
ALTER TABLE expenses DROP COLUMN expense_date;
ALTER TABLE expenses DROP COLUMN receipt_url;
ALTER TABLE expenses DROP COLUMN reference_number;
ALTER TABLE expenses DROP COLUMN status;
ALTER TABLE expenses DROP COLUMN approved_by;
ALTER TABLE expenses DROP COLUMN approved_at;
ALTER TABLE expenses DROP COLUMN notes;
ALTER TABLE expenses DROP COLUMN created_by;
ALTER TABLE expenses DROP COLUMN updated_by;

-- Change expense_type from ENUM to VARCHAR for direct input
ALTER TABLE expenses MODIFY COLUMN expense_type VARCHAR(255) NOT NULL;

-- Simplify policies table - remove unnecessary columns one by one
ALTER TABLE policies DROP COLUMN short_description;
ALTER TABLE policies DROP COLUMN version;
ALTER TABLE policies DROP COLUMN effective_date;
ALTER TABLE policies DROP COLUMN expiry_date;
ALTER TABLE policies DROP COLUMN status;
ALTER TABLE policies DROP COLUMN is_current;
ALTER TABLE policies DROP COLUMN approval_required;
ALTER TABLE policies DROP COLUMN approved_by;
ALTER TABLE policies DROP COLUMN approved_at;
ALTER TABLE policies DROP COLUMN published_at;
ALTER TABLE policies DROP COLUMN tags;
ALTER TABLE policies DROP COLUMN priority;
ALTER TABLE policies DROP COLUMN view_count;
ALTER TABLE policies DROP COLUMN language;
ALTER TABLE policies DROP COLUMN created_by;
ALTER TABLE policies DROP COLUMN updated_by;

-- Change policy_type from ENUM to VARCHAR for direct input
ALTER TABLE policies MODIFY COLUMN policy_type VARCHAR(255) NOT NULL;

-- Drop unnecessary indexes (MySQL syntax)
DROP INDEX idx_expense_type ON expenses;
DROP INDEX idx_expense_status ON expenses;
DROP INDEX idx_expense_date ON expenses;
DROP INDEX idx_expense_created_by ON expenses;
DROP INDEX idx_expense_reference_number ON expenses;

DROP INDEX idx_policy_type ON policies;
DROP INDEX idx_policy_status ON policies;
DROP INDEX idx_policy_current ON policies;
DROP INDEX idx_policy_effective_date ON policies;
DROP INDEX idx_policy_expiry_date ON policies;
DROP INDEX idx_policy_created_by ON policies;
DROP INDEX idx_policy_version ON policies;
DROP INDEX idx_policy_view_count ON policies;

-- Drop unique constraint
DROP INDEX uk_policy_type_version ON policies;

-- Add simple indexes for the remaining fields
CREATE INDEX idx_expenses_expense_type ON expenses(expense_type);
CREATE INDEX idx_expenses_created_at ON expenses(created_at);

CREATE INDEX idx_policies_policy_type ON policies(policy_type);
CREATE INDEX idx_policies_created_at ON policies(created_at);
