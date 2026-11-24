variable "db_name" {
  description = "Nome do banco de dados PostgreSQL"
  type        = string
  default     = "banco_TrabalhoGC"
}

variable "db_user" {
  description = "Usuário do banco de dados PostgreSQL"
  type        = string
  default     = "postgres"
}

variable "db_password" {
  description = "Senha do banco de dados PostgreSQL"
  type        = string
  default     = "2006#"
  sensitive   = true
}

variable "app_port" {
  description = "Porta externa exposta para a aplicação Spring Boot"
  type        = number
  default     = 8080
}

variable "db_external_port" {
  description = "Porta externa exposta para o banco de dados PostgreSQL"
  type        = number
  default     = 5433
}
