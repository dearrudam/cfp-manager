CREATE TABLE users (
    id uuid PRIMARY KEY,
    name varchar(255) NOT NULL,
    email varchar(255) NOT NULL,
    password_hash varchar(100) NOT NULL,
    bio varchar(1000)
);

CREATE UNIQUE INDEX users_email_unique ON users (email);

CREATE TABLE user_roles (
    user_id uuid NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role varchar(20) NOT NULL,
    PRIMARY KEY (user_id, role)
);
