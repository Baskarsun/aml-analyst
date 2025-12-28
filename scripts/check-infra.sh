#!/bin/bash
# Health check script for FRAML Bridge Infrastructure

echo "Checking PostgreSQL..."
if docker exec framl-postgres pg_isready -U admin -d framl_bridge; then
    echo "PostgreSQL is UP"
else
    echo "PostgreSQL is DOWN"
    exit 1
fi

echo "Checking Neo4j..."
if curl -s -I http://localhost:7474 | grep -q "200 OK"; then
    echo "Neo4j is UP"
else
    # Fallback to checking process if curl fails (e.g. if curl is not installed on host)
    if docker exec framl-neo4j wget --quiet --tries=1 --spider http://localhost:7474; then
        echo "Neo4j is UP"
    else
        echo "Neo4j is DOWN"
        exit 1
    fi
fi

echo "Infrastructure is HEALTHY"
