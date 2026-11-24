output "app_url" {
  description = "URL para acessar a aplicação web"
  value       = "http://localhost:${var.app_port}"
}

output "db_external_endpoint" {
  description = "Endpoint externo para conexão direta ao PostgreSQL"
  value       = "localhost:${var.db_external_port}"
}

output "network_name" {
  description = "Nome da rede Docker provisionada"
  value       = docker_network.gc_network.name
}

output "volume_name" {
  description = "Nome do volume persistente de dados provisionado"
  value       = docker_volume.postgres_data.name
}
