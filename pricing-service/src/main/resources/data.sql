MERGE INTO products AS p
USING (VALUES
    ('1', 'Klaviatuur', 50.00),
    ('2', 'Hiir', 25.00),
    ('3', 'Monitor', 200.00)
) AS seed(id, name, price)
ON p.id = seed.id
WHEN NOT MATCHED THEN
    INSERT (id, name, price) VALUES (seed.id, seed.name, seed.price);
