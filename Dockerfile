FROM python:3.12-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    BUTABU_HOST=0.0.0.0 \
    BUTABU_PORT=8080 \
    BUTABU_DB_PATH=/data/butabu.db

WORKDIR /app

RUN groupadd --system butabu && useradd --system --gid butabu butabu \
    && mkdir -p /data && chown -R butabu:butabu /data /app

COPY --chown=butabu:butabu ops/ /app/ops/

USER butabu

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=5s --retries=3 \
    CMD python -c "import urllib.request; urllib.request.urlopen('http://127.0.0.1:8080/health', timeout=3)" || exit 1

CMD ["python", "-m", "ops.server"]
