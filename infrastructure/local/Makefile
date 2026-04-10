# ================================================================
# Makefile — Local dev stack
# Kafka (KRaft) + PostgreSQL + pgAdmin + Kafka UI
#
# Usage:
#   make up          — start all services
#   make down        — stop all services
#   make restart     — full stop + start
#   make logs        — tail all logs
#   make ps          — show running containers
#   make clean       — stop + remove volumes (DELETES ALL DATA)
# ================================================================

COMPOSE = docker compose
COMPOSE_FILE = docker-compose.yml

.PHONY: up down restart logs logs-kafka logs-postgres ps \
        clean kafka-topics kafka-shell postgres-shell help

# Lifecycle ------------------------------------------------------------------------------------------------------------

## Start all services in background
up:
	$(COMPOSE) -f $(COMPOSE_FILE) up -d
	@echo ""
	@echo "  Services started:"
	@echo "  Kafka broker    → localhost:9094"
	@echo "  Kafka UI        → http://localhost:8088  (admin / admin)"
	@echo "  PostgreSQL      → localhost:5432         (postgres / postgres)"
	@echo "  pgAdmin         → http://localhost:5050  (v@m.com / postgres)"
	@echo ""

rebuild_order_service:
	$(COMPOSE) -f $(COMPOSE_FILE) up -d --build order-service
	@echo ""
	@echo "  Services rebuild:"

## Stop all services (keeps volumes)
down:
	$(COMPOSE) -f $(COMPOSE_FILE) down

## Full stop + start
restart: down up

## Stop all services AND delete all volumes (DELETES ALL DATA)
clean:
	@echo "WARNING: This will delete all data (volumes). Press Ctrl+C to cancel..."
	@sleep 3
	$(COMPOSE) -f $(COMPOSE_FILE) down -v --remove-orphans

# Observability --------------------------------------------------------------------------------------------------------

## Tail logs from all services
logs:
	$(COMPOSE) -f $(COMPOSE_FILE) logs -f

## Tail Kafka logs only
logs-kafka:
	$(COMPOSE) -f $(COMPOSE_FILE) logs -f kafka

## Tail PostgreSQL logs only
logs-postgres:
	$(COMPOSE) -f $(COMPOSE_FILE) logs -f postgres

## Show status of all containers
ps:
	$(COMPOSE) -f $(COMPOSE_FILE) ps

# Kafka Utilities ------------------------------------------------------------------------------------------------------

## List all Kafka topics
kafka-topics:
	docker exec -it kafka /opt/kafka/bin/kafka-topics.sh \
		--bootstrap-server localhost:9092 \
		--list

## Open interactive Kafka shell inside the broker container
kafka-shell:
	docker exec -it kafka /bin/bash

## Describe all topics (partitions, replication, configs)
kafka-describe:
	docker exec -it kafka /opt/kafka/bin/kafka-topics.sh \
		--bootstrap-server localhost:9092 \
		--describe

## List all consumer groups
kafka-groups:
	docker exec -it kafka /opt/kafka/bin/kafka-consumer-groups.sh \
		--bootstrap-server localhost:9092 \
		--list


# PostgreSQL Utilities -------------------------------------------------------------------------------------------------

## Open psql shell inside the postgres container
postgres-shell:
	docker exec -it postgres psql -U postgres -d orders


# Help

help:
	@echo ""
	@echo "Available targets:"
	@echo ""
	@echo "  Lifecycle:"
	@echo "    make up               Start all services"
	@echo "    make down             Stop all services"
	@echo "    make restart          Stop + start"
	@echo "    make clean            Stop + delete all volumes (DATA LOSS)"
	@echo ""
	@echo "  Observability:"
	@echo "    make logs             Tail all logs"
	@echo "    make logs-kafka       Tail Kafka logs"
	@echo "    make logs-postgres    Tail PostgreSQL logs"
	@echo "    make ps               Show container status"
	@echo ""
	@echo "  Kafka:"
	@echo "    make kafka-topics     List topics"
	@echo "    make kafka-describe   Describe all topics"
	@echo "    make kafka-groups     List consumer groups"
	@echo "    make kafka-shell      Open Kafka container shell"
	@echo ""
	@echo "  PostgreSQL:"
	@echo "    make postgres-shell   Open psql shell"
	@echo ""