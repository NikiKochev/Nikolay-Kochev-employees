CREATE TABLE IF NOT EXISTS employee_project_period (
                                                       id BIGSERIAL PRIMARY KEY,
                                                       emp_id VARCHAR(255) NOT NULL,
                                                       project_id VARCHAR(255) NOT NULL,
                                                       date_from DATE NOT NULL,
                                                       date_to DATE
);

CREATE INDEX IF NOT EXISTS idx_emp_project
    ON employee_project_period (emp_id, project_id);