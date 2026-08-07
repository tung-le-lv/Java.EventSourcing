CREATE TABLE customer_read_models
(
    id               text                     NOT NULL,
    first_name       character varying(100)   NOT NULL,
    last_name        character varying(100),
    phone_number     text                     NOT NULL,
    email            character varying(100)   NOT NULL,
    address          character varying(200)   NOT NULL,
    billing_address  character varying(200),
    date_of_birth    date,
    created_at       timestamp with time zone,
    modified_at      timestamp with time zone,
    deleted_at       timestamp with time zone,
    action_user_id   text,
    CONSTRAINT pk_customer_read_models PRIMARY KEY (id)
);
