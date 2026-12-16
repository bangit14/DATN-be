-- ============================================================
-- V5: Granular Skills Catalog (301 skills) & Diverse Multi-Industry Jobs (46 jobs)
-- Fully idempotent: safe on fresh deployments and existing databases.
-- ============================================================

-- 1. Split bundled skills in-place (preserving existing FK references)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'C#') THEN UPDATE skills SET name = 'C#', slug = 'csharp', updated_at = NOW() WHERE name = 'C# / .NET'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'C++') THEN UPDATE skills SET name = 'C++', slug = 'cpp', updated_at = NOW() WHERE name = 'C / C++'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'PHP') THEN UPDATE skills SET name = 'PHP', slug = 'php', updated_at = NOW() WHERE name = 'PHP / Laravel'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Node.js') THEN UPDATE skills SET name = 'Node.js', slug = 'node-js', updated_at = NOW() WHERE name = 'Node.js / NestJS'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'ReactJS') THEN UPDATE skills SET name = 'ReactJS', slug = 'reactjs', updated_at = NOW() WHERE name = 'ReactJS / Next.js'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'VueJS') THEN UPDATE skills SET name = 'VueJS', slug = 'vuejs', updated_at = NOW() WHERE name = 'VueJS / Angular'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Flutter') THEN UPDATE skills SET name = 'Flutter', slug = 'flutter', updated_at = NOW() WHERE name = 'Flutter / React Native'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'PostgreSQL') THEN UPDATE skills SET name = 'PostgreSQL', slug = 'postgresql', updated_at = NOW() WHERE name = 'PostgreSQL / MySQL'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Docker') THEN UPDATE skills SET name = 'Docker', slug = 'docker', updated_at = NOW() WHERE name = 'Docker / Kubernetes'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'AWS') THEN UPDATE skills SET name = 'AWS', slug = 'aws', updated_at = NOW() WHERE name = 'AWS / Azure / GCP'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Machine Learning') THEN UPDATE skills SET name = 'Machine Learning', slug = 'machine-learning', updated_at = NOW() WHERE name = 'Machine Learning / AI'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Automation Testing') THEN UPDATE skills SET name = 'Automation Testing', slug = 'automation-testing', updated_at = NOW() WHERE name = 'Automation / Manual Testing'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Git') THEN UPDATE skills SET name = 'Git', slug = 'git', updated_at = NOW() WHERE name = 'Git / CI-CD'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Microsoft Excel') THEN UPDATE skills SET name = 'Microsoft Excel', slug = 'microsoft-excel', updated_at = NOW() WHERE name = 'Microsoft Excel (Nâng cao / VBA)'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Microsoft PowerPoint') THEN UPDATE skills SET name = 'Microsoft PowerPoint', slug = 'microsoft-powerpoint', updated_at = NOW() WHERE name = 'Microsoft PowerPoint & Word'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Tableau') THEN UPDATE skills SET name = 'Tableau', slug = 'tableau', updated_at = NOW() WHERE name = 'Tableau / Looker'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'SAP ERP') THEN UPDATE skills SET name = 'SAP ERP', slug = 'sap-erp', updated_at = NOW() WHERE name = 'SAP / Odoo ERP'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Salesforce CRM') THEN UPDATE skills SET name = 'Salesforce CRM', slug = 'salesforce-crm', updated_at = NOW() WHERE name = 'CRM (Salesforce / HubSpot)'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'SEO') THEN UPDATE skills SET name = 'SEO', slug = 'seo', updated_at = NOW() WHERE name = 'SEO / SEM'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Facebook Ads') THEN UPDATE skills SET name = 'Facebook Ads', slug = 'facebook-ads', updated_at = NOW() WHERE name = 'Facebook / Meta Ads'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'TikTok Ads') THEN UPDATE skills SET name = 'TikTok Ads', slug = 'tiktok-ads', updated_at = NOW() WHERE name = 'TikTok Ads & TikTok Shop'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Content Marketing') THEN UPDATE skills SET name = 'Content Marketing', slug = 'content-marketing', updated_at = NOW() WHERE name = 'Content Marketing & Copywriting'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'PR & Truyền thông') THEN UPDATE skills SET name = 'PR & Truyền thông', slug = 'pr-truyen-thong', updated_at = NOW() WHERE name = 'PR & Event Management'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'B2C Sales') THEN UPDATE skills SET name = 'B2C Sales', slug = 'b2c-sales', updated_at = NOW() WHERE name = 'B2C / Retail Sales'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Telesales') THEN UPDATE skills SET name = 'Telesales', slug = 'telesales', updated_at = NOW() WHERE name = 'Telesales & Cold Calling'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Lập Báo cáo Tài chính (VAS)') THEN UPDATE skills SET name = 'Lập Báo cáo Tài chính (VAS)', slug = 'lap-bao-cao-tai-chinh-vas', updated_at = NOW() WHERE name = 'Lập Báo cáo Tài chính (VAS / IFRS)'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Phần mềm Kế toán MISA') THEN UPDATE skills SET name = 'Phần mềm Kế toán MISA', slug = 'phan-mem-ke-toan-misa', updated_at = NOW() WHERE name = 'Phần mềm Kế toán MISA / FAST'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Chứng chỉ ACCA') THEN UPDATE skills SET name = 'Chứng chỉ ACCA', slug = 'chung-chi-acca', updated_at = NOW() WHERE name = 'Chứng chỉ ACCA / CFA / CPA'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'AutoCAD 2D') THEN UPDATE skills SET name = 'AutoCAD 2D', slug = 'autocad-2d', updated_at = NOW() WHERE name = 'AutoCAD (2D / 3D)'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'SolidWorks') THEN UPDATE skills SET name = 'SolidWorks', slug = 'solidworks', updated_at = NOW() WHERE name = 'SolidWorks / CATIA'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Revit') THEN UPDATE skills SET name = 'Revit', slug = 'revit', updated_at = NOW() WHERE name = 'Revit / BIM'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'PLC') THEN UPDATE skills SET name = 'PLC', slug = 'plc', updated_at = NOW() WHERE name = 'PLC / SCADA / Tự động hóa'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Adobe Premiere Pro') THEN UPDATE skills SET name = 'Adobe Premiere Pro', slug = 'adobe-premiere-pro', updated_at = NOW() WHERE name = 'Adobe Premiere Pro / CapCut'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Adobe After Effects') THEN UPDATE skills SET name = 'Adobe After Effects', slug = 'adobe-after-effects', updated_at = NOW() WHERE name = 'Adobe After Effects / Motion'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = '3ds Max') THEN UPDATE skills SET name = '3ds Max', slug = '3ds-max', updated_at = NOW() WHERE name = '3ds Max / SketchUp / Blender'; END IF;
    IF NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Agile / Scrum') THEN UPDATE skills SET name = 'Agile / Scrum', slug = 'agile-scrum', updated_at = NOW() WHERE name = 'Quản lý dự án (Agile / Scrum / PMP)'; END IF;
END $$;

