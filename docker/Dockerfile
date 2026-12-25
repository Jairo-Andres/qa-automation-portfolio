# Una imagen por suite. Solo contienen las dependencias y los tests de cada una.
FROM node:22-slim AS api
WORKDIR /tests
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY api-tests/postman ./api-tests/postman
CMD ["npm", "run", "test:api", "--", "--env-var", "baseUrl=http://booker:3001"]

FROM node:22-slim AS contract
# Pact necesita los certificados raíz para hacer peticiones y la imagen slim no los incluye
RUN apt-get update && apt-get install -y --no-install-recommends ca-certificates && rm -rf /var/lib/apt/lists/*
WORKDIR /tests
COPY contract-tests/package.json contract-tests/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY contract-tests/ ./
CMD ["npm", "test"]

FROM python:3.12-slim AS sql
WORKDIR /tests
COPY database-tests/requirements.txt ./
RUN pip install --no-cache-dir -r requirements.txt
COPY database-tests/ ./
CMD ["pytest"]
