insert into categories (id, name, parent_id) values (1, 'Phones', null) on conflict (id) do nothing;
insert into categories (id, name, parent_id) values (2, 'Electronics', null) on conflict (id) do nothing;
insert into categories (id, name, parent_id) values (3, 'Clothing', null) on conflict (id) do nothing;
insert into categories (id, name, parent_id) values (4, 'Home', null) on conflict (id) do nothing;
insert into categories (id, name, parent_id) values (5, 'Books', null) on conflict (id) do nothing;
insert into categories (id, name, parent_id) values (0, 'Other', null) on conflict (id) do nothing;

select setval(pg_get_serial_sequence('categories', 'id'), (select max(id) from categories));
