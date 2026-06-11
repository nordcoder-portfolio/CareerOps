ifneq (,$(wildcard ./.env))
include .env
export
endif

COMPOSE ?= docker compose
BACKEND_DIR := backend
FRONTEND_DIR := frontend
GRADLE_USER_HOME ?= /tmp/careerops-gradle-home
FRONTEND_PORT ?= 3000
LOCAL_DATABASE_URL ?= jdbc:postgresql://localhost:5432/$(or $(POSTGRES_DB),careerops)
LOCAL_DATABASE_USER ?= $(or $(DATABASE_USER),careerops)
LOCAL_DATABASE_PASSWORD ?= $(or $(DATABASE_PASSWORD),careerops)

.PHONY: help up down logs backend-run frontend-run backend-test frontend-test backend-build frontend-build test check

help:
	@printf '%s\n' \
		'Available targets:' \
		'  make up            Start postgres, backend, and frontend through Docker Compose' \
		'  make down          Stop local runtime containers' \
		'  make logs          Stream Docker Compose logs' \
		'  make backend-run   Run backend locally with the configured environment' \
		'  make frontend-run  Run frontend locally with the configured environment' \
		'  make backend-test  Run backend tests' \
		'  make frontend-test Run frontend tests once' \
		'  make backend-build Build backend artifacts' \
		'  make frontend-build Build frontend artifacts' \
		'  make test          Run backend and frontend tests' \
		'  make check         Run the local quality check suite'

up:
	$(COMPOSE) up --build

down:
	$(COMPOSE) down

logs:
	$(COMPOSE) logs -f

backend-run:
	cd $(BACKEND_DIR) && \
		DATABASE_URL=$(LOCAL_DATABASE_URL) \
		DATABASE_USER=$(LOCAL_DATABASE_USER) \
		DATABASE_PASSWORD=$(LOCAL_DATABASE_PASSWORD) \
		GRADLE_USER_HOME=$(GRADLE_USER_HOME) \
		./gradlew bootRun

frontend-run:
	cd $(FRONTEND_DIR) && npm run dev -- --host 0.0.0.0 --port $(FRONTEND_PORT)

backend-test:
	cd $(BACKEND_DIR) && GRADLE_USER_HOME=$(GRADLE_USER_HOME) ./gradlew test

frontend-test:
	cd $(FRONTEND_DIR) && npm run test -- --run

backend-build:
	cd $(BACKEND_DIR) && GRADLE_USER_HOME=$(GRADLE_USER_HOME) ./gradlew build

frontend-build:
	cd $(FRONTEND_DIR) && npm run build

test: backend-test frontend-test

check: backend-build
	cd $(FRONTEND_DIR) && npm run lint
	cd $(FRONTEND_DIR) && npm run test -- --run
	cd $(FRONTEND_DIR) && npm run build