-- 2. Insert granular skills across all 12 categories
INSERT INTO skills (category_id, name, slug, is_active, created_at, updated_at) VALUES
    (1, '.NET', 'dotnet', TRUE, NOW(), NOW()),
    (1, 'ASP.NET Core', 'aspdotnet-core', TRUE, NOW(), NOW()),
    (1, 'C', 'c', TRUE, NOW(), NOW()),
    (1, 'Laravel', 'laravel', TRUE, NOW(), NOW()),
    (1, 'Symfony', 'symfony', TRUE, NOW(), NOW()),
    (1, 'NestJS', 'nestjs', TRUE, NOW(), NOW()),
    (1, 'Express.js', 'express-js', TRUE, NOW(), NOW()),
    (1, 'Next.js', 'next-js', TRUE, NOW(), NOW()),
    (1, 'Angular', 'angular', TRUE, NOW(), NOW()),
    (1, 'Tailwind CSS', 'tailwind-css', TRUE, NOW(), NOW()),
    (1, 'HTML5 / CSS3', 'html5-css3', TRUE, NOW(), NOW()),
    (1, 'Redux', 'redux', TRUE, NOW(), NOW()),
    (1, 'React Native', 'react-native', TRUE, NOW(), NOW()),
    (1, 'Swift', 'swift', TRUE, NOW(), NOW()),
    (1, 'Kotlin', 'kotlin', TRUE, NOW(), NOW()),
    (1, 'Android Native', 'android-native', TRUE, NOW(), NOW()),
    (1, 'iOS Native', 'ios-native', TRUE, NOW(), NOW()),
    (1, 'MySQL', 'mysql', TRUE, NOW(), NOW()),
    (1, 'MongoDB', 'mongodb', TRUE, NOW(), NOW()),
    (1, 'Redis', 'redis', TRUE, NOW(), NOW()),
    (1, 'Elasticsearch', 'elasticsearch', TRUE, NOW(), NOW()),
    (1, 'SQL Server', 'sql-server', TRUE, NOW(), NOW()),
    (1, 'Oracle Database', 'oracle-database', TRUE, NOW(), NOW()),
    (1, 'Kubernetes', 'kubernetes', TRUE, NOW(), NOW()),
    (1, 'Linux', 'linux', TRUE, NOW(), NOW()),
    (1, 'Nginx', 'nginx', TRUE, NOW(), NOW()),
    (1, 'Azure', 'azure', TRUE, NOW(), NOW()),
    (1, 'Google Cloud (GCP)', 'google-cloud-gcp', TRUE, NOW(), NOW()),
    (1, 'Terraform', 'terraform', TRUE, NOW(), NOW()),
    (1, 'Ansible', 'ansible', TRUE, NOW(), NOW()),
    (1, 'CI/CD', 'ci-cd', TRUE, NOW(), NOW()),
    (1, 'Jenkins', 'jenkins', TRUE, NOW(), NOW()),
    (1, 'GitHub Actions', 'github-actions', TRUE, NOW(), NOW()),
    (1, 'GitLab CI', 'gitlab-ci', TRUE, NOW(), NOW()),
    (1, 'RabbitMQ', 'rabbitmq', TRUE, NOW(), NOW()),
    (1, 'Apache Kafka', 'apache-kafka', TRUE, NOW(), NOW()),
    (1, 'Microservices', 'microservices', TRUE, NOW(), NOW()),
    (1, 'RESTful API', 'restful-api', TRUE, NOW(), NOW()),
    (1, 'GraphQL', 'graphql', TRUE, NOW(), NOW()),
    (1, 'gRPC', 'grpc', TRUE, NOW(), NOW()),
    (1, 'Deep Learning', 'deep-learning', TRUE, NOW(), NOW()),
    (1, 'PyTorch', 'pytorch', TRUE, NOW(), NOW()),
    (1, 'TensorFlow', 'tensorflow', TRUE, NOW(), NOW()),
    (1, 'NLP', 'nlp', TRUE, NOW(), NOW()),
    (1, 'LLM / Generative AI', 'llm-generative-ai', TRUE, NOW(), NOW()),
    (1, 'Computer Vision', 'computer-vision', TRUE, NOW(), NOW()),
    (1, 'FastAPI', 'fastapi', TRUE, NOW(), NOW()),
    (1, 'Django', 'django', TRUE, NOW(), NOW()),
    (1, 'Flask', 'flask', TRUE, NOW(), NOW()),
    (1, 'Manual Testing', 'manual-testing', TRUE, NOW(), NOW()),
    (1, 'Selenium', 'selenium', TRUE, NOW(), NOW()),
    (1, 'Playwright', 'playwright', TRUE, NOW(), NOW()),
    (1, 'Cypress', 'cypress', TRUE, NOW(), NOW()),
    (1, 'JMeter', 'jmeter', TRUE, NOW(), NOW()),
    (1, 'Postman', 'postman', TRUE, NOW(), NOW()),
    (1, 'API Testing', 'api-testing', TRUE, NOW(), NOW()),
    (1, 'Penetration Testing', 'penetration-testing', TRUE, NOW(), NOW()),
    (1, 'DevSecOps', 'devsecops', TRUE, NOW(), NOW()),
    (1, 'System Design', 'system-design', TRUE, NOW(), NOW()),
    (2, 'VBA / Macro', 'vba-macro', TRUE, NOW(), NOW()),
    (2, 'Microsoft Word', 'microsoft-word', TRUE, NOW(), NOW()),
    (2, 'Looker', 'looker', TRUE, NOW(), NOW()),
    (2, 'Google Looker Studio', 'google-looker-studio', TRUE, NOW(), NOW()),
    (2, 'SQL', 'sql', TRUE, NOW(), NOW()),
    (2, 'Python Pandas', 'python-pandas', TRUE, NOW(), NOW()),
    (2, 'NumPy', 'numpy', TRUE, NOW(), NOW()),
    (2, 'Apache Spark', 'apache-spark', TRUE, NOW(), NOW()),
    (2, 'Apache Airflow', 'apache-airflow', TRUE, NOW(), NOW()),
    (2, 'dbt', 'dbt', TRUE, NOW(), NOW()),
    (2, 'Data Warehousing', 'data-warehousing', TRUE, NOW(), NOW()),
    (2, 'ETL / Data Pipeline', 'etl-data-pipeline', TRUE, NOW(), NOW()),
    (2, 'Odoo ERP', 'odoo-erp', TRUE, NOW(), NOW()),
    (2, 'HubSpot CRM', 'hubspot-crm', TRUE, NOW(), NOW()),
    (2, 'Zoho CRM', 'zoho-crm', TRUE, NOW(), NOW()),
    (2, 'JIRA', 'jira', TRUE, NOW(), NOW()),
    (2, 'Confluence', 'confluence', TRUE, NOW(), NOW()),
    (2, 'Notion', 'notion', TRUE, NOW(), NOW()),
    (2, 'SPSS / R', 'spss-r', TRUE, NOW(), NOW()),
    (3, 'SEM', 'sem', TRUE, NOW(), NOW()),
    (3, 'TikTok Shop', 'tiktok-shop', TRUE, NOW(), NOW()),
    (3, 'Shopee Ads', 'shopee-ads', TRUE, NOW(), NOW()),
    (3, 'Lazada Operations', 'lazada-operations', TRUE, NOW(), NOW()),
    (3, 'Email Marketing', 'email-marketing', TRUE, NOW(), NOW()),
    (3, 'Affiliate Marketing', 'affiliate-marketing', TRUE, NOW(), NOW()),
    (3, 'KOL / KOC Booking', 'kol-koc-booking', TRUE, NOW(), NOW()),
    (3, 'Copywriting', 'copywriting', TRUE, NOW(), NOW()),
    (3, 'Social Media Management', 'social-media-management', TRUE, NOW(), NOW()),
    (3, 'Media Planning', 'media-planning', TRUE, NOW(), NOW()),
    (3, 'Event Management', 'event-management', TRUE, NOW(), NOW()),
    (3, 'Marketing Automation', 'marketing-automation', TRUE, NOW(), NOW()),
    (3, 'Growth Hacking', 'growth-hacking', TRUE, NOW(), NOW()),
    (3, 'Zalo OA / Zalo Ads', 'zalo-oa-zalo-ads', TRUE, NOW(), NOW()),
    (4, 'Retail Sales', 'retail-sales', TRUE, NOW(), NOW()),
    (4, 'Cold Calling', 'cold-calling', TRUE, NOW(), NOW()),
    (4, 'Key Account Management', 'key-account-management', TRUE, NOW(), NOW()),
    (4, 'Lead Generation', 'lead-generation', TRUE, NOW(), NOW()),
    (4, 'Sales Operations', 'sales-operations', TRUE, NOW(), NOW()),
    (4, 'Customer Success', 'customer-success', TRUE, NOW(), NOW()),
    (4, 'Tư vấn giải pháp B2B', 'tu-van-giai-phap-b2b', TRUE, NOW(), NOW()),
    (4, 'Quản lý đại lý', 'quan-ly-dai-ly', TRUE, NOW(), NOW()),
    (4, 'Chốt đơn Livestream', 'chot-don-livestream', TRUE, NOW(), NOW()),
    (5, 'Kế toán công nợ', 'ke-toan-cong-no', TRUE, NOW(), NOW()),
    (5, 'Kế toán kho', 'ke-toan-kho', TRUE, NOW(), NOW()),
    (5, 'Kế toán thanh toán', 'ke-toan-thanh-toan', TRUE, NOW(), NOW()),
    (5, 'Kế toán thuế', 'ke-toan-thue', TRUE, NOW(), NOW()),
    (5, 'Báo cáo Tài chính IFRS', 'bao-cao-tai-chinh-ifrs', TRUE, NOW(), NOW()),
    (5, 'Phần mềm Kế toán FAST', 'phan-mem-ke-toan-fast', TRUE, NOW(), NOW()),
    (5, 'Phần mềm BRAVO', 'phan-mem-bravo', TRUE, NOW(), NOW()),
    (5, 'Chứng chỉ CFA', 'chung-chi-cfa', TRUE, NOW(), NOW()),
    (5, 'Chứng chỉ CPA', 'chung-chi-cpa', TRUE, NOW(), NOW()),
    (5, 'Thẩm định dự án đầu tư', 'tham-dinh-du-an-dau-tu', TRUE, NOW(), NOW()),
    (5, 'Quản trị rủi ro tài chính', 'quan-tri-rui-ro-tai-chinh', TRUE, NOW(), NOW()),
    (5, 'Tài chính doanh nghiệp', 'tai-chinh-doanh-nghiep', TRUE, NOW(), NOW()),
    (5, 'Phân tích chứng khoán', 'phan-tich-chung-khoan', TRUE, NOW(), NOW()),
    (6, 'IT Recruitment', 'it-recruitment', TRUE, NOW(), NOW()),
    (6, 'Mass Recruitment', 'mass-recruitment', TRUE, NOW(), NOW()),
    (6, 'Headhunting', 'headhunting', TRUE, NOW(), NOW()),
    (6, 'Employer Branding', 'employer-branding', TRUE, NOW(), NOW()),
    (6, 'HRBP', 'hrbp', TRUE, NOW(), NOW()),
    (6, 'Onboarding & Engagement', 'onboarding-engagement', TRUE, NOW(), NOW()),
    (6, 'Đánh giá năng lực nhân sự', 'danh-gia-nang-luc-nhan-su', TRUE, NOW(), NOW()),
    (6, 'Tổ chức sự kiện nội bộ', 'to-chuc-su-kien-noi-bo', TRUE, NOW(), NOW()),
    (6, 'Hành chính tổng hợp', 'hanh-chinh-tong-hop', TRUE, NOW(), NOW()),
    (7, 'Khai báo Hải quan VNACCS', 'khai-bao-hai-quan-vnaccs', TRUE, NOW(), NOW()),
    (7, 'Thanh toán L/C', 'thanh-toan-l-c', TRUE, NOW(), NOW()),
    (7, 'Quản lý tồn kho', 'quan-ly-ton-kho', TRUE, NOW(), NOW()),
    (7, 'Vận tải đường biển (FCL/LCL)', 'van-tai-duong-bien-fcl-lcl', TRUE, NOW(), NOW()),
    (7, 'Vận tải hàng không (Air Freight)', 'van-tai-hang-khong-air-freight', TRUE, NOW(), NOW()),
    (7, 'Vận tải nội địa', 'van-tai-noi-dia', TRUE, NOW(), NOW()),
    (7, 'Thu mua quốc tế (Global Sourcing)', 'thu-mua-quoc-te-global-sourcing', TRUE, NOW(), NOW()),
    (7, 'SAP MM / WM', 'sap-mm-wm', TRUE, NOW(), NOW()),
    (8, 'AutoCAD 3D', 'autocad-3d', TRUE, NOW(), NOW()),
    (8, 'CATIA', 'catia', TRUE, NOW(), NOW()),
    (8, 'BIM', 'bim', TRUE, NOW(), NOW()),
    (8, 'SCADA', 'scada', TRUE, NOW(), NOW()),
    (8, 'Tự động hóa công nghiệp', 'tu-dong-hoa-cong-nghiep', TRUE, NOW(), NOW()),
    (8, 'Altium Designer', 'altium-designer', TRUE, NOW(), NOW()),
    (8, 'Embedded C', 'embedded-c', TRUE, NOW(), NOW()),
    (8, 'STM32 / ARM', 'stm32-arm', TRUE, NOW(), NOW()),
    (8, 'IoT Hardware', 'iot-hardware', TRUE, NOW(), NOW()),
    (8, 'Six Sigma', 'six-sigma', TRUE, NOW(), NOW()),
    (8, '5S / Kaizen', '5s-kaizen', TRUE, NOW(), NOW()),
    (8, 'Thiết kế cơ khí CNC', 'thiet-ke-co-khi-cnc', TRUE, NOW(), NOW()),
    (8, 'Điện công nghiệp', 'dien-cong-nghiep', TRUE, NOW(), NOW()),
    (8, 'MEP (Cơ điện công trình)', 'mep-co-dien-cong-trinh', TRUE, NOW(), NOW()),
    (8, 'Lập dự toán công trình', 'lap-du-toan-cong-trinh', TRUE, NOW(), NOW()),
    (9, 'CapCut', 'capcut', TRUE, NOW(), NOW()),
    (9, 'Motion Graphics', 'motion-graphics', TRUE, NOW(), NOW()),
    (9, 'Adobe InDesign', 'adobe-indesign', TRUE, NOW(), NOW()),
    (9, 'Adobe XD', 'adobe-xd', TRUE, NOW(), NOW()),
    (9, 'UI Design', 'ui-design', TRUE, NOW(), NOW()),
    (9, 'UX Research', 'ux-research', TRUE, NOW(), NOW()),
    (9, 'Wireframing & Prototyping', 'wireframing-prototyping', TRUE, NOW(), NOW()),
    (9, 'Design System', 'design-system', TRUE, NOW(), NOW()),
    (9, 'SketchUp', 'sketchup', TRUE, NOW(), NOW()),
    (9, 'Blender', 'blender', TRUE, NOW(), NOW()),
    (9, 'Photography', 'photography', TRUE, NOW(), NOW()),
    (9, 'Video Editing', 'video-editing', TRUE, NOW(), NOW()),
    (9, '2D Illustration', '2d-illustration', TRUE, NOW(), NOW()),
    (9, 'Brand Identity', 'brand-identity', TRUE, NOW(), NOW()),
    (10, 'HPLC / Kiểm nghiệm Dược', 'hplc-kiem-nghiem-duoc', TRUE, NOW(), NOW()),
    (10, 'Dược lâm sàng', 'duoc-lam-sang', TRUE, NOW(), NOW()),
    (10, 'Trình dược viên (ETC/OTC)', 'trinh-duoc-vien-etc-otc', TRUE, NOW(), NOW()),
    (10, 'Điều dưỡng / Chăm sóc bệnh nhân', 'dieu-duong-cham-soc-benh-nhan', TRUE, NOW(), NOW()),
    (10, 'TESOL / CELTA', 'tesol-celta', TRUE, NOW(), NOW()),
    (10, 'Thiết kế bài giảng E-learning', 'thiet-ke-bai-giang-e-learning', TRUE, NOW(), NOW()),
    (10, 'Quản lý lớp học', 'quan-ly-lop-hoc', TRUE, NOW(), NOW()),
    (10, 'Soạn thảo Hợp đồng thương mại', 'soan-thao-hop-dong-thuong-mai', TRUE, NOW(), NOW()),
    (10, 'Luật Doanh nghiệp & Đầu tư', 'luat-doanh-nghiep-dau-tu', TRUE, NOW(), NOW()),
    (10, 'Sở hữu trí tuệ', 'so-huu-tri-tue', TRUE, NOW(), NOW()),
    (11, 'Tiếng Anh giao tiếp', 'tieng-anh-giao-tiep', TRUE, NOW(), NOW()),
    (11, 'IELTS', 'ielts', TRUE, NOW(), NOW()),
    (11, 'TOEIC', 'toeic', TRUE, NOW(), NOW()),
    (11, 'Tiếng Nhật N2 / N1', 'tieng-nhat-n2-n1', TRUE, NOW(), NOW()),
    (11, 'Tiếng Nhật N3', 'tieng-nhat-n3', TRUE, NOW(), NOW()),
    (11, 'Tiếng Hàn TOPIK', 'tieng-han-topik', TRUE, NOW(), NOW()),
    (11, 'Tiếng Trung HSK', 'tieng-trung-hsk', TRUE, NOW(), NOW()),
    (11, 'Tiếng Đức', 'tieng-duc', TRUE, NOW(), NOW()),
    (11, 'Tiếng Pháp', 'tieng-phap', TRUE, NOW(), NOW()),
    (12, 'PMP / Quản lý dự án', 'pmp-quan-ly-du-an', TRUE, NOW(), NOW()),
    (12, 'Product Management', 'product-management', TRUE, NOW(), NOW()),
    (12, 'Stakeholder Management', 'stakeholder-management', TRUE, NOW(), NOW()),
    (12, 'Thuyết trình trước đám đông', 'thuyet-trinh-truoc-dam-dong', TRUE, NOW(), NOW()),
    (12, 'Đàm phán thương mại', 'dam-phan-thuong-mai', TRUE, NOW(), NOW()),
    (12, 'Tư duy phản biện', 'tu-duy-phan-bien', TRUE, NOW(), NOW()),
    (12, 'Coaching & Mentoring', 'coaching-mentoring', TRUE, NOW(), NOW()),
    (12, 'Quản trị thay đổi', 'quan-tri-thay-doi', TRUE, NOW(), NOW())
