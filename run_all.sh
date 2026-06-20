#!/usr/bin/env bash
# run_all.sh – kill existing dev ports, seed DB, and start BE + FE
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
BACKEND_PORT=8080
FRONTEND_PORT=5173   # Vite default

# ── Kill existing processes on those ports ─────────────────────────────────────
kill_port() {
  local port=$1
  PIDS=$(lsof -ti :$port 2>/dev/null || true)
  if [ -n "$PIDS" ]; then
    echo "⚡  Killing process(es) on port $port: $PIDS"
    kill -9 $PIDS
  else
    echo "✅  Port $port is free"
  fi
}

kill_port $BACKEND_PORT
kill_port $FRONTEND_PORT

# ── Seed the database ──────────────────────────────────────────────────────────
echo ""
echo "🌱  Seeding MySQL database..."
mysql -h 127.0.0.1 -u merchant -pStrongPassword@123 merchant_db < "$SCRIPT_DIR/scripts/seed.sql" && echo "✅  Seed complete" || echo "⚠️   Seed failed (may already be seeded)"

# ── Start Backend ──────────────────────────────────────────────────────────────
echo ""
echo "🚀  Starting Spring Boot backend..."
cd "$SCRIPT_DIR/backend"
mvn spring-boot:run > "$SCRIPT_DIR/backend.log" 2>&1 &
BACKEND_PID=$!
echo "   Backend PID: $BACKEND_PID (logs: $SCRIPT_DIR/backend.log)"

# Wait until backend is ready
echo "   Waiting for backend on port $BACKEND_PORT..."
for i in $(seq 1 30); do
  if lsof -ti :$BACKEND_PORT >/dev/null 2>&1; then
    echo "✅  Backend is up!"
    break
  fi
  sleep 2
done

# ── Start Frontend ─────────────────────────────────────────────────────────────
echo ""
echo "🎨  Starting Vite frontend..."
cd "$SCRIPT_DIR/frontend"
npm run dev &
FRONTEND_PID=$!
echo "   Frontend PID: $FRONTEND_PID"

echo ""
echo "══════════════════════════════════════════"
echo "  ✅  Both services are running!"
echo "  📡  Backend:  http://localhost:$BACKEND_PORT"
echo "  🌐  Frontend: http://localhost:$FRONTEND_PORT"
echo "  Press Ctrl+C to stop everything."
echo "══════════════════════════════════════════"

# Wait and clean up on exit
trap "echo ''; echo 'Stopping...'; kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; exit" INT TERM
wait
