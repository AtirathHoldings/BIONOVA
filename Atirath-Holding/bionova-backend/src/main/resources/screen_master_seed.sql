-- =============================================================
-- screen_master seed data
-- Run this ONCE on the database to populate all screens.
-- The screen_code values MUST match what is used in sidebar.jsx
-- =============================================================

INSERT INTO screen_master (screen_nm, group_nm, screen_code, sts) VALUES
-- Company Master group
('Admin Dashboard',    'Company Master', 'ADMIN_DASHBOARD',   true),
('Company Creation',   'Company Master', 'COMPANY_CREATION',  true),
('Plant Creation',     'Company Master', 'PLANT_CREATION',    true),
('Land Creation',      'Company Master', 'LAND_CREATION',     true),
('Employee Creation',    'Company Master', 'EMPLOYEE_CREATION',    true),
('Department Creation',  'Company Master', 'DEPARTMENT_CREATION',  true),
('Department Mapping',   'Company Master', 'DEPARTMENT_MAPPING',   true),
('Designation Creation', 'Company Master', 'DESIGNATION_CREATION', true),
-- Project group
('Project Creation',          'Project', 'PROJECT_CREATION',        true),
('Milestone & Task Creation', 'Project', 'MILESTONE_CREATION',      true),
('Project Dashboard',         'Project', 'PROJECT_DASHBOARD',       true),
('Project List',              'Project', 'LIVE_PROJECT_LIST',       true),
('All Project Gantt Chart',   'Project', 'ALL_PROJECT_GANTT_CHART', true),
('Individual Task',           'Project', 'INDIVIDUAL_TASK',         true),
('Task Board',                'Project', 'TASK_BOARD',              true),
-- User group
('User Dashboard',  'User', 'USER_DASHBOARD',  true),
('My Task',         'User', 'MY_TASK',         true),
('Calendar',        'User', 'CALENDAR',        true),
('My Projects',     'User', 'MY_PROJECTS',     true),
('User Task Board', 'User', 'USER_TASK_BOARD', true),
-- Other Settings
('Public Holidays', 'Other Settings', 'PUBLIC_HOLIDAYS', true),
('Assign Access',   'Access Control', 'ASSIGN_ACCESS',   true),
('Project Access',  'Access Control', 'PROJECT_ACCESS',  true),
('Profile',         'Other Settings', 'PROFILE',         true),
-- Operations & Supply Chain
('Inventory Management',                  'Operations',                'INVENTORY_MANAGEMENT',   true),
('Vendor Management',                     'Operations',                'VENDOR_MANAGEMENT',      true),
('Visitor Management',                    'Operations',                'VISITOR_MANAGEMENT',     true),
('Executive Overview',                    'Executive',                 'EXECUTIVE_MODULE',       true),
('Procurement & PO Management',           'Supply Chain & Operations', 'PROCUREMENT_MANAGEMENT', true),
('Equipment & Asset Maintenance (CMMS)',  'Supply Chain & Operations', 'ASSET_MAINTENANCE',      true),
('Fleet & Dispatch Logistics',            'Supply Chain & Operations', 'FLEET_DISPATCH',         true),
('Harvesting & Feedstock Batches',        'Operations',                'HARVESTING_MODULE',      true),
('Daily Progress Report (DPR)',           'Operations',                'DPR_MANAGEMENT',         true)
ON CONFLICT (screen_code) DO NOTHING;
