

create schema IF NOT EXISTS bulletin_board ;

drop table bulletin_board.users;

create table bulletin_board.users(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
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
    --Materialized Path
    path Text not null ,
    slug VARCHAR(255) not null ,
    level INTEGER not null DEFAULT 1,
    sort_order INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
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

CREATE TABLE bulletin_board.comments (
  id BIGSERIAL PRIMARY KEY,
  advertisement_id BIGINT NOT NULL REFERENCES bulletin_board.advertisements(id) ON DELETE CASCADE,
  user_id BIGINT NOT NULL REFERENCES bulletin_board.users(id) ON DELETE CASCADE,
  content TEXT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

