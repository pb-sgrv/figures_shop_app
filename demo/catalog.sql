-- Run manually after Spring has created the PostgreSQL tables.
-- Prices (RUB), descriptions and inventory are illustrative.
BEGIN;
INSERT INTO country (country_name) VALUES
    ('Россия'), ('Беларусь'), ('Китай'), ('Япония'), ('США'),
    ('Южная Корея'), ('Бразилия')
ON CONFLICT (country_name) DO NOTHING;

-- Registration looks up cities by name, not by country and name.
WITH locations(country_name, cities) AS (VALUES
    ('Россия', ARRAY[
        'Москва', 'Санкт-Петербург', 'Новосибирск', 'Екатеринбург', 'Казань',
        'Нижний Новгород', 'Красноярск', 'Челябинск', 'Самара', 'Уфа',
        'Ростов-на-Дону', 'Краснодар', 'Омск', 'Воронеж', 'Пермь',
        'Волгоград', 'Калининград', 'Владивосток', 'Иркутск', 'Сочи'
    ]),
    ('Беларусь', ARRAY[
        'Минск', 'Гомель', 'Гродно', 'Брест', 'Витебск', 'Могилёв',
        'Бобруйск', 'Барановичи'
    ])
)
INSERT INTO city (city_name, country_id)
SELECT location.name, c.country_id
FROM locations l
JOIN country c ON c.country_name = l.country_name
CROSS JOIN LATERAL unnest(l.cities) AS location(name)
WHERE NOT EXISTS (SELECT 1 FROM city WHERE city_name = location.name);

INSERT INTO category (cat_name) VALUES ('Фантастика'), ('Фэнтези')
ON CONFLICT (cat_name) DO NOTHING;

INSERT INTO manufacturer (man_name)
SELECT 'Action Mania Studio' WHERE NOT EXISTS (SELECT 1 FROM manufacturer WHERE man_name = 'Action Mania Studio');

CREATE TEMP TABLE demo_catalog ON COMMIT DROP AS
SELECT * FROM (VALUES
    ('Фантастика', 'Brass Tide', 15900, 5,
     'Глубоководный автомат с янтарным иллюминатором, латунными заклёпками и двумя захватами.'),
    ('Фантастика', 'Nova Dash', 16900, 4,
     'Воздушная курьерка с реактивным ранцем и механическими крыльями. Фигурка в динамичной позе на взлёте.'),
    ('Фантастика', 'Orbit Iris', 28900, 3,
     'Исследовательница орбиты в сиреневом скафандре. На ладони парит миниатюрный спутник.'),
    ('Фэнтези', 'Verdant Oath', 34900, 2,
     'Страж древней рощи в изумрудных доспехах с золотой короной и плащом из листьев.'),
    ('Фэнтези', 'Ember Veil', 24900, 6,
     'Странник пустыни в резной маске. Алый шарф развевается за спиной, в руке изогнутый клинок.'),
    ('Фэнтези', 'Atlas Nocturne', 29900, 3,
     'Звездочёт с золотым посохом и созвездиями на мантии. Поля шляпы украшены полумесяцем.')
) AS items(category_name, title, price, stock, description);

INSERT INTO product (prod_name, price, stock, description, man_id)
SELECT title, price, stock, description, (SELECT min(man_id) FROM manufacturer WHERE man_name = 'Action Mania Studio')
FROM demo_catalog d
WHERE NOT EXISTS (SELECT 1 FROM product WHERE prod_name = d.title);

INSERT INTO product_category (cat_id, prod_id)
SELECT c.cat_id, p.prod_id FROM demo_catalog d
JOIN category c ON c.cat_name = d.category_name
JOIN product p ON p.prod_name = d.title
WHERE NOT EXISTS (
    SELECT 1 FROM product_category pc WHERE pc.cat_id = c.cat_id AND pc.prod_id = p.prod_id
);
COMMIT;
