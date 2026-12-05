-- Optional: run against lab3_db as lab_user. The Postman collection also
-- creates its own independent test records; these are not required for it.
BEGIN;
WITH employee AS (
    INSERT INTO users(name,email) VALUES ('Тестовый разработчик','demo-seed@test.local')
    ON CONFLICT (email) DO UPDATE SET name=EXCLUDED.name RETURNING id
), product AS (
    INSERT INTO software_product(name,responsible_user_id,current_version,status)
    SELECT 'Тестовый продукт',id,'1.0.0','IN_DEVELOPMENT' FROM employee RETURNING id
), task AS (
    INSERT INTO development_task(product_id,assignee_id,version,status)
    SELECT product.id,employee.id,'2.0.0','TODO' FROM product CROSS JOIN employee RETURNING id
), release AS (
    INSERT INTO product_release(product_id,version_number,status,release_date)
    SELECT id,'2.0.0','DRAFT',CURRENT_TIMESTAMP FROM product RETURNING id
)
INSERT INTO release_check(release_id,check_name,is_mandatory,result)
SELECT release.id,checks.name,true,'PENDING'
FROM release CROSS JOIN (VALUES ('Проверка кода'),('Проверка на вирусы'),('Проверка UI')) AS checks(name);
COMMIT;
