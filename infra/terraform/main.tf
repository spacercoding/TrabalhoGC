resource "docker_network" "gc_network" {
  name = "gc_network"
}

resource "docker_volume" "postgres_data" {
  name = "postgres_data_gc"
}

resource "docker_image" "postgres" {
  name         = "postgres:16"
  keep_locally = true
}

resource "docker_container" "postgres" {
  name  = "trabalhogc-postgres-1"
  image = docker_image.postgres.image_id

  networks_advanced {
    name = docker_network.gc_network.name
    aliases = ["postgres"]
  }

  ports {
    internal = 5432
    external = var.db_external_port
  }

  env = [
    "POSTGRES_DB=${var.db_name}",
    "POSTGRES_USER=${var.db_user}",
    "POSTGRES_PASSWORD=${var.db_password}"
  ]

  volumes {
    volume_name    = docker_volume.postgres_data.name
    container_path = "/var/lib/postgresql/data"
  }

  healthcheck {
    test         = ["CMD-SHELL", "pg_isready -U ${var.db_user} -d ${var.db_name}"]
    interval     = "5s"
    timeout      = "5s"
    retries      = 5
    start_period = "10s"
  }

  restart = "unless-stopped"
}

resource "docker_image" "app" {
  name         = "trabalhogc-app:latest"
  keep_locally = true
}

resource "docker_container" "app" {
  name  = "trabalhogc-app-1"
  image = docker_image.app.image_id

  depends_on = [docker_container.postgres]

  networks_advanced {
    name = docker_network.gc_network.name
  }

  ports {
    internal = 8080
    external = var.app_port
  }

  env = [
    "DB_HOST=postgres",
    "DB_PORT=5432",
    "DB_NAME=${var.db_name}",
    "DB_USER=${var.db_user}",
    "DB_PASSWORD=${var.db_password}"
  ]

  restart = "unless-stopped"
}
