#!/bin/bash

URL="http://localhost:8080/work"

TOTAL_REQUESTS=1000

START_TIME=$(date +%s)

for i in $(seq 1 $TOTAL_REQUESTS); do
    curl $URL
done

END_TIME=$(date +%s)

ELAPSED=$((END_TIME - START_TIME))

echo "Completed $TOTAL_REQUESTS requests in $ELAPSED seconds"
