create table accounts (
    id uuid primary key,
    owner_name varchar(120) not null,
    document varchar(14) not null unique,
    balance numeric(19, 2) not null default 0,
    created_at timestamp with time zone not null,
    version bigint not null default 0,
    constraint accounts_balance_non_negative check (balance >= 0)
);

create table transactions (
    id uuid primary key,
    source_account_id uuid references accounts(id),
    destination_account_id uuid references accounts(id),
    type varchar(20) not null,
    amount numeric(19, 2) not null,
    created_at timestamp with time zone not null,
    constraint transactions_amount_positive check (amount > 0)
);

create index idx_transactions_source on transactions(source_account_id, created_at desc);
create index idx_transactions_destination on transactions(destination_account_id, created_at desc);