ON CONFLICT (name) DO NOTHING;

-- 3. Seed 46 diverse multi-industry jobs (31 across 16 industries + 15 for employer user_id=2)
DO $$
DECLARE
    v_company_id BIGINT;
    v_posted_by  BIGINT;
    v_job_id     BIGINT;
    v_skill_id   BIGINT;
BEGIN
    -- Job: senior-backend-java-spring-vng
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'VNG Corporation' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 1 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Senior Backend Engineer (Java / Spring Boot)', 'senior-backend-java-spring-vng', 'Backend Engineer', 'Senior', '- Thiết kế và phát triển hệ thống microservices chịu tải cao phục vụ hàng triệu người dùng.
- Tối ưu hiệu năng truy vấn PostgreSQL, thiết kế kiến trúc phân tán và cache Redis.
- Review code, hướng dẫn thành viên Junior/Middle trong team.', '- Tối thiểu 4 năm kinh nghiệm Java và Spring Boot.
- Thành thạo PostgreSQL/MySQL, Docker/Kubernetes và CI/CD.
- Tư duy thiết kế hệ thống sạch, có kinh nghiệm xử lý hệ thống tải lớn.', '- Lương tháng 13, thưởng hiệu suất theo quý, bảo hiểm sức khỏe cao cấp.
- Làm việc Hybrid linh hoạt, cấp MacBook Pro và ngân sách học tập hàng năm.',
            'HYBRID', 'TP. Hồ Chí Minh', 35000000, 55000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Java') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Spring Boot') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('PostgreSQL') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Docker') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Git') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["java", "spring boot", "postgresql", "docker", "git"]'::jsonb, 'Senior', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: frontend-react-typescript-kms
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'KMS Technology' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 1 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Frontend Developer (ReactJS / TypeScript)', 'frontend-react-typescript-kms', 'Frontend Developer', 'Middle', '- Xây dựng giao diện web hiện đại bằng ReactJS, Next.js và TypeScript cho khách hàng Mỹ/Âu.
- Phối hợp chặt chẽ với UI/UX Designer và Backend để tối ưu trải nghiệm người dùng.
- Viết unit test và đảm bảo chuẩn truy cập, hiệu năng Core Web Vitals.', '- 2+ năm kinh nghiệm phát triển ứng dụng ReactJS và TypeScript.
- Hiểu rõ REST API, quản lý state và tối ưu render.
- Giao tiếp tiếng Anh tốt (đọc hiểu tài liệu và họp khách hàng).', '- Môi trường quốc tế, hỗ trợ khóa học tiếng Anh và chứng chỉ.
- 15 ngày phép năm, bảo hiểm PVI cho bản thân và người thân.',
            'HYBRID', 'TP. Hồ Chí Minh', 22000000, 35000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('ReactJS') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('TypeScript') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('JavaScript') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Git') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["reactjs", "typescript", "javascript", "git", "tiếng anh (giao tiếp / ielts / toeic)"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: ai-ml-engineer-vinbigdata
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'VinBigData' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 1 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kỹ sư Trí tuệ nhân tạo (AI / Machine Learning Engineer)', 'ai-ml-engineer-vinbigdata', 'AI Engineer', 'Middle', '- Nghiên cứu, huấn luyện và triển khai mô hình NLP, LLM và hệ thống gợi ý trên dữ liệu lớn.
- Tối ưu độ trễ suy luận (inference) và đóng gói dịch vụ AI với FastAPI/Docker.
- Phối hợp với đội sản phẩm đưa mô hình vào vận hành thực tế.', '- Tốt nghiệp đại học ngành CNTT, Khoa học Dữ liệu hoặc Toán Tin.
- Thành thạo Python, PyTorch và có kinh nghiệm triển khai mô hình Machine Learning/Deep Learning.
- Có sản phẩm thực tế hoặc bài báo nghiên cứu là lợi thế lớn.', '- Tiếp cận hạ tầng GPU quy mô lớn và bài toán AI lõi.
- Thưởng dự án, ưu đãi hệ sinh thái Vingroup, khám sức khỏe định kỳ Vinmec.',
            'ONSITE', 'Hà Nội', 30000000, 50000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Python') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Machine Learning') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Docker') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('AWS') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giải quyết vấn đề & Tư duy phản biện') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["python", "machine learning", "docker", "aws", "giải quyết vấn đề & tư duy phản biện"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: data-analyst-momo
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'MoMo' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 2 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Phân tích dữ liệu (Data Analyst)', 'data-analyst-momo', 'Data Analyst', 'Junior', '- Khai thác dữ liệu giao dịch để phân tích hành vi người dùng, tỷ lệ chuyển đổi và giữ chân khách hàng.
- Xây dựng dashboard tự động bằng Power BI/Tableau phục vụ Ban giám đốc và đội Sản phẩm.
- Đề xuất insight tối ưu chiến dịch tăng trưởng và sản phẩm tài chính số.', '- Tối thiểu 1–2 năm kinh nghiệm Data Analyst.
- Thành thạo SQL Data Analysis, Python (pandas) và Power BI/Tableau.
- Tư duy logic sắc bén, kỹ năng trực quan hóa và trình bày dữ liệu rõ ràng.', '- Lương cạnh tranh, thưởng hiệu suất 2 lần/năm.
- Môi trường Fintech năng động, nhiều cơ hội làm việc với dữ liệu hàng chục triệu người dùng.',
            'HYBRID', 'TP. Hồ Chí Minh', 18000000, 28000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 2, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SQL Data Analysis') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Python') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Power BI') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Data Visualization') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Business Analysis (BA)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["sql data analysis", "python", "power bi", "data visualization", "business analysis (ba)"]'::jsonb, 'Junior', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: qa-automation-katalon
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Katalon' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 1 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kỹ sư Kiểm thử Tự động (QA Automation Engineer)', 'qa-automation-katalon', 'QA Engineer', 'Middle', '- Thiết kế test plan, test case và xây dựng bộ kịch bản kiểm thử tự động cho Web/API.
- Tích hợp kiểm thử tự động vào pipeline CI/CD.
- Theo dõi lỗi, phân tích nguyên nhân gốc rễ cùng đội phát triển.', '- Tối thiểu 2 năm kinh nghiệm Automation Testing (Selenium/Playwright/Katalon).
- Có nền tảng lập trình Java hoặc JavaScript và quen quy trình Agile/Scrum.', '- Lương thưởng hấp dẫn, môi trường sản phẩm công nghệ toàn cầu.
- Khám sức khỏe định kỳ, trợ cấp ăn trưa và gửi xe.',
            'HYBRID', 'TP. Hồ Chí Minh', 20000000, 32000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '35 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '35 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Automation Testing') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Java') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Git') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Làm việc nhóm (Teamwork)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Agile / Scrum') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["automation testing", "java", "git", "làm việc nhóm (teamwork)", "agile / scrum"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: credit-risk-analyst-techcombank
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Techcombank' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 2 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Thẩm định Tín dụng Doanh nghiệp', 'credit-risk-analyst-techcombank', 'Chuyên viên Thẩm định Tín dụng', 'Middle', '- Phân tích báo cáo tài chính, dòng tiền, phương án kinh doanh và tài sản bảo đảm của khách hàng doanh nghiệp.
- Đánh giá rủi ro tín dụng, lập tờ trình thẩm định và đề xuất hạn mức cấp tín dụng.
- Giám sát chất lượng danh mục tín dụng định kỳ.', '- Tốt nghiệp đại học chuyên ngành Tài chính – Ngân hàng, Kế toán, Kiểm toán.
- Tối thiểu 2 năm kinh nghiệm thẩm định tín dụng doanh nghiệp tại ngân hàng.
- Thành thạo phân tích tài chính, Excel nâng cao và nắm vững quy định pháp luật ngân hàng.', '- Chế độ đãi ngộ hàng đầu ngành ngân hàng, thưởng kinh doanh cuối năm.
- Lộ trình thăng tiến rõ ràng, đào tạo chuyên sâu chuẩn quốc tế.',
            'ONSITE', 'Hà Nội', 20000000, 32000000, FALSE, 'VND',
            FALSE, 4, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 2, 4, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Thẩm định Tín dụng & Rủi ro') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Phân tích Tài chính & Định giá') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Lập Báo cáo Tài chính (VAS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giải quyết vấn đề & Tư duy phản biện') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["thẩm định tín dụng & rủi ro", "phân tích tài chính & định giá", "lập báo cáo tài chính (vas)", "microsoft excel", "giải quyết vấn đề & tư duy phản biện"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: financial-analyst-ssi
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'SSI' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 2 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Phân tích Tài chính & Đầu tư (Equity Analyst)', 'financial-analyst-ssi', 'Chuyên viên Phân tích Đầu tư', 'Junior', '- Nghiên cứu vĩ mô, phân tích ngành và xây dựng mô hình định giá doanh nghiệp niêm yết.
- Viết báo cáo phân tích đầu tư song ngữ gửi khách hàng tổ chức và cá nhân.
- Tham gia họp doanh nghiệp (company visit) và cập nhật kết quả kinh doanh hàng quý.', '- Tốt nghiệp Tài chính, Kinh tế, Ngân hàng; có chứng chỉ CFA Level 1 trở lên là lợi thế lớn.
- Thành thạo mô hình tài chính trên Excel, đọc hiểu báo cáo tài chính VAS/IFRS.
- Kỹ năng viết báo cáo và giao tiếp tiếng Anh tốt.', '- Thưởng theo hiệu quả kinh doanh, bảo hiểm sức khỏe toàn diện.
- Hỗ trợ chi phí thi chứng chỉ CFA và các khóa đào tạo chuyên ngành.',
            'ONSITE', 'TP. Hồ Chí Minh', 18000000, 30000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 2, 4, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Phân tích Tài chính & Định giá') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Chứng chỉ ACCA') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Lập Báo cáo Tài chính (VAS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["phân tích tài chính & định giá", "chứng chỉ acca", "lập báo cáo tài chính (vas)", "microsoft excel", "tiếng anh (giao tiếp / ielts / toeic)"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: bancassurance-specialist-prudential
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Prudential Việt Nam' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 2 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Tư vấn Tài chính & Bảo hiểm (Bancassurance)', 'bancassurance-specialist-prudential', 'Chuyên viên Tư vấn Tài chính', 'Fresher', '- Tư vấn giải pháp bảo vệ tài chính và tích lũy cho khách hàng tại chi nhánh ngân hàng đối tác.
- Xây dựng mối quan hệ bền vững với đội ngũ ngân hàng và chăm sóc khách hàng sau bán.
- Hoàn thành chỉ tiêu doanh số tháng/quý được giao.', '- Tốt nghiệp Cao đẳng/Đại học các ngành Kinh tế, Tài chính, Quản trị kinh doanh.
- Kỹ năng giao tiếp, thuyết phục tốt, ngoại hình ưa nhìn và tinh thần cầu tiến.
- Ưu tiên ứng viên có kinh nghiệm bán hàng tài chính/bảo hiểm.', '- Lương cứng cạnh tranh + hoa hồng không giới hạn theo doanh số.
- Đào tạo bài bản kỹ năng tư vấn tài chính chuẩn quốc tế.',
            'ONSITE', 'Đà Nẵng', 12000000, 25000000, FALSE, 'VND',
            FALSE, 5, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 2, 4, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('B2C Sales') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Đàm phán & Chốt hợp đồng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Chăm sóc khách hàng (CSKH)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giao tiếp & Thuyết trình') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tư duy dịch vụ (Service Mindset)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["b2c sales", "đàm phán & chốt hợp đồng", "chăm sóc khách hàng (cskh)", "giao tiếp & thuyết trình", "tư duy dịch vụ (service mindset)"]'::jsonb, 'Fresher', '["ONSITE"]'::jsonb, '["Đà Nẵng"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: performance-marketing-vccorp
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'VCCorp' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 3 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Performance Marketing (Google Ads / Meta Ads)', 'performance-marketing-vccorp', 'Performance Marketing', 'Middle', '- Lập kế hoạch, triển khai và tối ưu chiến dịch quảng cáo chuyển đổi trên Google Ads, Meta Ads và TikTok Ads.
- Theo dõi chỉ số ROAS, CPA, CTR trên Google Analytics (GA4) và báo cáo hiệu quả hàng tuần.
- Phối hợp đội Content/Design thực hiện A/B testing mẫu quảng cáo.', '- Tối thiểu 2 năm kinh nghiệm chạy quảng cáo ngân sách lớn.
- Thành thạo Google Ads, Facebook Business Manager và GA4.
- Tư duy nhạy bén với số liệu và khả năng tối ưu phễu chuyển đổi.', '- Thưởng KPI theo hiệu quả chiến dịch, review lương 2 lần/năm.
- Môi trường truyền thông sáng tạo, trẻ trung, nhiều hoạt động gắn kết.',
            'ONSITE', 'Hà Nội', 16000000, 26000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 3, 3, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Digital Marketing') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Google Ads') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Facebook Ads') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Google Analytics (GA4)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["digital marketing", "google ads", "facebook ads", "google analytics (ga4)", "microsoft excel"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: content-brand-marketing-ogilvy
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Ogilvy Việt Nam' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 3 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Content Marketing & Brand Copywriter', 'content-brand-marketing-ogilvy', 'Content Marketing', 'Junior', '- Sáng tạo ý tưởng, thông điệp truyền thông và biên tập nội dung đa kênh (Social, PR, Landing Page, TVC script).
- Phối hợp Account và Creative Director xây dựng đề xuất chiến dịch cho nhãn hàng lớn.
- Theo dõi xu hướng mạng xã hội và tối ưu nội dung chuẩn SEO.', '- Tối thiểu 1 năm kinh nghiệm Content Marketing hoặc Copywriting tại Agency/Brand.
- Khả năng viết lách sắc bén, tư duy sáng tạo và hiểu insight người tiêu dùng.
- Tiếng Anh đọc hiểu và thuyết trình tốt.', '- Làm việc cùng các thương hiệu toàn cầu, học hỏi trực tiếp từ Creative Director.
- Chính sách làm việc linh hoạt Hybrid và ngày nghỉ phép ưu đãi.',
            'HYBRID', 'TP. Hồ Chí Minh', 14000000, 22000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '35 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '35 days',
            v_company_id, 3, 3, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Content Marketing') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Brand Strategy & Management') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SEO') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('PR & Truyền thông') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["content marketing", "brand strategy & management", "seo", "pr & truyền thông", "tiếng anh (giao tiếp / ielts / toeic)"]'::jsonb, 'Junior', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: ecommerce-operations-shopee
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Shopee Việt Nam' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 4 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Vận hành Sàn Thương mại điện tử (Shopee / Lazada)', 'ecommerce-operations-shopee', 'E-commerce Executive', 'Junior', '- Quản lý gian hàng chính hãng trên Shopee/Lazada/TikTok Shop: đăng sản phẩm, giá bán, tồn kho và chương trình Flash Sale.
- Phối hợp lên kế hoạch Mega Campaign (9.9, 11.11, 12.12) để tăng trưởng GMV.
- Theo dõi tỷ lệ hủy đơn, đánh giá gian hàng và phối hợp kho vận xử lý đơn hàng.', '- Tối thiểu 1 năm kinh nghiệm vận hành sàn TMĐT hoặc TikTok Shop.
- Thành thạo Excel phân tích doanh số và am hiểu thuật toán hiển thị trên sàn.
- Cẩn thận, chịu áp lực tốt trong các đợt sale lớn.', '- Môi trường TMĐT hàng đầu khu vực, thưởng tháng 13 và thưởng chiến dịch.
- Phụ cấp ăn trưa, gửi xe, bảo hiểm sức khỏe đầy đủ.',
            'ONSITE', 'TP. Hồ Chí Minh', 14000000, 22000000, FALSE, 'VND',
            FALSE, 4, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 4, 3, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Vận hành sàn TMĐT (Shopee / Lazada)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('TikTok Ads') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Digital Marketing') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Chịu áp lực cao & Thích ứng nhanh') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["vận hành sàn tmđt (shopee / lazada)", "tiktok ads", "microsoft excel", "digital marketing", "chịu áp lực cao & thích ứng nhanh"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: retail-store-supervisor-mwg
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Thế Giới Di Động (MWG)' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 4 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Quản lý Cửa hàng Bán lẻ (Store Manager)', 'retail-store-supervisor-mwg', 'Store Manager', 'Middle', '- Quản lý toàn diện hoạt động bán hàng, trưng bày, tồn kho và chất lượng dịch vụ tại cửa hàng.
- Đào tạo, phân ca và thúc đẩy đội ngũ 10–15 nhân viên bán hàng đạt KPI doanh thu.
- Giải quyết khiếu nại khách hàng và báo cáo doanh số cho Quản lý khu vực.', '- Tối thiểu 2 năm kinh nghiệm quản lý cửa hàng bán lẻ (điện máy, thời trang, siêu thị mini).
- Kỹ năng lãnh đạo, quản lý KPI và xử lý tình huống linh hoạt.
- Sẵn sàng làm việc theo ca xoay.', '- Thu nhập gồm lương cứng + thưởng doanh số cửa hàng hấp dẫn.
- Lộ trình lên Quản lý khu vực (Area Manager) minh bạch.',
            'ONSITE', 'Hà Nội', 16000000, 25000000, FALSE, 'VND',
            FALSE, 5, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 4, 2, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('B2C Sales') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Chăm sóc khách hàng (CSKH)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý KPI đội nhóm bán hàng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kỹ năng Lãnh đạo & Quản lý đội ngũ') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tư duy dịch vụ (Service Mindset)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["b2c sales", "chăm sóc khách hàng (cskh)", "quản lý kpi đội nhóm bán hàng", "kỹ năng lãnh đạo & quản lý đội ngũ", "tư duy dịch vụ (service mindset)"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: b2b-sales-executive-base
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Base.vn' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 5 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Kinh doanh B2B (Giải pháp SaaS doanh nghiệp)', 'b2b-sales-executive-base', 'B2B Sales Executive', 'Junior', '- Tìm kiếm, tiếp cận khách hàng doanh nghiệp SME/Enterprise có nhu cầu chuyển đổi số quản trị.
- Demo sản phẩm trực tiếp, tư vấn giải pháp và đàm phán ký kết hợp đồng.
- Quản lý phễu khách hàng (pipeline) trên hệ thống CRM và chăm sóc tái ký.', '- Tối thiểu 1 năm kinh nghiệm B2B Sales (phần mềm, dịch vụ doanh nghiệp hoặc B2B).
- Kỹ năng thuyết trình, đàm phán và xử lý từ chối tốt.
- Chủ động, hướng mục tiêu doanh số rõ ràng.', '- Lương cứng cạnh tranh + hoa hồng theo hợp đồng không giới hạn.
- Đào tạo bài bản về tư vấn bán hàng B2B và quản trị doanh nghiệp.',
            'ONSITE', 'Hà Nội', 15000000, 35000000, FALSE, 'VND',
            FALSE, 5, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 5, 2, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('B2B Sales') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Đàm phán & Chốt hợp đồng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Salesforce CRM') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Account Management') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giao tiếp & Thuyết trình') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["b2b sales", "đàm phán & chốt hợp đồng", "salesforce crm", "account management", "giao tiếp & thuyết trình"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: trade-marketing-fmcg-vinamilk
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Vinamilk' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 5 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Giám sát Bán hàng Khu vực FMCG (Area Sales Supervisor)', 'trade-marketing-fmcg-vinamilk', 'Giám sát Bán hàng Khu vực', 'Middle', '- Quản lý nhà phân phối, đội ngũ nhân viên bán hàng và độ phủ sản phẩm tại khu vực phụ trách.
- Triển khai chương trình khuyến mãi, trưng bày điểm bán (POSM) trên kênh GT và MT.
- Phân tích số liệu bán ra (sell-out), tồn kho nhà phân phối và đề xuất kế hoạch tăng trưởng.', '- Tối thiểu 2–3 năm kinh nghiệm giám sát bán hàng ngành hàng tiêu dùng nhanh (FMCG).
- Am hiểu thị trường phân phối GT/MT, thành thạo Excel báo cáo doanh số.
- Kỹ năng dẫn dắt đội nhóm và thương lượng với nhà phân phối.', '- Phụ cấp đi lại, điện thoại, thưởng doanh số quý/năm và cổ phiếu thưởng theo chính sách.
- Môi trường tập đoàn FMCG hàng đầu Việt Nam.',
            'ONSITE', 'TP. Hồ Chí Minh', 20000000, 32000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 5, 2, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kinh doanh FMCG / GT / MT') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý KPI đội nhóm bán hàng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Phát triển thị trường (BD)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Đàm phán & Chốt hợp đồng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kỹ năng Lãnh đạo & Quản lý đội ngũ') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["kinh doanh fmcg / gt / mt", "quản lý kpi đội nhóm bán hàng", "phát triển thị trường (bd)", "đàm phán & chốt hợp đồng", "kỹ năng lãnh đạo & quản lý đội ngũ"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: general-accountant-misa
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'MISA' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 6 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kế toán Tổng hợp (General Accountant)', 'general-accountant-misa', 'Kế toán Tổng hợp', 'Middle', '- Kiểm tra, hạch toán nghiệp vụ kinh tế phát sinh, đối chiếu công nợ và sổ cái hàng tháng.
- Lập báo cáo tài chính theo chuẩn mực VAS, tờ khai thuế GTGT, TNCN, TNDN và quyết toán thuế năm.
- Làm việc với kiểm toán độc lập và cơ quan thuế khi có yêu cầu.', '- Tốt nghiệp đại học chuyên ngành Kế toán – Kiểm toán.
- Tối thiểu 2–3 năm kinh nghiệm Kế toán tổng hợp.
- Thành thạo phần mềm MISA/FAST, Excel và nắm chắc luật thuế hiện hành.', '- Lương tháng 13, thưởng Lễ Tết, đóng BHXH full lương.
- Môi trường ổn định, phúc lợi tốt cho gia đình.',
            'ONSITE', 'Hà Nội', 16000000, 24000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 6, 5, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kế toán tổng hợp') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Lập Báo cáo Tài chính (VAS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kê khai & Quyết toán Thuế') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Phần mềm Kế toán MISA') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["kế toán tổng hợp", "lập báo cáo tài chính (vas)", "kê khai & quyết toán thuế", "phần mềm kế toán misa", "microsoft excel"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: audit-associate-deloitte
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Deloitte Việt Nam' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 6 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Trợ lý Kiểm toán Độc lập (Audit Associate)', 'audit-associate-deloitte', 'Kiểm toán viên', 'Fresher', '- Tham gia kiểm toán báo cáo tài chính cho khách hàng tập đoàn đa quốc gia và doanh nghiệp niêm yết.
- Thực hiện thủ tục kiểm toán, đối chiếu số liệu, kiểm tra chứng từ và lập giấy tờ làm việc.
- Hỗ trợ Trưởng nhóm rà soát tuân thủ chuẩn mực VAS/IFRS.', '- Sinh viên năm cuối hoặc mới tốt nghiệp ngành Kế toán, Kiểm toán, Tài chính (GPA >= 3.0).
- Tiếng Anh đọc viết chuyên ngành tốt; đang theo học ACCA/CPA là lợi thế.
- Chịu áp lực cao trong mùa cao điểm kiểm toán.', '- Tài trợ học phí và lệ phí thi ACCA/CPA.
- Môi trường Big4 chuyên nghiệp, cơ hội thăng tiến nhanh mỗi năm.',
            'HYBRID', 'TP. Hồ Chí Minh', 13000000, 19000000, FALSE, 'VND',
            FALSE, 6, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 6, 5, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kiểm toán nội bộ / Độc lập') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Lập Báo cáo Tài chính (VAS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Chứng chỉ ACCA') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["kiểm toán nội bộ / độc lập", "lập báo cáo tài chính (vas)", "chứng chỉ acca", "microsoft excel", "tiếng anh (giao tiếp / ielts / toeic)"]'::jsonb, 'Fresher', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: talent-acquisition-topcv
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'TopCV' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 7 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Tuyển dụng IT & Non-IT (Talent Acquisition)', 'talent-acquisition-topcv', 'Talent Acquisition', 'Junior', '- Tiếp nhận nhu cầu tuyển dụng từ các phòng ban, viết JD hấp dẫn và đăng tuyển đa kênh.
- Sàng lọc CV, phỏng vấn sơ tuyển, sắp xếp lịch phỏng vấn chuyên môn và gửi thư mời nhận việc.
- Xây dựng nguồn ứng viên tiềm năng (Talent Pool) và thương hiệu tuyển dụng.', '- Tối thiểu 1 năm kinh nghiệm tuyển dụng (ưu tiên có kinh nghiệm tuyển IT hoặc vị trí khối kinh doanh).
- Kỹ năng giao tiếp, đánh giá ứng viên và sử dụng phần mềm quản lý tuyển dụng (ATS/HRIS).
- Chủ động, nhiệt huyết và có tư duy dịch vụ nội bộ.', '- Thưởng tuyển dụng theo vị trí tuyển thành công (onboarding bonus).
- Môi trường trẻ trung, văn phòng hiện đại, hỗ trợ ăn trưa.',
            'ONSITE', 'Hà Nội', 14000000, 22000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 7, 6, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tuyển dụng & Headhunting') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Phần mềm Nhân sự (HRIS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giao tiếp & Thuyết trình') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Làm việc nhóm (Teamwork)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Xây dựng Văn hóa Doanh nghiệp') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["tuyển dụng & headhunting", "phần mềm nhân sự (hris)", "giao tiếp & thuyết trình", "làm việc nhóm (teamwork)", "xây dựng văn hóa doanh nghiệp"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: cb-hr-specialist-talentnet
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Talentnet' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 7 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Tiền lương & Phúc lợi (C&B Specialist)', 'cb-hr-specialist-talentnet', 'C&B Specialist', 'Middle', '- Thực hiện chấm công, tính lương, thưởng, quyết toán thuế TNCN và chế độ BHXH/BHYT/BHTN hàng tháng.
- Quản lý hợp đồng lao động, hồ sơ nhân sự trên hệ thống HRIS và giải đáp thắc mắc về chính sách.
- Tham gia rà soát thang bảng lương và xây dựng chính sách phúc lợi cạnh tranh.', '- Tối thiểu 2 năm kinh nghiệm vị trí C&B tại doanh nghiệp quy mô từ 200 nhân sự trở lên.
- Am hiểu sâu Luật Lao động, Luật BHXH và Luật Thuế TNCN.
- Thành thạo Excel nâng cao, cẩn thận và bảo mật thông tin tuyệt đối.', '- Lương thưởng cạnh tranh, bảo hiểm sức khỏe cao cấp.
- Làm việc Hybrid, được đào tạo sâu về quản trị nhân sự hiện đại.',
            'HYBRID', 'TP. Hồ Chí Minh', 18000000, 27000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 7, 6, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tính lương & Phúc lợi (C&B)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Luật Lao động & Bảo hiểm xã hội') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Phần mềm Nhân sự (HRIS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Đánh giá hiệu suất (KPI / OKR)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["tính lương & phúc lợi (c&b)", "luật lao động & bảo hiểm xã hội", "microsoft excel", "phần mềm nhân sự (hris)", "đánh giá hiệu suất (kpi / okr)"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: import-export-specialist-dhl
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'DHL Việt Nam' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 8 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Xuất nhập khẩu & Khai báo Hải quan', 'import-export-specialist-dhl', 'Chuyên viên XNK', 'Junior', '- Chuẩn bị và kiểm tra bộ chứng từ xuất nhập khẩu (Invoice, Packing List, B/L, C/O).
- Lên tờ khai hải quan điện tử trên phần mềm VNACCS/ECUS và phối hợp thông quan lô hàng.
- Làm việc với hãng tàu, đại lý vận tải quốc tế và khách hàng về lịch giao nhận.', '- Tốt nghiệp chuyên ngành Kinh tế đối ngoại, Logistics, Xuất nhập khẩu.
- Tối thiểu 1 năm kinh nghiệm chứng từ XNK và nắm vững Incoterms 2020, thanh toán L/C.
- Tiếng Anh đọc hiểu và viết email thương mại thành thạo.', '- Môi trường Logistics đa quốc gia, quy trình bài bản.
- Phụ cấp đi lại, ăn trưa, bảo hiểm tai nạn 24/7 và tháng lương 13.',
            'ONSITE', 'Hải Phòng', 14000000, 21000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 8, 7, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Nghiệp vụ Xuất nhập khẩu & Chứng từ') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Incoterms & Thanh toán L/C') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Khai báo Hải quan (VNACCS / ECUS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Điều phối Vận tải (FCL / LCL / Air)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["nghiệp vụ xuất nhập khẩu & chứng từ", "incoterms & thanh toán l/c", "khai báo hải quan (vnaccs / ecus)", "điều phối vận tải (fcl / lcl / air)", "tiếng anh (giao tiếp / ielts / toeic)"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["Hải Phòng"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: supply-chain-planner-ghn
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Giao Hàng Nhanh (GHN)' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 8 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Hoạch định Chuỗi cung ứng & Kho vận (Supply Chain)', 'supply-chain-planner-ghn', 'Supply Chain Executive', 'Middle', '- Dự báo sản lượng hàng hóa theo khu vực, tối ưu năng lực trung tâm phân loại và định tuyến vận tải.
- Theo dõi chỉ số SLA giao hàng, tồn kho vật tư và chi phí vận hành trên từng đơn hàng.
- Phối hợp đội vận hành kho (WMS) và điều phối xe cải thiện hiệu suất giao nhận.', '- Tối thiểu 2 năm kinh nghiệm Supply Chain, Inventory hoặc Logistics Operations.
- Thành thạo Excel/SQL phân tích dữ liệu vận hành.
- Tư duy hệ thống, giải quyết vấn đề nhanh trong môi trường tốc độ cao.', '- Thưởng hiệu quả vận hành theo quý, cơ hội thăng tiến lên Team Lead.
- Đầy đủ chế độ BHXH, bảo hiểm sức khỏe và teambuilding hàng năm.',
            'ONSITE', 'TP. Hồ Chí Minh', 18000000, 28000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 8, 7, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý Chuỗi cung ứng (SCM)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý Kho vận (WMS / Inventory)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SQL Data Analysis') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giải quyết vấn đề & Tư duy phản biện') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["quản lý chuỗi cung ứng (scm)", "quản lý kho vận (wms / inventory)", "microsoft excel", "sql data analysis", "giải quyết vấn đề & tư duy phản biện"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: mechanical-automation-engineer-vinfast
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'VinFast' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 9 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kỹ sư Cơ khí & Tự động hóa Sản xuất (PLC / SCADA)', 'mechanical-automation-engineer-vinfast', 'Kỹ sư Tự động hóa', 'Middle', '- Thiết kế, lập trình và bảo trì hệ thống dây chuyền tự động hóa PLC/SCADA, robot hàn/lắp ráp.
- Phân tích sự cố thiết bị, tối ưu thời gian chu kỳ (cycle time) và giảm tỷ lệ dừng máy.
- Phối hợp đội QA/QC áp dụng cải tiến Lean Manufacturing / 5S tại xưởng.', '- Tốt nghiệp đại học ngành Cơ điện tử, Tự động hóa, Kỹ thuật Cơ khí.
- Tối thiểu 2 năm kinh nghiệm lập trình PLC (Siemens/Mitsubishi) và sử dụng SolidWorks/AutoCAD.
- Chịu khó, kỷ luật an toàn lao động (HSE) nghiêm ngặt.', '- Xe đưa đón tuyến Hà Nội – Hải Phòng, hỗ trợ nhà ở chuyên gia.
- Lương thưởng hấp dẫn, khám sức khỏe định kỳ và bảo hiểm toàn diện.',
            'ONSITE', 'Hải Phòng', 20000000, 34000000, FALSE, 'VND',
            FALSE, 4, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 9, 8, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('PLC') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SolidWorks') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Lean Manufacturing / Six Sigma / 5S') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý Chất lượng ISO 9001 / QA-QC') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('An toàn Lao động (HSE)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["plc", "solidworks", "lean manufacturing / six sigma / 5s", "quản lý chất lượng iso 9001 / qa-qc", "an toàn lao động (hse)"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hải Phòng"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: qa-qc-manufacturing-canon
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Canon Việt Nam' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 9 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kỹ sư Quản lý Chất lượng Sản xuất (QA/QC Engineer)', 'qa-qc-manufacturing-canon', 'Kỹ sư QA/QC', 'Junior', '- Giám sát chất lượng đầu vào (IQC), trong quá trình sản xuất (PQC) và thành phẩm (OQC).
- Phân tích lỗi sản phẩm bằng công cụ 7 QC Tools, 8D Report và đề xuất hành động khắc phục.
- Duy trì và đánh giá nội bộ hệ thống quản lý chất lượng ISO 9001.', '- Tốt nghiệp đại học khối Kỹ thuật (Cơ khí, Điện tử, Quản lý công nghiệp).
- Tối thiểu 1 năm kinh nghiệm QA/QC trong nhà máy sản xuất.
- Biết tiếng Nhật (JLPT N3+) hoặc tiếng Anh là điểm cộng lớn.', '- Xe đưa đón từ Hà Nội, trợ cấp ngoại ngữ và chuyên cần.
- Môi trường làm việc Nhật Bản chuẩn mực, thưởng 2 lần/năm.',
            'ONSITE', 'Bắc Ninh', 14000000, 22000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 9, 8, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý Chất lượng ISO 9001 / QA-QC') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Lean Manufacturing / Six Sigma / 5S') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Nhật (JLPT N3 / N2 / N1)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giải quyết vấn đề & Tư duy phản biện') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["quản lý chất lượng iso 9001 / qa-qc", "lean manufacturing / six sigma / 5s", "microsoft excel", "tiếng nhật (jlpt n3 / n2 / n1)", "giải quyết vấn đề & tư duy phản biện"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["Bắc Ninh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: embedded-pcb-engineer-viettel
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Viettel' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 10 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kỹ sư Thiết kế Phần cứng & Mạch Điện tử (PCB / Embedded)', 'embedded-pcb-engineer-viettel', 'Kỹ sư Điện tử Viễn thông', 'Middle', '- Thiết kế sơ đồ nguyên lý (schematic), layout mạch PCB đa lớp cho thiết bị viễn thông và IoT.
- Phối hợp lập trình firmware C/C++ kiểm thử phần cứng (bring-up, đo kiểm EMC/EMI).
- Lập hồ sơ kỹ thuật sản phẩm và hỗ trợ chuyển giao sản xuất hàng loạt.', '- Tốt nghiệp đại học ngành Điện tử – Viễn thông, Kỹ thuật Máy tính, Tự động hóa.
- Tối thiểu 2 năm kinh nghiệm thiết kế mạch PCB (Altium/OrCAD) và lập trình nhúng C/C++.
- Đọc hiểu datasheet tiếng Anh thành thạo.', '- Chế độ đãi ngộ và thưởng dự án công nghệ cao hàng đầu.
- Trang thiết bị phòng lab hiện đại, cơ hội tham gia dự án 5G/IoT quốc gia.',
            'ONSITE', 'Hà Nội', 22000000, 38000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 10, 8, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Thiết kế mạch PCB / Điện tử') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('C++') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('AutoCAD 2D') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giải quyết vấn đề & Tư duy phản biện') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["thiết kế mạch pcb / điện tử", "c++", "autocad 2d", "tiếng anh (giao tiếp / ielts / toeic)", "giải quyết vấn đề & tư duy phản biện"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: site-engineer-qs-coteccons
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Coteccons' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 11 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kỹ sư Giám sát Thi công & Bóc tách Khối lượng (QS)', 'site-engineer-qs-coteccons', 'Kỹ sư Xây dựng', 'Middle', '- Giám sát chất lượng, tiến độ và an toàn thi công các hạng mục kết cấu/hoàn thiện tại công trường.
- Bóc tách khối lượng, lập hồ sơ thanh quyết toán với chủ đầu tư và thầu phụ.
- Kiểm tra bản vẽ shopdrawing trên AutoCAD/Revit BIM.', '- Tốt nghiệp đại học ngành Xây dựng Dân dụng & Công nghiệp hoặc Kinh tế Xây dựng.
- Tối thiểu 2 năm kinh nghiệm giám sát công trình cao tầng hoặc làm QS.
- Thành thạo AutoCAD 2D/3D, biết Revit/BIM là lợi thế.', '- Phụ cấp công trường, ăn ở, thưởng tiến độ dự án.
- Bảo hiểm tai nạn cao cấp và cơ hội phát triển lên Chỉ huy phó/Chỉ huy trưởng.',
            'ONSITE', 'TP. Hồ Chí Minh', 18000000, 30000000, FALSE, 'VND',
            FALSE, 4, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 11, 9, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giám sát Thi công Xây dựng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Bóc tách khối lượng & Dự toán (QS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('AutoCAD 2D') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Revit') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('An toàn Lao động (HSE)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["giám sát thi công xây dựng", "bóc tách khối lượng & dự toán (qs)", "autocad 2d", "revit", "an toàn lao động (hse)"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: architect-bim-vinhomes
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Vinhomes' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 11 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kiến trúc sư Thiết kế Ý tưởng & Triển khai BIM (Revit)', 'architect-bim-vinhomes', 'Kiến trúc sư', 'Middle', '- Tham gia thiết kế ý tưởng, phối cảnh 3D và triển khai hồ sơ thiết kế kỹ thuật bằng Revit BIM.
- Phối hợp bộ môn kết cấu, MEP kiểm tra xung đột mô hình (clash detection).
- Đảm bảo thiết kế tuân thủ quy chuẩn xây dựng và thẩm mỹ dự án khu đô thị.', '- Tốt nghiệp Đại học Kiến trúc / Xây dựng chuyên ngành Kiến trúc.
- Thành thạo Revit/BIM, AutoCAD và 3ds Max/SketchUp.
- Có portfolio dự án nhà ở/khu đô thị thực tế.', '- Mức lương cạnh tranh, thưởng theo tiến độ bàn giao dự án.
- Môi trường chuyên nghiệp, ưu đãi dịch vụ hệ sinh thái Vingroup.',
            'ONSITE', 'Hà Nội', 20000000, 35000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 11, 9, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Revit') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('AutoCAD 2D') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('3ds Max') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Làm việc nhóm (Teamwork)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý thời gian & Sắp xếp công việc') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["revit", "autocad 2d", "3ds max", "làm việc nhóm (teamwork)", "quản lý thời gian & sắp xếp công việc"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: ui-ux-product-designer-haravan
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Haravan' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 15 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Product Designer (UI/UX Design – Figma)', 'ui-ux-product-designer-haravan', 'UI/UX Designer', 'Middle', '- Nghiên cứu hành vi người dùng, vẽ wireframe, user flow và thiết kế giao diện Web/Mobile App trên Figma.
- Xây dựng và duy trì Design System đồng nhất cho nền tảng bán hàng đa kênh.
- Thực hiện usability testing và phối hợp với đội kỹ sư kiểm soát chất lượng giao diện.', '- Tối thiểu 2 năm kinh nghiệm UI/UX hoặc Product Design cho sản phẩm SaaS/E-commerce.
- Thành thạo Figma (Auto Layout, Variants, Prototyping) và có Portfolio rõ quy trình tư duy thiết kế.', '- Làm việc Hybrid, môi trường sản phẩm công nghệ cởi mở.
- Review lương định kỳ, hỗ trợ khóa học thiết kế chuyên sâu.',
            'HYBRID', 'TP. Hồ Chí Minh', 20000000, 32000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 15, 10, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Figma') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('UI/UX Design') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Adobe Photoshop') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Làm việc nhóm (Teamwork)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giải quyết vấn đề & Tư duy phản biện') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["figma", "ui/ux design", "adobe photoshop", "làm việc nhóm (teamwork)", "giải quyết vấn đề & tư duy phản biện"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: graphic-motion-designer-yeah1
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Yeah1 Group' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 15 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Thiết kế Đồ họa & Dựng Video (Graphic / Motion)', 'graphic-motion-designer-yeah1', 'Graphic & Video Designer', 'Junior', '- Thiết kế ấn phẩm truyền thông social, key visual chiến dịch và banner quảng cáo.
- Dựng video ngắn (Reels/TikTok/YouTube Shorts) và hiệu ứng motion cơ bản.
- Phối hợp đội sáng tạo đảm bảo tiến độ và tính thẩm mỹ của nội dung.', '- Tối thiểu 1 năm kinh nghiệm thiết kế đồ họa và dựng video.
- Thành thạo Adobe Photoshop, Illustrator, Premiere Pro/CapCut (biết After Effects là điểm cộng).
- Gu thẩm mỹ hiện đại, bắt kịp xu hướng thị giác.', '- Môi trường giải trí – truyền thông năng động, thiết bị làm việc cấu hình cao.
- Thưởng dự án viral và phụ cấp ăn trưa.',
            'ONSITE', 'TP. Hồ Chí Minh', 13000000, 20000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '35 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '35 days',
            v_company_id, 15, 10, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Adobe Photoshop') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Adobe Illustrator') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Adobe Premiere Pro') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Adobe After Effects') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Canva & Thiết kế Social') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["adobe photoshop", "adobe illustrator", "adobe premiere pro", "adobe after effects", "canva & thiết kế social"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: ielts-teacher-vus
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'VUS' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 12 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Giáo viên Tiếng Anh IELTS / Giao tiếp (Full-time)', 'ielts-teacher-vus', 'Giáo viên Tiếng Anh', 'Junior', '- Giảng dạy các lớp IELTS và tiếng Anh giao tiếp theo khung chương trình chuẩn quốc tế.
- Theo dõi tiến độ học tập, chấm bài Writing/Speaking và phản hồi cá nhân hóa cho học viên.
- Tham gia sinh hoạt chuyên môn, cập nhật phương pháp giảng dạy và học liệu.', '- Có chứng chỉ IELTS 7.5+ (không kỹ năng nào dưới 6.5) và chứng chỉ giảng dạy TESOL/CELTA hoặc bằng Sư phạm Anh.
- Yêu nghề, truyền cảm hứng tốt và có ít nhất 1 năm kinh nghiệm đứng lớp.', '- Thu nhập theo giờ dạy hấp dẫn + thưởng duy trì học viên.
- Được tài trợ các khóa đào tạo chuyên môn quốc tế và bảo hiểm sức khỏe.',
            'ONSITE', 'TP. Hồ Chí Minh', 18000000, 30000000, FALSE, 'VND',
            FALSE, 5, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 12, 11, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giảng dạy IELTS / TOEIC') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kỹ năng Sư phạm & Giảng dạy') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Biên soạn Giáo trình & Học liệu') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giao tiếp & Thuyết trình') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["giảng dạy ielts / toeic", "kỹ năng sư phạm & giảng dạy", "tiếng anh (giao tiếp / ielts / toeic)", "biên soạn giáo trình & học liệu", "giao tiếp & thuyết trình"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: pharmacist-qa-dhg
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'DHG Pharma' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 13 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Dược sĩ Đảm bảo Chất lượng & Kiểm nghiệm (GMP / GSP)', 'pharmacist-qa-dhg', 'Dược sĩ QA/QC', 'Junior', '- Kiểm soát hồ sơ lô sản xuất, giám sát tuân thủ tiêu chuẩn GMP-WHO/EU-GMP và GSP.
- Thực hiện kiểm nghiệm nguyên liệu, bán thành phẩm và thành phẩm theo dược điển.
- Tham gia thẩm định quy trình sản xuất và điều tra sai lệch chất lượng.', '- Tốt nghiệp Đại học Dược chính quy (Dược sĩ Đại học).
- Nắm vững tiêu chuẩn GMP/GSP/GDP và các phương pháp phân tích hóa lý (HPLC, UV-Vis).
- Cẩn trọng, trung thực, đọc hiểu tài liệu chuyên ngành tiếng Anh.', '- Môi trường doanh nghiệp dược phẩm hàng đầu Việt Nam.
- Đầy đủ BHXH, bảo hiểm sức khỏe, thưởng Lễ Tết và hỗ trợ nhà ở.',
            'ONSITE', 'Cần Thơ', 14000000, 22000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 13, 12, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiêu chuẩn GMP / GSP / GDP Dược') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Nghiên cứu & Kiểm nghiệm Dược') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tư vấn Dược phẩm & Chăm sóc Y tế') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý Chất lượng ISO 9001 / QA-QC') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["tiêu chuẩn gmp / gsp / gdp dược", "nghiên cứu & kiểm nghiệm dược", "tư vấn dược phẩm & chăm sóc y tế", "quản lý chất lượng iso 9001 / qa-qc", "tiếng anh (giao tiếp / ielts / toeic)"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["Cần Thơ"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: hotel-operations-vinpearl
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Vinpearl' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 14 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Điều hành Tour & Dịch vụ Khách sạn 5 sao', 'hotel-operations-vinpearl', 'Chuyên viên Điều hành Du lịch', 'Junior', '- Tiếp nhận, điều phối booking phòng nghỉ, dịch vụ MICE và lịch trình trải nghiệm cho khách đoàn/khách lẻ.
- Phối hợp các bộ phận Tiền sảnh, F&B và Vận chuyển đảm bảo tiêu chuẩn dịch vụ 5 sao.
- Xử lý yêu cầu phát sinh và chăm sóc khách hàng quốc tế.', '- Tốt nghiệp Cao đẳng/Đại học ngành Quản trị Khách sạn, Du lịch hoặc Ngoại ngữ.
- Giao tiếp tiếng Anh lưu loát (biết thêm tiếng Hàn/Trung là lợi thế).
- Tác phong chuyên nghiệp, tận tâm với khách hàng.', '- Hỗ trợ bữa ăn theo ca, đồng phục, ký túc xá nhân viên và service charge hàng tháng.
- Ưu đãi nghỉ dưỡng trong toàn hệ thống Vinpearl.',
            'ONSITE', 'Đà Nẵng', 12000000, 19000000, FALSE, 'VND',
            FALSE, 4, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 14, 13, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tư duy dịch vụ (Service Mindset)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Chăm sóc khách hàng (CSKH)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giao tiếp & Thuyết trình') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Quản lý thời gian & Sắp xếp công việc') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["tư duy dịch vụ (service mindset)", "tiếng anh (giao tiếp / ielts / toeic)", "chăm sóc khách hàng (cskh)", "giao tiếp & thuyết trình", "quản lý thời gian & sắp xếp công việc"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["Đà Nẵng"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: corporate-legal-masan
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.name = 'Masan Group' LIMIT 1;
    IF v_company_id IS NULL THEN SELECT c.id, e.user_id INTO v_company_id, v_posted_by FROM companies c JOIN employers e ON e.company_id = c.id WHERE c.industry_id = 16 LIMIT 1; END IF;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Pháp chế Doanh nghiệp & Hợp đồng (In-house Legal)', 'corporate-legal-masan', 'Chuyên viên Pháp chế', 'Middle', '- Soạn thảo, rà soát và đàm phán hợp đồng thương mại, phân phối, mua bán và hợp tác kinh doanh (song ngữ Việt – Anh).
- Tư vấn tuân thủ pháp luật doanh nghiệp, đầu tư, sở hữu trí tuệ và lao động cho các đơn vị thành viên.
- Quản lý hồ sơ pháp lý và làm việc với cơ quan nhà nước, hãng luật khi cần.', '- Tốt nghiệp Đại học Luật (ưu tiên có chứng chỉ hành nghề Luật sư).
- Tối thiểu 2–3 năm kinh nghiệm pháp chế doanh nghiệp hoặc tại công ty luật.
- Tiếng Anh pháp lý xuất sắc, tư duy chặt chẽ và kỹ năng đàm phán tốt.', '- Thu nhập cạnh tranh, thưởng cuối năm hấp dẫn và bảo hiểm sức khỏe toàn diện.
- Tiếp xúc các giao dịch thương mại quy mô lớn tại tập đoàn hàng đầu.',
            'ONSITE', 'TP. Hồ Chí Minh', 22000000, 35000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 16, 14, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Pháp chế Doanh nghiệp & Soạn thảo Hợp đồng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Luật Lao động & Bảo hiểm xã hội') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh (Giao tiếp / IELTS / TOEIC)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giải quyết vấn đề & Tư duy phản biện') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Đàm phán & Chốt hợp đồng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["pháp chế doanh nghiệp & soạn thảo hợp đồng", "luật lao động & bảo hiểm xã hội", "tiếng anh (giao tiếp / ielts / toeic)", "giải quyết vấn đề & tư duy phản biện", "đàm phán & chốt hợp đồng"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-backend-java-spring-micro
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Senior Java Backend Developer (Spring Boot / Microservices)', 'fpt-u2-backend-java-spring-micro', 'Java Backend Developer', 'Senior', '- Phát triển hệ thống phần mềm quy mô doanh nghiệp cho khách hàng Nhật Bản và Âu Mỹ.
- Thiết kế kiến trúc Microservices, tối ưu hiệu năng API và cơ sở dữ liệu PostgreSQL.
- Review code, viết tài liệu thiết kế kỹ thuật và kèm cặp thành viên mới.', '- Tối thiểu 3 năm kinh nghiệm lập trình Java và Spring Boot.
- Thành thạo PostgreSQL, Redis, Docker và Apache Kafka.
- Tư duy lập trình hướng đối tượng và thiết kế hệ thống tốt.', '- Lương tháng 13, thưởng dự án, bảo hiểm FPT Care cho bản thân và gia đình.
- Hỗ trợ thi chứng chỉ AWS/Java và làm việc Hybrid linh hoạt.',
            'HYBRID', 'Hà Nội', 32000000, 52000000, FALSE, 'VND',
            FALSE, 4, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Java') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Spring Boot') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microservices') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('PostgreSQL') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Docker') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Apache Kafka') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["java", "spring boot", "microservices", "postgresql", "docker", "apache kafka"]'::jsonb, 'Senior', '["HYBRID"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-frontend-react-nextjs
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Frontend Developer (ReactJS / Next.js / TypeScript)', 'fpt-u2-frontend-react-nextjs', 'Frontend Developer', 'Middle', '- Xây dựng giao diện web tốc độ cao bằng ReactJS, Next.js và TypeScript.
- Tối ưu SEO, hiệu năng tải trang và trải nghiệm người dùng trên đa thiết bị.
- Phối hợp chặt chẽ với đội UI/UX và Backend hoàn thiện sản phẩm.', '- 2+ năm kinh nghiệm ReactJS, TypeScript và thành thạo Next.js.
- Có kinh nghiệm Tailwind CSS, quản lý state và gọi RESTful API.
- Biết viết unit test và sử dụng Git theo quy trình chuẩn.', '- Thu nhập hấp dẫn theo năng lực, xét tăng lương định kỳ hàng năm.
- Môi trường năng động tại campus Hòa Lạc / Cầu Giấy, có xe đưa đón.',
            'HYBRID', 'Hà Nội', 20000000, 34000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('ReactJS') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Next.js') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('TypeScript') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tailwind CSS') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('RESTful API') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Git') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["reactjs", "next.js", "typescript", "tailwind css", "restful api", "git"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-python-ai-llm-engineer
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'AI / NLP Engineer (Python / PyTorch / LLM)', 'fpt-u2-python-ai-llm-engineer', 'AI Engineer', 'Middle', '- Nghiên cứu và triển khai các ứng dụng LLM, RAG và hệ thống gợi ý ngữ nghĩa cho doanh nghiệp.
- Huấn luyện, tinh chỉnh mô hình NLP/PyTorch và đóng gói API bằng FastAPI + Docker.
- Đánh giá chất lượng mô hình và tối ưu tốc độ suy luận.', '- Tốt nghiệp CNTT, Khoa học Dữ liệu hoặc ngành liên quan.
- Thành thạo Python, PyTorch, NLP và có kinh nghiệm xây dựng ứng dụng LLM.
- Đọc hiểu bài báo khoa học tiếng Anh tốt.', '- Làm việc trên hạ tầng GPU hiện đại và các dự án AI thực tế cho khách hàng toàn cầu.
- Tài trợ tham gia hội thảo AI và học chứng chỉ quốc tế.',
            'HYBRID', 'Hà Nội', 28000000, 48000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Python') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Machine Learning') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('PyTorch') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('NLP') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('LLM / Generative AI') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('FastAPI') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["python", "machine learning", "pytorch", "nlp", "llm / generative ai", "fastapi"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-data-analyst-bi
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Phân tích Dữ liệu (SQL / Python / Power BI)', 'fpt-u2-data-analyst-bi', 'Data Analyst', 'Junior', '- Thu thập, làm sạch và phân tích dữ liệu vận hành dự án và hành vi người dùng.
- Xây dựng hệ thống báo cáo tự động bằng Power BI phục vụ Ban quản lý.
- Phối hợp các phòng ban đưa ra đề xuất tối ưu dựa trên dữ liệu.', '- Tối thiểu 1–2 năm kinh nghiệm vị trí Data Analyst.
- Thành thạo SQL, Python Pandas và Power BI.
- Kỹ năng trực quan hóa và trình bày báo cáo mạch lạc.', '- Lương thưởng cạnh tranh, đào tạo nội bộ chuyên sâu về Data Engineering & BI.
- Đầy đủ chế độ bảo hiểm sức khỏe FPT Care và du lịch hàng năm.',
            'ONSITE', 'Hà Nội', 16000000, 26000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SQL') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Python Pandas') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Power BI') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Data Visualization') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["sql", "python pandas", "power bi", "microsoft excel", "data visualization"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-devops-cloud-aws
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'DevOps / Cloud Engineer (AWS / Kubernetes / CI-CD)', 'fpt-u2-devops-cloud-aws', 'DevOps Engineer', 'Senior', '- Thiết kế, vận hành hạ tầng Cloud trên AWS bằng Terraform (Infrastructure as Code).
- Quản trị cụm Kubernetes, tối ưu pipeline CI/CD (GitLab CI / GitHub Actions).
- Thiết lập giám sát hệ thống, bảo mật và tự động hóa triển khai.', '- Tối thiểu 3 năm kinh nghiệm DevOps/SRE với AWS, Docker và Kubernetes.
- Thành thạo Linux, Terraform và viết script tự động hóa.
- Có chứng chỉ AWS Solutions Architect hoặc CKA là lợi thế.', '- Thưởng chứng chỉ Cloud, làm việc tại khu đô thị FPT Complex Đà Nẵng.
- Chế độ đãi ngộ tốt, hỗ trợ chuyển vùng cho ứng viên tỉnh khác.',
            'HYBRID', 'Đà Nẵng', 30000000, 50000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('AWS') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Docker') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kubernetes') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Terraform') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('CI/CD') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Linux') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["aws", "docker", "kubernetes", "terraform", "ci/cd", "linux"]'::jsonb, 'Senior', '["HYBRID"]'::jsonb, '["Đà Nẵng"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-qa-automation-playwright
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'QA Automation Engineer (Selenium / Playwright / API Testing)', 'fpt-u2-qa-automation-playwright', 'QA Automation Engineer', 'Middle', '- Phân tích yêu cầu, viết kịch bản kiểm thử và xây dựng framework Automation bằng Playwright/Selenium.
- Kiểm thử tự động REST API bằng Postman/RestAssured và tích hợp vào CI/CD.
- Báo cáo chất lượng sản phẩm trước mỗi đợt phát hành.', '- Tối thiểu 2 năm kinh nghiệm Automation Testing cho Web và API.
- Thành thạo JavaScript/TypeScript hoặc Java, quen thuộc quy trình Agile/Scrum.', '- Lương tháng 13, thưởng dự án và lộ trình lên QA Lead/Test Manager.
- Môi trường làm việc quốc tế, văn hóa cởi mở.',
            'HYBRID', 'TP. Hồ Chí Minh', 18000000, 30000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Automation Testing') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Playwright') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Selenium') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('API Testing') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Postman') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('CI/CD') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["automation testing", "playwright", "selenium", "api testing", "postman", "ci/cd"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-mobile-flutter-dev
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Mobile Developer (Flutter / Dart / Firebase)', 'fpt-u2-mobile-flutter-dev', 'Mobile Developer', 'Middle', '- Phát triển ứng dụng di động đa nền tảng iOS/Android bằng Flutter cho khách hàng quốc tế.
- Tối ưu hiệu năng animation, bộ nhớ và xử lý đồng bộ dữ liệu offline.
- Phát hành và bảo trì ứng dụng trên App Store và Google Play.', '- Tối thiểu 2 năm kinh nghiệm lập trình Flutter (Bloc/Riverpod/Provider).
- Đã có ít nhất 2 ứng dụng thực tế trên App Store hoặc Google Play.', '- Cấp thiết bị test iOS/Android, thưởng hoàn thành release.
- Bảo hiểm FPT Care và chế độ làm việc Hybrid.',
            'HYBRID', 'TP. Hồ Chí Minh', 22000000, 36000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Flutter') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('RESTful API') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Git') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('iOS Native') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'LOW') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Android Native') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'LOW') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["flutter", "restful api", "git", "ios native", "android native"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-business-analyst-it
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'IT Business Analyst (BA Phần mềm)', 'fpt-u2-business-analyst-it', 'Business Analyst', 'Middle', '- Làm việc trực tiếp với khách hàng thu thập nghiệp vụ, phân tích quy trình và viết SRS/User Story.
- Vẽ sơ đồ luồng nghiệp vụ (BPMN, UML, Wireframe) và làm rõ yêu cầu cho đội phát triển.
- Hỗ trợ kiểm thử chấp nhận người dùng (UAT) và bàn giao hệ thống.', '- Tối thiểu 2 năm kinh nghiệm IT Business Analyst.
- Thành thạo viết tài liệu đặc tả, sử dụng JIRA/Confluence và truy vấn SQL cơ bản.
- Tiếng Anh giao tiếp và đọc viết tài liệu tốt.', '- Cơ hội onsite ngắn hạn tại Singapore, Nhật Bản, Châu Âu.
- Thưởng dự án hấp dẫn và đào tạo chứng chỉ CBAP/PMI-PBA.',
            'HYBRID', 'Hà Nội', 20000000, 35000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Business Analysis (BA)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SQL') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('JIRA') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Agile / Scrum') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh giao tiếp') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["business analysis (ba)", "sql", "jira", "agile / scrum", "tiếng anh giao tiếp"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-ui-ux-designer
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'UI/UX Product Designer (Figma / Design System)', 'fpt-u2-ui-ux-designer', 'UI/UX Designer', 'Middle', '- Nghiên cứu người dùng, xây dựng user flow, wireframe và thiết kế giao diện sản phẩm Web/App trên Figma.
- Phát triển và chuẩn hóa Design System cho hệ sinh thái ứng dụng doanh nghiệp.
- Phối hợp đội Frontend đảm bảo sản phẩm triển khai đúng thiết kế.', '- Tối thiểu 2 năm kinh nghiệm thiết kế UI/UX cho sản phẩm phần mềm.
- Thành thạo Figma, có Portfolio thể hiện tư duy giải quyết vấn đề rõ ràng.', '- Không gian làm việc sáng tạo, cấp màn hình đồ họa chuẩn màu.
- Đầy đủ chế độ phúc lợi FPT và ngày nghỉ phép ưu đãi.',
            'HYBRID', 'Hà Nội', 18000000, 30000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 15, 10, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Figma') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('UI Design') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('UX Research') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Design System') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Wireframing & Prototyping') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["figma", "ui design", "ux research", "design system", "wireframing & prototyping"]'::jsonb, 'Middle', '["HYBRID"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-dotnet-fullstack
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Fullstack Developer (C# / .NET / Angular)', 'fpt-u2-dotnet-fullstack', 'Fullstack Developer', 'Middle', '- Phát triển và nâng cấp hệ thống quản trị doanh nghiệp trên nền tảng ASP.NET Core và Angular.
- Thiết kế API, tối ưu truy vấn SQL Server và triển khai lên Microsoft Azure.
- Tham gia ước lượng khối lượng công việc và tối ưu chất lượng mã nguồn.', '- Tối thiểu 2 năm kinh nghiệm C#/.NET Core và Angular/TypeScript.
- Thành thạo SQL Server, Entity Framework và hiểu biết về Azure Cloud.', '- Môi trường làm việc chuyên nghiệp tại FPT Complex Đà Nẵng.
- Lương thưởng hấp dẫn, hỗ trợ khóa học và chứng chỉ Microsoft.',
            'ONSITE', 'Đà Nẵng', 22000000, 36000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('C#') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('.NET') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('ASP.NET Core') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Angular') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SQL Server') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Azure') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["c#", ".net", "asp.net core", "angular", "sql server", "azure"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Đà Nẵng"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-it-recruiter-ta
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Tuyển dụng CNTT (IT Recruiter / Talent Acquisition)', 'fpt-u2-it-recruiter-ta', 'IT Recruiter', 'Junior', '- Triển khai tuyển dụng các vị trí lập trình viên, AI, Data, QA và PM cho các đơn vị phần mềm.
- Chủ động tìm kiếm nguồn ứng viên qua LinkedIn, mạng lưới cộng đồng IT và hệ thống Talent Pool.
- Phối hợp phỏng vấn, đàm phán offer và chăm sóc ứng viên trong giai đoạn onboarding.', '- Tối thiểu 1 năm kinh nghiệm tuyển dụng IT hoặc Headhunting.
- Hiểu biết cơ bản về công nghệ/vị trí IT, kỹ năng giao tiếp và đàm phán tốt.', '- Lương cứng + thưởng nóng theo từng vị trí tuyển thành công.
- Môi trường nhân sự năng động, lộ trình phát triển rõ ràng.',
            'ONSITE', 'Hà Nội', 14000000, 24000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '40 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '40 days',
            v_company_id, 7, 6, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('IT Recruitment') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Headhunting') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Employer Branding') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Giao tiếp & Thuyết trình') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh giao tiếp') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["it recruitment", "headhunting", "employer branding", "giao tiếp & thuyết trình", "tiếng anh giao tiếp"]'::jsonb, 'Junior', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-b2b-sales-it-solutions
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Kinh doanh Giải pháp CNTT B2B (Account Executive)', 'fpt-u2-b2b-sales-it-solutions', 'B2B Account Executive', 'Middle', '- Khai thác và phát triển tập khách hàng doanh nghiệp có nhu cầu chuyển đổi số, Cloud và AI.
- Phối hợp đội Pre-sales xây dựng đề xuất giải pháp, thuyết trình và chốt hợp đồng.
- Quản lý quan hệ khách hàng lớn và mở rộng doanh thu định kỳ.', '- Tối thiểu 2 năm kinh nghiệm B2B Sales lĩnh vực CNTT, phần mềm hoặc giải pháp doanh nghiệp.
- Kỹ năng thuyết trình, đàm phán và quản lý cơ hội bán hàng trên CRM tốt.', '- Thu nhập hấp dẫn gồm lương cứng + hoa hồng theo doanh số hợp đồng.
- Cơ hội tiếp xúc lãnh đạo cấp cao các tập đoàn lớn trong và ngoài nước.',
            'ONSITE', 'TP. Hồ Chí Minh', 20000000, 45000000, FALSE, 'VND',
            FALSE, 3, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 5, 2, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('B2B Sales') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tư vấn giải pháp B2B') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Key Account Management') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Đàm phán & Chốt hợp đồng') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Salesforce CRM') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["b2b sales", "tư vấn giải pháp b2b", "key account management", "đàm phán & chốt hợp đồng", "salesforce crm"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["TP. Hồ Chí Minh"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-digital-marketing
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Chuyên viên Digital Marketing (SEO / Google Ads / Content)', 'fpt-u2-digital-marketing', 'Digital Marketing', 'Junior', '- Lập kế hoạch và tối ưu chiến dịch SEO, Google Ads, LinkedIn Ads thu hút khách hàng B2B và ứng viên.
- Theo dõi hiệu quả chuyển đổi trên Google Analytics (GA4) và đề xuất cải thiện landing page.
- Phối hợp viết nội dung truyền thông công nghệ và tổ chức webinar/sự kiện.', '- Tối thiểu 1–2 năm kinh nghiệm Digital Marketing, am hiểu SEO và Google Ads.
- Thành thạo GA4, có khả năng phân tích số liệu và viết nội dung tốt.', '- Thưởng KPI theo quý, môi trường công nghệ cởi mở và sáng tạo.
- Hỗ trợ đào tạo kỹ năng Growth Marketing và MarTech.',
            'HYBRID', 'Hà Nội', 14000000, 22000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '35 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '35 days',
            v_company_id, 3, 3, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Digital Marketing') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SEO') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Google Ads') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Google Analytics (GA4)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Content Marketing') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["digital marketing", "seo", "google ads", "google analytics (ga4)", "content marketing"]'::jsonb, 'Junior', '["HYBRID"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-general-accountant
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Kế toán Tổng hợp & Dự án (General Accountant)', 'fpt-u2-general-accountant', 'Kế toán Tổng hợp', 'Middle', '- Kiểm soát hạch toán doanh thu, chi phí dự án phần mềm và đối chiếu công nợ khách hàng/nhà cung cấp.
- Lập báo cáo tài chính, báo cáo thuế định kỳ và phối hợp kiểm toán cuối năm.
- Theo dõi ngân sách dự án trên hệ thống ERP.', '- Tốt nghiệp đại học ngành Kế toán – Kiểm toán.
- Tối thiểu 2 năm kinh nghiệm Kế toán tổng hợp, thành thạo Excel nâng cao.
- Có kinh nghiệm sử dụng SAP/ERP hoặc MISA là lợi thế.', '- Môi trường tập đoàn minh bạch, đóng BHXH đầy đủ và bảo hiểm FPT Care.
- Lương tháng 13, thưởng Lễ Tết và ngày nghỉ phép theo quy định.',
            'ONSITE', 'Hà Nội', 16000000, 25000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '45 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '45 days',
            v_company_id, 6, 5, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kế toán tổng hợp') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Kế toán thuế') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Lập Báo cáo Tài chính (VAS)') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Microsoft Excel') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('SAP ERP') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'MEDIUM') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["kế toán tổng hợp", "kế toán thuế", "lập báo cáo tài chính (vas)", "microsoft excel", "sap erp"]'::jsonb, 'Middle', '["ONSITE"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

    -- Job: fpt-u2-project-manager-scrum
    v_company_id := NULL; v_posted_by := NULL; v_job_id := NULL;
    SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers WHERE user_id = 2 LIMIT 1;
    IF v_company_id IS NULL THEN SELECT company_id, user_id INTO v_company_id, v_posted_by FROM employers ORDER BY id LIMIT 1; END IF;
    IF v_company_id IS NOT NULL THEN
        INSERT INTO jobs (
            title, slug, position, level, description, requirements, benefits,
            work_mode, location, min_salary, max_salary, salary_negotiable, currency,
            is_remote, vacancies, deadline, status, view_count, application_count,
            published_at, created_at, updated_at, expired_at,
            company_id, industry_id, category_id, posted_by, nlp_status
        ) VALUES (
            'Quản lý Dự án Phần mềm (IT Project Manager / Scrum Master)', 'fpt-u2-project-manager-scrum', 'IT Project Manager', 'Senior', '- Quản lý toàn diện phạm vi, tiến độ, chất lượng, ngân sách và rủi ro của dự án phần mềm quy mô 15–30 thành viên.
- Điều phối quy trình Agile/Scrum, làm việc trực tiếp với khách hàng quốc tế.
- Báo cáo trạng thái dự án cho Ban lãnh đạo và dẫn dắt đội ngũ hoàn thành mục tiêu.', '- Tối thiểu 3 năm kinh nghiệm quản lý dự án phần mềm (ưu tiên có chứng chỉ PMP hoặc PSM/CSM).
- Tiếng Anh giao tiếp lưu loát, kỹ năng quản lý các bên liên quan và xử lý rủi ro xuất sắc.', '- Thu nhập và thưởng dự án thuộc top thị trường.
- Lộ trình lên Program Manager / Delivery Manager cùng nhiều phúc lợi tập đoàn.',
            'HYBRID', 'Hà Nội', 35000000, 55000000, FALSE, 'VND',
            FALSE, 2, (CURRENT_DATE + INTERVAL '50 days')::DATE, 'ACTIVE', 0, 0,
            NOW(), NOW(), NOW(), NOW() + INTERVAL '50 days',
            v_company_id, 1, 1, v_posted_by, 'DONE'
        ) ON CONFLICT (slug) DO NOTHING RETURNING id INTO v_job_id;
        IF v_job_id IS NOT NULL THEN
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('PMP / Quản lý dự án') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Agile / Scrum') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Stakeholder Management') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('JIRA') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            SELECT id INTO v_skill_id FROM skills WHERE LOWER(name) = LOWER('Tiếng Anh giao tiếp') LIMIT 1;
            IF v_skill_id IS NOT NULL THEN INSERT INTO job_skills (job_id, skill_id, importance_level) VALUES (v_job_id, v_skill_id, 'HIGH') ON CONFLICT (job_id, skill_id) DO NOTHING; END IF;
            INSERT INTO job_norms (job_id, skills_norm, experience_level, work_modes_norm, locations_norm, model_version, processed_at, updated_at) VALUES (v_job_id, '["pmp / quản lý dự án", "agile / scrum", "stakeholder management", "jira", "tiếng anh giao tiếp"]'::jsonb, 'Senior', '["HYBRID"]'::jsonb, '["Hà Nội"]'::jsonb, 'catalog-seed', NOW(), NOW()) ON CONFLICT (job_id) DO NOTHING;
        END IF;
    END IF;

END $$;
