FROM node:20-alpine AS frontend-builder

WORKDIR /frontend
COPY web/frontend/package*.json ./
RUN if [ -f package-lock.json ]; then npm ci; else npm install; fi
COPY web/frontend/ ./
RUN npm run build

FROM python:3.11-slim

WORKDIR /app

RUN apt-get update && apt-get install -y --no-install-recommends \
    curl \
    && rm -rf /var/lib/apt/lists/*

COPY requirements-deploy.txt .
RUN pip install --no-cache-dir -r requirements-deploy.txt

COPY src/ ./src/
COPY web/ ./web/
COPY scripts/ ./scripts/
COPY config.yaml ./
COPY --from=frontend-builder /frontend/dist ./web/frontend/dist

RUN mkdir -p /app/data /app/web/uploads

EXPOSE 8000

CMD ["uvicorn", "web.app:app", "--host", "0.0.0.0", "--port", "8000"]
