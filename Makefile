COMPOSE ?= docker compose

.PHONY: up down clean logs seed reset health prometheus grafana load-bad-http load-good load-requires-new load-locks load-all demo-bad demo-good build test verify

up:
	$(COMPOSE) up -d --build

down:
	$(COMPOSE) down

clean:
	$(COMPOSE) down -v --remove-orphans

logs:
	$(COMPOSE) logs -f app

seed:
	curl -X POST http://localhost:8080/api/demo/seed

reset:
	curl -X POST http://localhost:8080/api/demo/reset

health:
	curl http://localhost:8080/actuator/health

prometheus:
	open http://localhost:9090

grafana:
	open http://localhost:3000

build:
	./gradlew clean bootJar

test:
	./gradlew clean test

verify: test
	docker compose config

load-bad-http:
	./load-tests/scripts/run-bad-http-inside-transaction.sh

load-good:
	./load-tests/scripts/run-good-short-transaction.sh

load-requires-new:
	./load-tests/scripts/run-requires-new-pressure.sh

load-locks:
	./load-tests/scripts/run-lock-contention.sh

load-all:
	./load-tests/scripts/run-all-scenarios.sh

demo-bad:
	$(MAKE) reset
	$(MAKE) seed
	$(MAKE) load-bad-http

demo-good:
	$(MAKE) reset
	$(MAKE) seed
	$(MAKE) load-good
