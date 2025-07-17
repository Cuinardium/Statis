# Makefile for Spring Boot project

# Default goal
.DEFAULT_GOAL := help

# Variables
MVN := ./mvnw

# Targets

help:
	@echo "Usage:"
	@echo "  make clean           - Clean the project"
	@echo "  make compile         - Compile the project"
	@echo "  make test            - Run unit tests"
	@echo "  make package         - Package the application"
	@echo "  make run             - Run the app with default profile"
	@echo "  make dev             - Run the app with 'dev' profile"
	@echo "  make install         - Install to local Maven repo"
	@echo "  make verify          - Run all checks"
	@echo "  make coverage        - Run all tests and open JaCoCo coverage report (excludes config, dto, exception packages)"
	@echo "  make clean-install   - Clean and install in one go"
	@echo "  make token           - Request an access token from the mock OAuth2 server"
	@echo "  make idtoken         - Request an ID token with custom claims from the mock OAuth2 server"

clean:
	$(MVN) clean

compile:
	$(MVN) compile

test:
	$(MVN) test

package:
	$(MVN) package

run:
	$(MVN) spring-boot:run

dev:
	$(MVN) spring-boot:run -Dspring-boot.run.profiles=dev

install:
	$(MVN) install

verify:
	$(MVN) verify

coverage:
	$(MVN) clean verify
	xdg-open target/site/jacoco/index.html || echo "Open target/site/jacoco/index.html manually"

format:
	$(MVN) fmt:format

clean-install:
	$(MVN) clean install


token:
	@echo "===> Requesting token from mock OAuth2 server..."
	@curl -s -X POST "http://localhost:8081/mock/token" \
	  -d "grant_type=client_credentials" \
	  -d "scope=openid" \
	  -d "client_id=myclient" \
	  -d "client_secret=mysecret" | jq .access_token | tr -d '"'

idtoken:
	@echo "===> Requesting ID token with custom claims from mock OAuth2 server..."
	@curl -s -X POST "http://localhost:8081/mock/token" \
	  -d "grant_type=password" \
	  -d "scope=openid" \
	  -d "username=testuser" \
	  -d "password=testpass" \
	  -d "client_id=myclient" \
	  -d "client_secret=mysecret" | jq .id_token | tr -d '"'
