FROM python:3.14-slim@sha256:03d49e06b761277805c529646a538515c22d7b1e2240fc62b704b0e027a2ae2e
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1
WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY app.py catalog.py config_content.py rcon_client.py player_app.py wardrobe_client.py i18n.py rate_limit.py ./
COPY templates ./templates
COPY static ./static
USER 1000:1000
EXPOSE 8090
CMD ["gunicorn", "--no-control-socket", "--bind", "0.0.0.0:8090", "--workers", "1", "--threads", "16", "--timeout", "150", "app:create_app()"]
