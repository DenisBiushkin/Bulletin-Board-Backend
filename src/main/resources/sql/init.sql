

create schema IF NOT EXISTS bulletin_board ;

drop table bulletin_board.users;

create table bulletin_board.users(
    id BIGSERIAL PRIMARY KEY,
    --TODO навесить индекс
    keycloak_id  VARCHAR(255) NOT NULL ,
    name VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    --TODO убрать до прода
    password_hash VARCHAR(255) not null,
    email VARCHAR(64),
    phone VARCHAR(64),
    role VARCHAR(20) DEFAULT 'USER', -- USER, ADMIN
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    avatar_url VARCHAR(500)
);

drop table bulletin_board.categories;

--Adjacency List
--Materialized Path
--Мигрировать потoм на Nested Sets
drop  table bulletin_board.categories cascade ;

create table bulletin_board.categories(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) not null,
    --Adjacency List
    parent_id BIGINT REFERENCES bulletin_board.categories(id),
    --ntтехническая суть
    entity_types_id Bigint not null references bulletin_board.entity_types(id),
    leaf BOOLEAN not null,
    --Materialized Path
    path Text not null ,
    slug VARCHAR(255) not null ,
    level INTEGER not null DEFAULT 1,
    sort_order INTEGER not null ,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (slug,parent_id)--
);
CREATE INDEX idx_category_parent_id ON bulletin_board.categories(parent_id);

create table bulletin_board.advertisements(
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES bulletin_board.users(id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES bulletin_board.categories(id),
    title VARCHAR(128) NOT NULL,
    description TEXT,
    price DECIMAL(10,2),--10 знаков 8 целое и 2 после запятой
    status VARCHAR(20) DEFAULT 'ACTIVE', -- ACTIVE, CLOSED, DELETED
    views_count INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

create table bulletin_board.files(
    id BIGSERIAL PRIMARY KEY,
    created_id BIGSERIAL references bulletin_board.users(id) not null,
    file_name VARCHAR(500) not null,
    original_name VARCHAR(256) not null,
    mime_type VARCHAR(128) not null,
    --косяк имел ввиду тип тип содержимого а уже потом к какой сущности
    entity_type VARCHAR(128) not null,--к какой таблице чтобы не делать пустые many-to-many
    size BIGINT not null,
    url VARCHAR(500),
    created_at timestamp not null
);

--потом переделать в separete entity
create table bulletin_board.advertisement_files(
    id BIGSERIAL PRIMARY KEY,
    advert_id BIGSERIAL REFERENCES bulletin_board.advertisements(id) not null,
    files_id  BIGSERIAL REFERENCES bulletin_board.files(id) not null,
    position INTEGER NOT NULL
);
drop table bulletin_board.attributes;

--характеристики(атрибуты)
--TODO сделать кэш
-- SEQUENCE_4
create table bulletin_board.attributes(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(128) not null,--тот же slug
    label VARCHAR(128) not null,
    type VARCHAR(128) not null,
    config jsonb not null,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    --TODO unique constrains
);

drop table bulletin_board.categories_attributes;
--связываем категории и их характеристики
create table bulletin_board.categories_attributes(
    id bigserial primary key,
    category_id BIGINT NOT NULL  references bulletin_board.categories(id) ON DELETE CASCADE,
    attribute_id BIGINT NOT NULL  references bulletin_board.attributes(id) ON DELETE CASCADE,
    required boolean not null,
    filterable boolean not null,
    editable boolean not null,
    sort_order integer not null,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    --TODO unique constrains
);

--id | path | name | type без SELFREFERENCE
--TODO сделать кэш
drop table bulletin_board.dictionary_entries;
-- SEQUENCE_3
create table bulletin_board.dictionary_entries(
    id bigserial primary key,
    --parent_id подумать добавлять ли
    entity_type_id BIGINT Not Null references bulletin_board.entity_types(id),
    path VARCHAR(255),
    name varchar(128) not null,
    dictionary_type_id BIGINT not null references bulletin_board.dictionary_entries_type(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- SEQUENCE_2
create table bulletin_board.dictionary_entries_type(
    id bigserial primary key,
    name VARCHAR(255) not null unique,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- SEQUENCE_1
create table bulletin_board.entity_types(
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) not null
);

--Посмотрим что из этого выйдет
--Конкретные значения атрибутов в объявлениях
drop table bulletin_board.advertisement_attribute_values;

create table bulletin_board.advertisement_attribute_values (
 id bigserial primary key,
 advertisement_id bigint references bulletin_board.advertisements(id),
--переименовать в SCHEMA
 attribute_id bigint references bulletin_board.attributes(id),

-- Для SELECT и REFERENCE (Dictionary)
 dictionary_value_id bigint references bulletin_board.dictionary_entries(id),

-- Для RANGE (числовые значения для фильтрации > <)
 num_value numeric,

-- Для TEXT (редко используется для фильтрации, обычно для инфо)
 raw_value text,

 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
--advertisement_attribute_values





CREATE TABLE bulletin_board.comments (
  id BIGSERIAL PRIMARY KEY,
  advertisement_id BIGINT NOT NULL REFERENCES bulletin_board.advertisements(id) ON DELETE CASCADE,
  user_id BIGINT NOT NULL REFERENCES bulletin_board.users(id) ON DELETE CASCADE,
  content TEXT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE bulletin_board.user_favorites (
id BIGSERIAL PRIMARY KEY,
user_id BIGINT NOT NULL REFERENCES bulletin_board.users(id) ON DELETE CASCADE,
advertisement_id BIGINT NOT NULL REFERENCES bulletin_board.advertisements(id) ON DELETE CASCADE,
added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
--чтобы один юзер не лайкал одно объявление дважды
CONSTRAINT unique_user_advertisement UNIQUE (user_id, advertisement_id)
);

