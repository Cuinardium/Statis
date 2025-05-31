# Makefile for Spring Boot project

# Default goal
.DEFAULT_GOAL := help

# Variables
MVN := ./mvnw


# Variables for Mock OAuth2 Server

MOCK_OAUTH_HOST ?= localhost
MOCK_OAUTH_PORT ?= 8081
ISSUER_ID ?= mock
CLIENT_ID ?= myclient
CLIENT_SECRET ?= mysecret
SCOPE ?= openid
GRANT_TYPE ?= client_credentials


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
	@echo "  make clean-install   - Clean and install in one go"
	@echo "  make token           - Request an access token from the mock OAuth2 server"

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

format:
	$(MVN) fmt:format

clean-install:
	$(MVN) clean install


token:
	@echo "===> Requesting token from mock OAuth2 server..."
	@curl -s -X POST http://$(MOCK_OAUTH_HOST):$(MOCK_OAUTH_PORT)/$(ISSUER_ID)/token \
		-d "grant_type=$(GRANT_TYPE)&scope=$(SCOPE)" \
		-u $(CLIENT_ID):$(CLIENT_SECRET) | jq -r .access_token
