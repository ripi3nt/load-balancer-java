#!/bin/bash
ENV_FILE=".env"
WORKER_SCALES=(2 4 6 8 10)

update_env() {
    if grep -q "^WORKER_SCALE=" "$ENV_FILE"; then
        sed -i "s/^WORKER_SCALE=.*/WORKER_SCALE=$1/" "$ENV_FILE"
    else
        echo "WORKER_SCALE=$1\n" >> "$ENV_FILE"
    fi
}

wait_for_balancer() {
    echo "Waiting for balancer to be ready..."
    until curl -sf "http://127.0.0.1:8080/health" > /dev/null 2>&1; do
        sleep 0.5
    done
    echo "Balancer is up."
}

for scale in "${WORKER_SCALES[@]}"; do
    echo "========================================"
    echo "Running with WORKER_SCALE=$scale"
    echo "========================================"

    update_env "$scale"

    docker compose up --detach

    wait_for_balancer

    java -cp out/production/Tester LoadTester -t 8

    echo "Stopping balancer"
    docker compose down --remove-orphans

    echo ""
done

echo "All runs complete."