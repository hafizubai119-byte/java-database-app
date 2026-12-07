CREATE TABLE IF NOT EXISTS employees (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name  VARCHAR(100)  NOT NULL,
  email      VARCHAR(120)  NOT NULL UNIQUE,
  department VARCHAR(60)   NOT NULL,
  job_title  VARCHAR(80)   NOT NULL,
  salary     DECIMAL(10,2) NOT NULL,
  hired_on   DATE          NOT NULL
);
